package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.ibm.mqttv3.binding.*;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.heartBeat.IBMCMaintain;
import org.eclipse.leshan.standalone.heartBeat.Maintain;
import org.eclipse.leshan.standalone.utils.UUIDUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class SimpleMqttClient {
    public static Map<String,  Boolean> ibmcStatusMap = new ConcurrentHashMap<>();
    public static final String SubscribeBaseTopic = "/wisepaas";
    //request
    public static final String AgentActionType = "agentactionreq";
    //responce
    public static final String AgentResponseType = "agentactionack";
    //offline msg
    public static final String AgentWillMessageType = "willmessage";
    //first connect msg
    public static final String AgentInfoAckType = "agentinfoack";
    public static final String HeartbeatType = "notifyack";
    public static final String TurnOnAction = "iBMC/PowerCtl/turnon";
    public static final String ResetAction = "iBMC/PowerCtl/reset";

    public static final String TurnOffAction = "iBMC/PowerCtl/turnoff";
    public static final String ForceShutDownAction = "iBMC/PowerCtl/forceshutdown";
    public static final String ClearFlagAction = "iBMC/BIOS/clearflag";
    public static final String RecoveryAction = "iBMC/BIOS/recovery";
    public static final String BackupAction = "iBMC/BIOS/backup";
    public static final String BIOSAction = "iBMC/BIOS/SMBus";

    public static final int PowerCtrolCmd = 525;
    public static final int BiosCmd = 523;


    private CountDownLatch latch = new CountDownLatch(1);
    private long timeout = 1000*5;
    protected AtomicReference<JSONObject> ref = new AtomicReference<JSONObject>(null);
    private static final Logger LOG = LoggerFactory.getLogger(ClientRegistryAdvImpl.class);
    private MQTTWrapper mqttClient;
    private MqttV3MessageReceiver mqttReceiver;
    static public String getMsgId(String response){
        JSONObject resps = JSONObject.fromObject(response);
        JSONObject resp = resps.getJSONObject("content");
        String msgId = "";
        if(resp.containsKey("sessionID")){
            msgId=  resp.getString("sessionID");
        }else{
            LOG.info("msg: {} not exist sessionID", response);
        }

        return msgId;
    }
    static public String getAgentId(String topic){
        String[] parts = topic.split("/");
        String agentId = "";
        if(parts.length>3){
            agentId = parts[3];

        }else{
            LOG.error("The format of the topic is incorrect");
        }
        return agentId;
    }
    static public void setWillMessage(String topic){
        String agentId = getAgentId(topic);
        IBMCMaintain ibmcHbMaintain = IBMCMaintain.getInstance();
        ConcurrentHashMap<String, String> ibmcHbMaintainMap =  ibmcHbMaintain.getMaintainMap();
        ibmcHbMaintainMap.remove(agentId);
        if(!ibmcStatusMap.containsKey(agentId)||ibmcStatusMap.get(agentId) == false){
            LOG.info("agentId: {} willMessage offline", agentId);
            ibmcStatusMap.remove(agentId);
//                send amqp msg
//            sendEmqpEventMsg(device.getEndpoint(), device.getDevName(), 4,  "", "info", "offline",  device.getTz(),  String.valueOf(new Date().getTime()), device.getDevName(), "",  "", "", "", true, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
        }
    }
    static public void setHeartBeat(String topic){
        String agentId = getAgentId(topic);
        IBMCMaintain ibmcHbMaintain = IBMCMaintain.getInstance();
        ConcurrentHashMap<String, String> ibmcHbMaintainMap =  ibmcHbMaintain.getMaintainMap();
        Date dt = new Date();
        Long temp = dt.getTime();
        ibmcHbMaintainMap.put(agentId, String.valueOf(temp));
        if(!ibmcStatusMap.containsKey(agentId)||ibmcStatusMap.get(agentId) == false){
            LOG.info("agentId: {} online", agentId);
            ibmcStatusMap.put(agentId, true);
//                send amqp msg
//            sendEmqpEventMsg(device.getEndpoint(), device.getDevName(), 4,  "", "info", "offline",  device.getTz(),  String.valueOf(new Date().getTime()), device.getDevName(), "",  "", "", "", true, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
        }
    }
    public SimpleMqttClient(MQTTWrapper mqttClient, MqttV3MessageReceiver mqttReceiver){
        this.mqttClient = mqttClient;
        this.mqttReceiver = mqttReceiver;
    }
    public void subscribe(String topic, int qos) {
        try {
            LOG.info("[SimpleMqttClient]Subscribe to :: "+ topic);
            mqttClient.subscribe(topic, qos);
        } catch (Exception me) {
            LOG.error("msg "+me.getMessage());
            LOG.error("loc "+me.getLocalizedMessage());
            LOG.error("cause "+me.getCause());
            LOG.error("excep "+me);
            me.printStackTrace();
        }
    }
    public void unSubscribe(String topic) {
        try {
            LOG.info("[SimpleMqttClient]unSubscribe to :: "+ topic);
            mqttClient.unSubscribe(topic);
        } catch (Exception me) {
            LOG.error("msg "+me.getMessage());
            LOG.error("loc "+me.getLocalizedMessage());
            LOG.error("cause "+me.getCause());
            LOG.error("excep "+me);
            me.printStackTrace();
        }
    }
    public void onResponse(String resp) {
        //LOG.info("Received response: " + mqttResponse);
        try {
            JSONObject result = parseResponse(resp);
            ref.set(result);
        } catch (final RuntimeException e) {
            JSONObject errorJson = new JSONObject();
            errorJson.put("code", 501);
            errorJson.put("msg", "Parse response error");
            ref.set(errorJson);
        } finally {
            latch.countDown();
        }
    }

    public String buildMsgId(){
        String msgId = UUIDUtil.getUUID();
        return msgId;
    }
    public String buildRequestMsg(String agentId, String action, String msgId, int cmd){
//        {
//            "agentId":"00000001-0000-0000-1000-CC827F29FC71",
//                "handlerName":"iBMC",
//                "commCmd":525,
//                "content":{
//            "sessionID":"B303E3DE2C062B8C148DAEF2D3F6C723",
//                    "sensorIDList":{
//                "e":[
//                {
//                    "n":"iBMC/PowerCtl/turnon",
//                        "bv":true
//                }
//      ]
//            }
//        }
//        }
        JSONObject body = new JSONObject();
        body.put("agentId", agentId);
        body.put("handlerName", "iBMC");
        body.put("commCmd", cmd);
        JSONObject content = new JSONObject();
        content.put("sessionID", msgId);
        JSONObject sensor = new JSONObject();
        JSONArray sensorList = new JSONArray();
        JSONObject sensorInfo = new JSONObject();
        sensorInfo.put("n", action);
        sensorInfo.put("bv", true);
        sensorList.add(sensorInfo);
        sensor.put("e", sensorList);
        content.put("sensorIDList", sensor);
        body.put("content", content);
        return body.toString();
    }

    public String buildRequestMsgWithValue(String agentId, String action, String value, String msgId, int cmd){
//        {
//            "agentId":"00000001-0000-0000-1000-CC827F29FC71",
//                "handlerName":"iBMC",
//                "commCmd":525,
//                "content":{
//            "sessionID":"B303E3DE2C062B8C148DAEF2D3F6C723",
//                    "sensorIDList":{
//                "e":[
//                {
//                    "n":"iBMC/PowerCtl/turnon",
//                        "bv":true
//                }
//      ]
//            }
//        }
//        }
        JSONObject body = new JSONObject();
        body.put("agentId", agentId);
        body.put("handlerName", "iBMC");
        body.put("commCmd", cmd);
        JSONObject content = new JSONObject();
        content.put("sessionID", msgId);
        JSONObject sensor = new JSONObject();
        JSONArray sensorList = new JSONArray();
        JSONObject sensorInfo = new JSONObject();
        sensorInfo.put("n", action);
        sensorInfo.put("sv", value);
        sensorList.add(sensorInfo);
        sensor.put("e", sensorList);
        content.put("sensorIDList", sensor);
        body.put("content", content);
        return body.toString();
    }
    public String buildTopic(String action, String agentId){
        String topic = "/wisepaas/RMM/"+ agentId+"/"+action;
        return topic;
    }
    public JSONObject send(String topic, String msg, String msgId){
        try {
            LOG.info("topic:"+topic+", msg:"+ msg);
            this.mqttClient.simplePublish(topic, msg);
            this.mqttReceiver.addSimpleRequest(msgId, this);
            final boolean latchTimeout = latch.await(timeout, TimeUnit.MILLISECONDS);
            if (!latchTimeout) {
                LOG.error("Request Timed Out");
                JSONObject errorJson = new JSONObject();
                errorJson.put("code", ResponseCode.SERVER_ERROR.ordinal());
                errorJson.put("msg", "request time out");
                ref.set(errorJson);
            }
        } catch (final InterruptedException e) {
            // no idea why some other thread should have interrupted this thread
            // but anyway, go ahead as if the timeout had been reached
            LOG.error("Caught an unexpected InterruptedException during execution of CoAP request " + e);
        } finally {
            mqttReceiver.removeSimpleRequest(msgId);
        }
        return ref.get();
    }

    public JSONObject parseResponse(String response){
//        {
//            "agentID": "00000001-0000-0000-1000-C400AD7CBC51",
//                "commCmd": 526,
//                "handlerName": "iBMC",
//                "content": {
//            "sessionID": "B303E3DE2C062B8C148DAEF2D3F6C723",
//                    "sensorInfoList":{
//                "e": [
//                {
//                    "n": "iBMC/PowerCtl/reset",
//                        "sv": "Success",
//                        "StatusCode": 200
//                }
//            ]
//            },
//        },
//            "sendTS": {"$date": 1499329284038}
//        }

        JSONObject resps = JSONObject.fromObject(response);
        JSONObject resp = resps.getJSONObject("content");
        JSONObject sensorInfo = resp.getJSONObject("sensorInfoList");
        JSONArray infoArray = sensorInfo.getJSONArray("e");
        JSONObject info = infoArray.getJSONObject(0);
        JSONObject result = new JSONObject();
        int resCode = info.getInt("StatusCode");
        if(resCode ==  200){
            result.put("code",  ResponseCode.CHANGED.ordinal());
        }else{
            result.put("code", ResponseCode.BAD_REQUEST.ordinal());
        }
        result.put("msg", info.getString("sv"));
        return result;
    }
//
//    {
//    "agentID":"00000001-0000-0000-1000-A0B1C2D3E4F6",
//    "commCmd":524,
//    "handlerName":"iBMC",
//    "content":
//      {
//          "sessionID":"B303E3DE2C062B8C148DAEF2D3F6C723",
//          "sensorInfoList":
//              {
//                  "e":
//                  [{"n":"iBMC/BIOS/SMBus",
//                  "sv":"FE1300400125AD0707000000F9FFFFFFFE0102FFFFFFFFFFFFFFFFFFFFFFFFFF554546493A2055534220322E3020466C617368204469736B20302E30302C2050554546493A204275696C742D696E20454649205368656C6C00FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF00FFFFFFFFFFFFFFFFFFFFFFFFFFFFFF",
//                  "StatusCode":200
//               }]}},
//           "sendTS":1603986878000
//     }
}
