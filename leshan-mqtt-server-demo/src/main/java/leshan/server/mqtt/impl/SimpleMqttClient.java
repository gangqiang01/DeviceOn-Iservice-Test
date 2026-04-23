package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.ibm.mqttv3.binding.*;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.standalone.heartBeat.IBMCMaintain;
import org.eclipse.leshan.standalone.utils.UUIDUtil;
import org.eclipse.leshan.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;

public class SimpleMqttClient {

    private static final Logger LOG = LoggerFactory.getLogger(SimpleMqttClient.class);

    // 主题常量
    public static final String SUBSCRIBE_BASE_TOPIC = "/wisepaas";

    // 消息类型常量
    public static final String AGENT_ACTION_TYPE = "agentactionreq";
    public static final String AGENT_RESPONSE_TYPE = "agentactionack";
    public static final String AGENT_WILL_MESSAGE_TYPE = "willmessage";
    public static final String AGENT_INFO_ACK_TYPE = "agentinfoack";
    public static final String HEARTBEAT_TYPE = "notifyack";

    // 动作常量
    public static final String TURN_ON_ACTION = "iBMC/PowerCtl/turnon";
    public static final String RESET_ACTION = "iBMC/PowerCtl/reset";
    public static final String TURN_OFF_ACTION = "iBMC/PowerCtl/turnoff";
    public static final String FORCE_SHUTDOWN_ACTION = "iBMC/PowerCtl/forceshutdown";
    public static final String CLEAR_FLAG_ACTION = "iBMC/BIOS/clearflag";
    public static final String RECOVERY_ACTION = "iBMC/BIOS/recovery";
    public static final String BACKUP_ACTION = "iBMC/BIOS/backup";
    public static final String BIOS_ACTION = "iBMC/BIOS/SMBus";

    // 命令常量
    public static final int POWER_CONTROL_CMD = 525;
    public static final int BIOS_CMD = 523;

    // 响应码
    public static final int PARSE_ERROR_CODE = 501;
    public static final int SERVER_ERROR_CODE = 500;
    public static final int RESPONSE_ERROR_CODE = 500;
    public static final int TIMEOUT_ERROR_CODE = 502;
    public static final int SUCCESS_STATUS_CODE = 200;

    // 状态管理
    public static final Map<String, Boolean> ibmcStatusMap = new ConcurrentHashMap<>();
    // 存储每个请求的上下文
    private final ConcurrentHashMap<String, RequestContext> requestContextMap = new ConcurrentHashMap<>();
    private static class RequestContext {
        private final CountDownLatch latch = new CountDownLatch(1);
        private final AtomicReference<JSONObject> responseRef = new AtomicReference<>(null);

        public CountDownLatch getLatch() {
            return latch;
        }

        public AtomicReference<JSONObject> getResponseRef() {
            return responseRef;
        }
    }
    // 请求超时时间（毫秒）
    private static final long DEFAULT_TIMEOUT_MS = 5000L;

    private final MQTTWrapper mqttClient;
    private final MqttV3MessageReceiver mqttReceiver;

    /**
     * 从响应消息中提取消息ID
     */
    public static String extractMessageId(String response) {
        try {
            JSONObject responseJson = JSONObject.fromObject(response);
            JSONObject content = responseJson.getJSONObject("content");

            if (content.containsKey("sessionID")) {
                return content.getString("sessionID");
            } else {
                LOG.warn("Response message does not contain sessionID: {}", response);
                return "";
            }
        } catch (Exception e) {
            LOG.error("Failed to extract message ID from response: {}", response, e);
            return "";
        }
    }

    /**
     * 从主题中提取代理ID
     */
    public static String extractAgentId(String topic) {
        if (topic == null || topic.trim().isEmpty()) {
            LOG.error("Topic is null or empty");
            return "";
        }

        String[] parts = topic.split("/");
        if (parts.length > 3) {
            return parts[3];
        } else {
            LOG.error("Topic format is incorrect: {}", topic);
            return "";
        }
    }

    /**
     * 处理设备离线消息
     */
    public static void handleOfflineMessage(String topic) {
        String ibmcId = extractAgentId(topic);
        if (ibmcId.isEmpty()) {
            return;
        }
        // 更新状态Map
        if (ibmcStatusMap.containsKey(ibmcId) && ibmcStatusMap.get(ibmcId)) {
            IBMCMaintain ibmcMaintain = IBMCMaintain.getInstance();
            ConcurrentHashMap<String, String> maintainMap = ibmcMaintain.getMaintainMap();
            // 从ibmc maintain Map中移除
            maintainMap.remove(ibmcId);
            LOG.info("Agent [{}] is now offline", ibmcId);
            ibmcStatusMap.put(ibmcId, false);
            ClientDevice clientDevice = ClientManager.getByIbmcId(ibmcId);
            if (clientDevice == null){
                LOG.error("client is null, ibmcId="+ibmcId);
                return;
            }
            sendAmqpEventMsg(clientDevice, "oob_offline");
        }
    }

    public static void sendAmqpEventMsg(ClientDevice client, String eventType){
        sendEmqpEventMsg(client.getEndpoint(), client.getDevName(),  "info", eventType, 1);
    }

    /**
     * 处理心跳消息
     */
    public static void handleHeartbeat(String topic) {
        String ibmcId = extractAgentId(topic);
        if (ibmcId.isEmpty()) {
            return;
        }

        IBMCMaintain ibmcMaintain = IBMCMaintain.getInstance();
        ConcurrentHashMap<String, String> maintainMap = ibmcMaintain.getMaintainMap();

        // 更新最后心跳时间
        String currentTime = String.valueOf(System.currentTimeMillis());
        maintainMap.put(ibmcId, currentTime);
        if(!ibmcStatusMap.containsKey(ibmcId)){
            LOG.error("[ibmcStatusMap] ibmc status is empty");
            return;
        }

        // 更新状态
        if (!ibmcStatusMap.get(ibmcId)) {
            LOG.info("Agent [{}] is now online", ibmcId);
            ClientDevice clientDevice = ClientManager.getByIbmcId(ibmcId);
            if (clientDevice == null|| StringUtils.isEmpty(clientDevice.getIbmcId())){
                LOG.error("clientDevice is null or ibmcid is empty, ibmcId="+ibmcId);
                return;
            }
            ibmcStatusMap.put(ibmcId, true);
            sendAmqpEventMsg(clientDevice, "oob_online");
        }
    }

    public SimpleMqttClient(MQTTWrapper mqttClient, MqttV3MessageReceiver mqttReceiver) {
        this.mqttClient = mqttClient;
        this.mqttReceiver = mqttReceiver;
    }

    /**
     * 订阅主题
     */
    public void subscribe(String topic, int qos) {
        try {
            LOG.info("Subscribing to topic: [{}] with QoS: [{}]", topic, qos);
            mqttClient.subscribe(topic, qos);
        } catch (Exception e) {
            LOG.error("Failed to subscribe to topic: {}", topic, e);
        }
    }

    /**
     * 取消订阅主题
     */
    public void unsubscribe(String topic) {
        try {
            LOG.info("Unsubscribing from topic: [{}]", topic);
            mqttClient.unSubscribe(topic);
        } catch (Exception e) {
            LOG.error("Failed to unsubscribe from topic: {}", topic, e);
        }
    }

    /**
     * 处理MQTT响应
     */
    public void onResponse(String response) {
        LOG.info("Received MQTT response: {}", response);

        // 从响应中提取消息ID
        String msgId = extractMessageId(response);
        if (msgId.isEmpty()) {
            LOG.error("Cannot extract messageId from response, ignore.");
            return;
        }

        // 获取对应的请求上下文
        RequestContext requestContext = requestContextMap.get(msgId);
        if (requestContext == null) {
            LOG.error("No request context found for messageId: {}, ignore.", msgId);
            return;
        }

        try {
            JSONObject result = parseResponse(response);
            requestContext.getResponseRef().set(result);
        } catch (Exception e) {
            LOG.error("Failed to parse MQTT response", e);
            JSONObject errorJson = new JSONObject();
            errorJson.put("code", PARSE_ERROR_CODE);
            errorJson.put("msg", "Parse response error: " + e.getMessage());
            requestContext.getResponseRef().set(errorJson);
        } finally {
            requestContext.getLatch().countDown();
        }
    }

    /**
     * 生成消息ID
     */
    public String generateMessageId() {
        return UUIDUtil.getUUID();
    }

    /**
     * 构建请求消息（布尔值参数）
     */
    public String buildRequestMessage(String ibmcId, String action, String messageId, int command) {
        return buildRequestMessage(ibmcId, action, "true", messageId, command, "bv");
    }

    /**
     * 构建请求消息（字符串值参数）
     */
    public String buildRequestMessageWithValue(String ibmcId, String action, String value, String messageId, int command) {
        return buildRequestMessage(ibmcId, action, value, messageId, command, "sv");
    }

    /**
     * 通用构建请求消息方法
     */
    private String buildRequestMessage(String ibmcId, String action, String value,
                                       String messageId, int command, String valueType) {
//  {
//      "agentId":"00000001-0000-0000-1000-CC827F29FC71",
//       "handlerName":"iBMC",
//       "commCmd":525,
//       "content":{
//            "sessionID":"B303E3DE2C062B8C148DAEF2D3F6C723",
//            "sensorIDList":{
//                "e":[
//                      {
//                         "n":"iBMC/PowerCtl/turnon",
//                        "bv":true||"sv": ""
//                      }
//                ]
//            }
//       }
// }
        JSONObject requestBody = new JSONObject();
        requestBody.put("agentId", ibmcId);
        requestBody.put("handlerName", "iBMC");
        requestBody.put("commCmd", command);

        JSONObject content = new JSONObject();
        content.put("sessionID", messageId);

        JSONObject sensor = new JSONObject();
        JSONArray sensorList = new JSONArray();
        JSONObject sensorInfo = new JSONObject();

        sensorInfo.put("n", action);
        sensorInfo.put(valueType, "bv".equals(valueType) ? Boolean.parseBoolean(value) : value);

        sensorList.add(sensorInfo);
        sensor.put("e", sensorList);
        content.put("sensorIDList", sensor);
        requestBody.put("content", content);

        return requestBody.toString();
    }

    /**
     * 构建完整主题
     */
    public String buildTopic(String action, String ibmcId) {
        return String.format("/wisepaas/RMM/%s/%s", ibmcId, action);
    }

    /**
     * 发送MQTT消息并等待响应
     */
    public JSONObject send(String topic, String message, String messageId) {
        // 为每个请求创建独立的上下文
        RequestContext requestContext = new RequestContext();
        requestContextMap.put(messageId, requestContext);

        try {
            LOG.info("Sending MQTT message - Topic: [{}], Message: {}", topic, message);

            mqttClient.simplePublish(topic, message);
            mqttReceiver.addSimpleRequest(messageId, this);

            boolean received = requestContext.getLatch().await(DEFAULT_TIMEOUT_MS, TimeUnit.MILLISECONDS);

            if (!received) {
                LOG.error("MQTT request timed out after {} ms, Message ID: {}", DEFAULT_TIMEOUT_MS, messageId);
                return createErrorResponse(TIMEOUT_ERROR_CODE, "Request timed out");
            }

            return requestContext.getResponseRef().get();

        } catch (InterruptedException e) {
            LOG.error("MQTT request was interrupted, Message ID: {}", messageId, e);
            Thread.currentThread().interrupt();
            return createErrorResponse(SERVER_ERROR_CODE, "Request interrupted");
        } finally {
            mqttReceiver.removeSimpleRequest(messageId);
            // 清理请求上下文
            requestContextMap.remove(messageId);
        }
    }

    /**
     * 解析响应消息
     */
    private JSONObject parseResponse(String response) {
//        {
//            "agentID": "00000001-0000-0000-1000-C400AD7CBC51",
//                "commCmd": 526,
//                "handlerName": "iBMC",
//                "content": {
//            "sessionID": "B303E3DE2C062B8C148DAEF2D3F6C723",
//                    "sensorInfoList": {
//                "e": [
//                {
//                    "n": "iBMC/PowerCtl/reset",
//                        "sv": "Success",
//                        "StatusCode": 200
//                }
//            ]
//            }
//        },
//            "sendTS": {
//            "$date": 1499329284038
//        }
//        }
        try {
            JSONObject responseJson = JSONObject.fromObject(response);
            JSONObject content = responseJson.getJSONObject("content");
            JSONObject sensorInfoList = content.getJSONObject("sensorInfoList");
            JSONArray sensorArray = sensorInfoList.getJSONArray("e");

            if (sensorArray.isEmpty()) {
                return createErrorResponse(RESPONSE_ERROR_CODE, "Empty sensor info list");
            }

            JSONObject sensorInfo = sensorArray.getJSONObject(0);
            int statusCode = sensorInfo.getInt("StatusCode");
            String message = sensorInfo.getString("sv");

            JSONObject result = new JSONObject();

            if (statusCode == SUCCESS_STATUS_CODE) {
                result.put("code", SUCCESS_STATUS_CODE);
            } else {
                result.put("code",RESPONSE_ERROR_CODE);
            }

            result.put("msg", message);
            return result;

        } catch (Exception e) {
            LOG.error("Failed to parse MQTT response: {}", response, e);
            throw new RuntimeException("Failed to parse response", e);
        }
    }

    /**
     * 创建错误响应
     */
    private JSONObject createErrorResponse(int code, String message) {
        JSONObject errorJson = new JSONObject();
        errorJson.put("code", code);
        errorJson.put("msg", message);
        return errorJson;
    }
}