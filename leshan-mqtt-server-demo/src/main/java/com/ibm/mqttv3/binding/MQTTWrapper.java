package com.ibm.mqttv3.binding;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.util.Properties;

import org.eclipse.leshan.standalone.utils.DESUtil;
import org.eclipse.paho.client.mqttv3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class MQTTWrapper {
	private static final Logger LOG = LoggerFactory.getLogger(MQTTWrapper.class);
	
	private static int QOS = 2;
	
	// "tcp://localhost:1800";
    private final InetSocketAddress brokerAddress;
    private final String endpointID;
    
    /* root resource */
    private final Resource root;
    
	private IMqttClient mqttClient = null;
	private MqttCallback callback;
	private String userName;
	private String pwd;
	public MQTTWrapper(InetSocketAddress brokerAddress, String endpointID) {
		this.brokerAddress = brokerAddress;
		this.endpointID = endpointID;
		this.root = new RootResource();
	}

	public boolean start() {
		MemoryPersistence persistence = new MemoryPersistence();
		Properties properties = new Properties();
		FileInputStream in = null;
		try {
			in = new FileInputStream("server.conf");
			properties.load(in);
			userName = properties.getProperty("MQTT_USERNAME").trim();
			pwd = properties.getProperty("MQTT_PWD").trim();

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
		try {
			String serverURI = "tcp://"+brokerAddress.getHostString()+":"+brokerAddress.getPort();
			mqttClient = new MqttClient(serverURI, endpointID, persistence);
            MqttConnectOptions connOpts = new MqttConnectOptions();

            connOpts.setUserName(userName);
            connOpts.setPassword(pwd.toCharArray());
			LOG.info(userName+":"+pwd);
			connOpts.setConnectionTimeout(10);
			connOpts.setCleanSession(true);
			connOpts.setAutomaticReconnect(true);
			/*
			I encounter sometime "reason 32202" error
			I refer to https://stackoverflow.com/questions/38751546/send-many-publish-message-too-many-publishes-in-progress-error
			and change default value 10 to 20
			 */
			connOpts.setMaxInflight(Runtime.getRuntime().availableProcessors()*10);
            LOG.info("Connecting endpoint "+ endpointID + " to broker: "+serverURI);
            mqttClient.connect(connOpts);
            LOG.info("Connected");
            return true;
		} catch(MqttException me) {
            LOG.error("reason "+me.getReasonCode());
            LOG.error("msg "+me.getMessage());
            LOG.error("loc "+me.getLocalizedMessage());
            LOG.error("cause "+me.getCause());
            LOG.error("excep "+me);
            me.printStackTrace();
            return false;
        }catch(Exception e){
			e.printStackTrace();
			return false;
		}
	}
	
	public void stop() {
		try {
            LOG.info("Disconnecting " + endpointID + " from broker");
            mqttClient.disconnect();
		} catch(MqttException me) {
			LOG.error("reason "+me.getReasonCode());
			LOG.error("msg "+me.getMessage());
			LOG.error("loc "+me.getLocalizedMessage());
			LOG.error("cause "+me.getCause());
			LOG.error("excep "+me);
            me.printStackTrace();
        }
	}
	
	public void setCallBack(MqttCallback callback) {
		mqttClient.setCallback(callback);
		this.callback = callback;
	}
	
	public void subscribe(String topic, int qos) {
		try {
			LOG.info("Subscribe to :: "+ topic);
			mqttClient.subscribe(topic, qos);
		} catch (MqttException me) {
			LOG.error("reason "+me.getReasonCode());
			LOG.error("msg "+me.getMessage());
			LOG.error("loc "+me.getLocalizedMessage());
			LOG.error("cause "+me.getCause());
			LOG.error("excep "+me);
            me.printStackTrace();
		}
	}
	
	public void subscribe(String[] topics, int[] qos) {
		try {
			for(int i = 0; i < topics.length; i++) {
				LOG.info("Subscribe to :: "+topics[i]);
			}
			mqttClient.subscribe(topics, qos);
		} catch (MqttException me) {
			LOG.error("reason "+me.getReasonCode());
			LOG.error("msg "+me.getMessage());
			LOG.error("loc "+me.getLocalizedMessage());
			LOG.error("cause "+me.getCause());
			LOG.error("excep "+me);
            me.printStackTrace();
		}
	}
	
	public void publish(String topic, String content) {
		String encryptedStr = DESUtil.encrypt(content);
		try {
			MqttMessage message = new MqttMessage(encryptedStr.getBytes());
            message.setQos(QOS);
            if(topic.indexOf("LWM/R/eclipse") == -1){
				LOG.info("publish :: {"+topic+" ["+content+" ]}");
			}
			mqttClient.publish(topic, message);
		} catch (MqttException me) {
			LOG.error("reason "+me.getReasonCode());
			LOG.error("msg "+me.getMessage());
			LOG.error("loc "+me.getLocalizedMessage());
			LOG.error("cause "+me.getCause());
			LOG.error("excep "+me);
            me.printStackTrace();
		}
	}
	
	public MQTTWrapper add(Resource... resources) {
		for (Resource r:resources) {
			LOG.info("adding resource "+ r.getName() +" under root");
			root.add(r);
		}
		return this;
	}

	public Resource getRoot() {
		// TODO Auto-generated method stub
		return root;
	}
	
	public MqttCallback getMqttCallback() {
		return this.callback;
	}
	
	private class RootResource extends MQTTResource {
		
		public RootResource() {
			super("");
		}
		
		@Override
		public void handleGET(MQTTExchange exchange) {
			exchange.respond(ResponseCode.CONTENT, "Hi, Am root resource");
		}
		
	}

	public void destroy() {
		try {
            LOG.info("Disconnecting " + endpointID + " from broker");
            mqttClient.disconnect();
            mqttClient.close();
		} catch(MqttException me) {
			LOG.error("reason "+me.getReasonCode());
			LOG.error("msg "+me.getMessage());
			LOG.error("loc "+me.getLocalizedMessage());
			LOG.error("cause "+me.getCause());
			LOG.error("excep "+me);
            me.printStackTrace();
        }
		
	}
}
