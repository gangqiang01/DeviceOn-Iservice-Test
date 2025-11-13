package org.eclipse.leshan.standalone.deviceonChannel;

import net.sf.json.JSON;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.util.TimeZone;
import java.util.UUID;
import java.util.Date;
import org.eclipse.leshan.standalone.deviceonChannel.util.AESUtil;
/**
 * @date ：Created in 3/28/22 4:41 PM
 * @description：
 */
public class MessageBuilder {
    private String serverId = "56781";
    private String AES_SIGN = "88888888";
    private String encodeRules = "AES";
    private String tz = TimeZone.getDefault().getID();
    private String atz = TimeZone.getDefault().getID();
    public static String register_queue_name = "device_register";
    public static String event_queue_name = "event_notice";
    public static String callback_queue_name = "callback_notice";
    public static String profile_setting_status = "profile_setting_status";
    public static String profile_setting_deploy = "profile_setting_deploy";
    public static String profile_setting_undeploy = "profile_setting_undeploy";
    public static String event_trend_notice = "event_trend_notice";
    public static String event_pkg_queue_name = "event_pkg";
    public static String event_service_detect_name = "agent_port_status";
    public static String device_proxy_status = "device_proxy_status";


    public String getRequestMsg(String deviceId, JSONObject agentMessageJson){
        String agentMessageId= UUID.randomUUID().toString();
        String messageId= UUID.randomUUID().toString();
        long atc = new Date().getTime();
        agentMessageJson.put("id", agentMessageId);
//        agentMessageJson.put("tz",atz);
//        agentMessageJson.put("tc", atc);
        String agentMessage = agentMessageJson.toString();

        long tc = new Date().getTime();
        String content = messageId+ deviceId+ serverId+ tc+ AES_SIGN;
        String signature = AESUtil.AESEncode(encodeRules, content);
        JSONObject jsonObject = new JSONObject();

        jsonObject.put("id", messageId);
        jsonObject.put("serverId", serverId);
        jsonObject.put("tz", tz);
        jsonObject.put("tc", tc);
        jsonObject.put("signature", signature);
        jsonObject.put("message",agentMessage);
        return jsonObject.toString();
    }

    public String getRequestMsgArray(String deviceId, JSONArray agentMessageJson){
        String messageId= UUID.randomUUID().toString();
        JSONArray MsgData = new JSONArray();
        for(int index = 0; index< agentMessageJson.size(); index++){
            JSONObject agentMsg = JSONObject.fromObject(agentMessageJson.get(index));
            agentMsg.put("id", UUID.randomUUID().toString());
            agentMsg.put("deviceId", deviceId);
            MsgData.add(agentMsg);
        }
        String agentMessage = MsgData.toString();

        long tc = new Date().getTime();
        String content = messageId+ deviceId+ serverId+ tc+ AES_SIGN;
        String signature = AESUtil.AESEncode(encodeRules, content);
        JSONObject jsonObject = new JSONObject();

        jsonObject.put("id", messageId);
        jsonObject.put("serverId", serverId);
        jsonObject.put("tz", tz);
        jsonObject.put("tc", tc);
        jsonObject.put("signature", signature);
        jsonObject.put("message",agentMessage);
        return jsonObject.toString();
    }
}
