package com.ibm.mqttv3.binding;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.*;

import leshan.server.mqtt.impl.SimpleMqttClient;
import org.eclipse.leshan.standalone.utils.DESUtil;
import org.eclipse.leshan.standalone.utils.DeployContext;
import org.eclipse.leshan.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import com.ibm.mqttv3.binding.MQTT.Operation;

public class MqttV3MessageReceiver implements MqttCallbackExtended {

	private MQTTWrapper mqttClient;
	public static final String SUBSCRIBE_TOPIC_START = "LWM/+";
	private static final int QOS = 1;
	private static final Logger LOG = LoggerFactory.getLogger(MqttV3MessageReceiver.class);
	private static ConcurrentHashMap<Long, AbstractRequestObserver> requestObservers = new ConcurrentHashMap();
	private static ConcurrentHashMap<String, SimpleMqttClient> simpleRequestObservers = new ConcurrentHashMap();
//	private static ScheduledThreadPoolExecutor executor =
//			new ScheduledThreadPoolExecutor(Runtime.getRuntime().availableProcessors()*2);

//	private static ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors()*2+1);
	private static ThreadPoolExecutor executor = new ThreadPoolExecutor(
			Runtime.getRuntime().availableProcessors()*2+3,
			Runtime.getRuntime().availableProcessors()*2+3,
			8,
			TimeUnit.SECONDS,
			new LinkedBlockingQueue<Runnable>(10000),
			Executors.defaultThreadFactory(),
			new ThreadPoolExecutor.DiscardPolicy());
	public MqttV3MessageReceiver(MQTTWrapper mqttClient) {
		this.mqttClient = mqttClient;
	}

	@Override
	public void messageArrived(final String topic, final MqttMessage message)
			throws Exception {
		executor.execute(new Runnable() {
			public void run() {
			try {
				handleMessage(topic, message);
			} catch (Throwable t) {
				t.printStackTrace();
			}
			}
		});
	}

	@Override
	public void connectionLost(Throwable cause) {
		LOG.info("Connection lost "+cause.getMessage());
		cause.printStackTrace();

	}

	@Override
	public void deliveryComplete(IMqttDeliveryToken token) {
		//System.out.println("DeliveryComplte :: "+token.toString());

	}

	@Override
	public void connectComplete(boolean reconnect, String serverURI) {
		LOG.info("connectComplete, reconnect= "+ reconnect + ", url=" + serverURI);
		if(mqttClient == null){
			LOG.error("connect fail:  obj is null");
			return;
		}

		//get endpoinitID and applicationID
		String endpointID = null;
		String applicationID = null;
		Properties properties = new Properties();
		FileInputStream in = null;
		try {
			in = new FileInputStream("server.conf");
			properties.load(in);
			endpointID = properties.getProperty("SERVER_ID");
			applicationID = properties.getProperty("SERVER_APPLICATIONID");

		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if(null != in) {
					in.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		// Subscribe a topic to broker
		StringBuilder sb = new StringBuilder(20);
		sb.append(SUBSCRIBE_TOPIC_START+"/+/")
				.append(endpointID)
				.append("/")
				.append(applicationID)
				.append("/#");

		mqttClient.subscribe(sb.toString(), QOS);
		mqttClient.subscribe(SimpleMqttClient.SUBSCRIBE_BASE_TOPIC+"/+/+/"+ SimpleMqttClient.AGENT_RESPONSE_TYPE, QOS);
		mqttClient.subscribe(SimpleMqttClient.SUBSCRIBE_BASE_TOPIC+"/+/+/"+ SimpleMqttClient.HEARTBEAT_TYPE, QOS);
		mqttClient.subscribe(SimpleMqttClient.SUBSCRIBE_BASE_TOPIC+"/+/+/"+ SimpleMqttClient.AGENT_WILL_MESSAGE_TYPE, QOS);
//		mqttClient.subscribe(SimpleMqttClient.SUBSCRIBE_BASE_TOPIC+"/+/+/"+ SimpleMqttClient.AGENT_INFO_ACK_TYPE, QOS);

		//TODO
	}

	protected void handleMessage(String topic, MqttMessage message) {
		//LOG.info("MSG { "+topic + " ["+message.toString()+"]}");
		try {
			String content = new String(message.getPayload(), "UTF-8");
			if(topic.startsWith(SimpleMqttClient.SUBSCRIBE_BASE_TOPIC)){
				if(topic.endsWith(SimpleMqttClient.AGENT_RESPONSE_TYPE)){
					LOG.info("responce MSG { "+topic + " ["+content+"]}");
					String msgId = SimpleMqttClient.extractMessageId(content);
					if(!StringUtils.isEmpty(msgId)){
						SimpleMqttClient simpleMqttClient = simpleRequestObservers.get(msgId);
						if(simpleMqttClient != null){
							simpleMqttClient.onResponse(content);
						}
					}
				} else if (topic.endsWith(SimpleMqttClient.AGENT_WILL_MESSAGE_TYPE)) {
					LOG.info("IBMC willmessage:" + content);
					SimpleMqttClient.handleOfflineMessage(topic);
				}
//				else if (topic.endsWith(SimpleMqttClient.AGENT_INFO_ACK_TYPE)) {
//					LOG.info("IBMC first connect msg:" + content);
//					SimpleMqttClient.handleHeartbeat(topic);
//				}
				else if (topic.endsWith(SimpleMqttClient.HEARTBEAT_TYPE)) {
//					LOG.info("IBMC heabeat msg:" + content);
					SimpleMqttClient.handleHeartbeat(topic);
				}
				return;
			}
			MqttMessage decryptedStr = new MqttMessage(DESUtil.decrypt(content).getBytes("UTF-8"));
			if(topic.indexOf("POST/hb") == -1){
				LOG.info("MSG { "+topic + " ["+decryptedStr.toString()+"]}");
			}

			if (topic.startsWith(Request.RESPONSE_TOPIC_STARTER)) {
				String[] paths = topic.split("/");
				Long messageID = Long.valueOf(paths[paths.length - 1]);
				// the last one must contain the message-id
				AbstractRequestObserver requestObserver =
						requestObservers.get(messageID);
                //observe
				if (requestObserver != null) {
					Response response = new Response(decryptedStr);
					if (ResponseCode.isSuccess(ResponseCode.valueOf(response.getCode()))) {
						requestObserver.onResponse(response);
					} else {
						requestObserver.onError(response);
					}
				}
				return;
			}

			Request request = new Request(topic, decryptedStr);
			MQTTExchange exchange = new MQTTExchange(request, null);
			exchange.setMqttClient(this.mqttClient);

			Resource resource = getResource(request);
			if (resource == null) {
				// Check if its a POST operation, in which case
				// we need to return the parent resource to create
				// the new instance
				if (request.getOperation() == Operation.POST) {
					resource = getParentResource(request);
				}
				if (resource == null) {
					exchange.respond(ResponseCode.NOT_FOUND);
					return;
				}
			}
			exchange.setResource(resource);

			switch (request.getOperation()) {
				case POST:
					resource.handlePOST(exchange);
					break;

				case PUT:
					resource.handlePUT(exchange);
					break;

				case DELETE:
					resource.handleDELETE(exchange);
					break;

				case GET:
					resource.handleGET(exchange);
					break;

				case RESET:
					resource.handleRESET(exchange);
					break;
			}
		} catch (UnsupportedEncodingException e){
			e.printStackTrace();
		}
	}

	private Resource getResource(Request request) {
		Resource resource = this.mqttClient.getRoot();
		LOG.debug(" root-resource:: "+resource);
		
		
		String id = request.getObjectId();
		LOG.debug(" getObjectId:: "+id);
		if(id == null) {
			return null;
		} else {
			resource = resource.getChild(id);
		}
		
		
		id = request.getObjectInstanceId(); 
		LOG.debug(" getObjectInstanceId:: "+id);
		if(id != null && resource != null) {
			resource = resource.getChild(id);
		}
		
		id = request.getResourceId(); 
		if(id != null && resource != null) {
			resource = resource.getChild(id);
		}
		
		return resource;
	}
	
	private Resource getParentResource(Request request) {
		Resource resource = this.mqttClient.getRoot();
		LOG.debug(" root-resource:: "+resource);
		
		String id = request.getObjectId();
		LOG.debug(" getObjectId:: "+id);
		if(id == null) {
			return null;
		} else {
			resource = resource.getChild(id);
		}
		
		return resource;
	}

	public void addRequest(Long messageID,
			AbstractRequestObserver requestObserver) {
		requestObservers.put(messageID, requestObserver);
	}
	
	public void removeRequest(Long messageID) {
		requestObservers.remove(messageID);
	}
	
	public AbstractRequestObserver getRequest(Long messageID) {
		return requestObservers.get(messageID);
	}

	public void addSimpleRequest(String messageID,
						   SimpleMqttClient requestObserver) {
		simpleRequestObservers.put(messageID, requestObserver);
	}

	public void removeSimpleRequest(String messageID) {
		simpleRequestObservers.remove(messageID);
	}

	public SimpleMqttClient getSimpleRequest(String messageID) {
		return simpleRequestObservers.get(messageID);
	}
	
	public MQTTWrapper getMqttClinet() {
		// TODO Auto-generated method stub
		return mqttClient;
	}

	public void cancel(long messageID) {
		AbstractRequestObserver obs = this.requestObservers.get(messageID);
		obs.onCancel();
	}

}
