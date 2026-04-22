package org.eclipse.leshan.standalone.deviceonChannel;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.UUID;

import static org.eclipse.leshan.standalone.deviceonChannel.MessageBuilder.*;

/**
 * @date ：Created in 4/7/22 10:03 AM
 * @description：
 */
public class AMQPSender {
    private static final Logger LOG = LoggerFactory.getLogger(AMQPSender.class);

    public static void sendDeviceProxyStatusMsg(String endpoint, String taskname, int status, String tz, String tc,  String errorInfo, String enrollCode){
        //report deviceon

        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("taskname", taskname);
        json.put("status", status);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("enrollCode", enrollCode);
        json.put("errorInfo", errorInfo);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(device_proxy_status, msg);
    }

    public static void sendProfileSettingStatusMsg(String endpoint, int status, String tz, String tc, String version, int type, int errorCode, String errorInfo, String errorMsg){
        //report deviceon

        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("status", status);
        json.put("errorCode", errorCode);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("type", type);
        json.put("version", version);
        json.put("errorMsg", errorMsg);
        json.put("errorInfo", errorInfo);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(profile_setting_status, msg);
    }
//profileSetting status
    public static void sendProfileSettingDeployMsg(
            String endpoint,
            String dpName,
            int updstatus,
            int errorcode,
            String target,
            String tz,
            String tc,
            String fileName,
            String pkgName,
            String version,
            String profileVersion,
            String pkgExtraInfo,
            String protocolVersion){
        //report deviceon
        int handleCode = 0;
        if(updstatus == OtaCode.OTA_UPDATE_STATUS_SUCCESS){
            handleCode = 200;
            //The installation software already exists
        }else if(errorcode == 208){
            handleCode = 400;
        }else if(updstatus == OtaCode.OTA_UPDATE_STATUS_FAIL){
            handleCode = 500;
        }

        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("taskName", dpName);
        json.put("handleCode", handleCode);
        json.put("errorCode", errorcode);
        json.put("handleMsg", "");
        json.put("handleTz", new Date().getTime());
        json.put("actionCode", target);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("fileName", fileName);
        json.put("pkgName",pkgName);
        json.put("version", version);
        json.put("profileVersion", profileVersion);
        json.put("pkgExtraInfo", pkgExtraInfo);
        json.put("protocolVersion", protocolVersion);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        //卸载android&windows&linux app
        if(target.equals("/40004/0/30002")||target.equals("/50001/0/30002")|| target.equals("/60001/0/30002")){
            amqpExchange.send(profile_setting_undeploy, msg);
        }else{
            amqpExchange.send(profile_setting_deploy, msg);
        }
    }
//callBack status
    public static void sendEmqpCallBackStatusMsg(
            String endpoint,
            String dpName,
            int updstatus,
            int errorcode,
            String actionCode,
            String tz,
            String tc,
            String extra,
            String protocolVersion,
            String errorMsg){
        //report deviceon
        int handleCode = 0;
        if(updstatus == OtaCode.OTA_UPDATE_STATUS_SUCCESS){
            handleCode = 200;
        }else if(errorcode == 208){
            handleCode = 400;
        }else if(updstatus == OtaCode.OTA_UPDATE_STATUS_FAIL){
            handleCode = 500;
        }

        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("taskName", dpName);
        json.put("handleCode", handleCode);
        json.put("errorCode", errorcode);
        json.put("handleMsg", "");
        json.put("handleTz", new Date().getTime());
        json.put("actionCode", actionCode);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("errorMsg", errorMsg);
        json.put("extraInfo", extra);
        json.put("protocolVersion", protocolVersion);

        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(callback_queue_name, msg);
    }

    public static void sendEventTrendMsg(
            String endpoint,
            String trendMsg){
        JSONArray msgArray = JSONArray.fromObject(trendMsg);

        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsgArray(endpoint, msgArray);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(event_trend_notice, msg);
    }

    public static void sendEventTrendMsg(
            String endpoint,
            String tz,
            String tc,
            String eventGroupId,
            String name,
            String eventType,
            String status,
            String  value,
            String ruleInfo){
//        LOG.info(trendMsg);
        JSONArray agentMsgs = new JSONArray();
        JSONObject json = new JSONObject();
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("eventGroupId", eventGroupId);
        json.put("eventType", eventType);
        json.put("status", status);
        json.put("value", value);
        json.put("name", name);
        json.put("ruleInfo", ruleInfo);
        agentMsgs.add(json);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsgArray(endpoint, agentMsgs);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(event_trend_notice, msg);
    }

    public static void sendEmqpEventMsg(
            String endpoint,
            String devname,
            int type,
            String content,
            String appname,
            String eventType,
            String tz,
            String tc,
            String targetName,
            String value,
            String agentVersion,
            String sign,
            String batSdkInfo,
            boolean isRecoverOnline,
            String manufacturer,
            String serialNumber,
            String cpuMode,
            String bios,
            String ip,
            String os,
            String boardname,
            String osInfo,
            String spsVer,
            String bspProp,
            String onlineMode,
            String lng,
            String lat,
            String spsDeviceOwner,
            String mac){
        sendEmqpEventMsg(
                endpoint, devname, type, content,appname, eventType, tz, tc, targetName,
                value, agentVersion, sign, batSdkInfo, isRecoverOnline, manufacturer, serialNumber, cpuMode, bios, ip, os, boardname,osInfo,
                spsVer, bspProp, onlineMode,lng, lat, spsDeviceOwner, mac, null, null, null, null, null, null, null, null, null, null, null);
    }
    //deviceon  agent report msg to DO
    public static void sendEmqpEventMsg(
            String endpoint,
            String devname,
            int type,
            String content,
            String appname,
            String eventType,
            String tz,
            String tc,
            String targetName,
            String value,
            String agentVersion,
            String sign,
            String batSdkInfo,
            boolean isRecoverOnline,
            String manufacturer,
            String serialNumber,
            String cpuMode,
            String bios,
            String ip,
            String os,
            String boardname,
            String osInfo,
            String spsVer,
            String bspProp,
            String onlineMode,
            String lng,
            String lat,
            String spsDeviceOwner,
            String mac,
            Boolean autoRegister,
            String osVersion,
            String net_type,
            Integer oob_status,
            String oob_controller,
            String oob_module_name,
            String oob_net_type,
            String oob_ip_address,
            String oob_mac_address,
            String oob_main_board_mac,
            String oob_firmware_version){
//        switch appname to category
        int category = 4;
        switch (appname){
            case "software":
                category = 2;
                break;
            case "hardware":
                category = 1;
                break;
            case "peripheral":
                category = 3;
                break;
            case "info":
                category = 4;
                break;
            case "battery":
                category = 6;
                break;
            case "network_status":
                category = 7;
                break;
            case "device_security":
                category = 12;
                break;
            case "software_change":
                category = 14;
        }
        //switch type to level
        String level = "info";
        switch (type){
            case 0:
                level = "info";
                break;
            case 1:
                level = "error";
                break;
            case 2:
                level = "warning";
                break;
            case 3:
                level = "fatal";
                break;
        }
        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("deviceName", devname);
        json.put("level", level);
        json.put("detail", content);
        json.put("eventType", eventType);
        json.put("category", category);
        json.put("targetName", targetName);
        json.put("value", value);
        json.put("ruleText","");
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("ip", ip);
        json.put("boardname", boardname);
        json.put("osType", os);
        json.put("agentVersion", agentVersion);
        json.put("signInfo", sign);
        json.put("peripheralInfo", batSdkInfo);
        json.put("isRecoverOnline", isRecoverOnline);
        json.put("manufacturer", manufacturer);
        json.put("serialNumber", serialNumber);
        json.put("cpuMode", cpuMode);
        json.put("bios", bios);
        json.put("osInfo", osInfo);
        json.put("spsVersion", spsVer);
        json.put("bspProp", bspProp);
        json.put("onlineMode", onlineMode);
        json.put("longitude", lng);
        json.put("latitude", lat);
        json.put("spsDeviceOwner", spsDeviceOwner);
        json.put("mac", mac);
        json.put("autoRegister", autoRegister);
        json.put("osVersion", osVersion);
        json.put("net_type", net_type);
        json.put("oob_status", oob_status);
        json.put("oob_controller", oob_controller);
        json.put("oob_module_name", oob_module_name);
        json.put("oob_net_type", oob_net_type);
        json.put("oob_ip_address", oob_ip_address);
        json.put("oob_mac_address", oob_mac_address);
        json.put("oob_main_board_mac", oob_main_board_mac);
        json.put("oob_firmware_version", oob_firmware_version);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(event_queue_name, msg);
    }
    public static void sendEmqpEventMsg(String deviceId, String deviceName, String appname, String eventType, int oobStatus){
        sendEmqpEventMsg(deviceId, deviceName, 4, "", appname, eventType, "", "", "", "", "", "", "", false, "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", false, "",
                "", oobStatus, "", "", "", "", "", "", "");
    }

    public static void sendEmqpRegistryMsg(
            String endpoint,
            String dpName,
            String ip,
            String boardname,
            String os ,
            String tz,
            String tc,
            String iotKey,
            String location,
            String tenantId,
            String mode,
            String battery,
            String agentVersion,
            String sign,
            String batSdkInfo,
            String manufacturer,
            String serialNumber,
            String cpuMode,
            String bios,
            String osInfo,
            String spsVer,
            String bspProp,
            String onlineMode,
            String spsDeviceOwner,
            String mac,
            boolean autoRegister,
            String osVersion,
            String net_type,
            Integer oob_status,
            String oob_controller,
            String oob_module_name,
            String oob_net_type,
            String oob_ip_address,
            String oob_mac_address,
            String oob_main_board_mac,
            String oob_firmware_version){
        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("deviceName", dpName);
        json.put("ip", ip);
        json.put("boardname", boardname);
        json.put("iotKey", iotKey);
        json.put("location", location);
        json.put("tenantId", tenantId);
        json.put("mode", mode);
        json.put("osType", os);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("agentVersion", agentVersion);
        json.put("signInfo", sign);
        json.put("peripheralInfo", batSdkInfo);
        json.put("manufacturer", manufacturer);
        json.put("serialNumber", serialNumber);
        json.put("cpuMode", cpuMode);
        json.put("bios", bios);
        json.put("osInfo", osInfo);
        json.put("spsVersion", spsVer);
        json.put("bspProp", bspProp);
        json.put("spsDeviceOwner", spsDeviceOwner);
        json.put("mac", mac);
        json.put("autoRegister", autoRegister);
        json.put("osVersion", osVersion);
        if(battery!= null&& battery.equals("true")){
            json.put("battery", true);
        }else{
            json.put("battery", false);
        }
        json.put("onlineMode", onlineMode);
        json.put("net_type", net_type);
        json.put("oob_status", oob_status);
        json.put("oob_controller", oob_controller);
        json.put("oob_module_name", oob_module_name);
        json.put("oob_net_type", oob_net_type);
        json.put("oob_ip_address", oob_ip_address);
        json.put("oob_mac_address", oob_mac_address);
        json.put("oob_main_board_mac", oob_main_board_mac);
        json.put("oob_firmware_version", oob_firmware_version);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(register_queue_name, msg);
    }

    public static void sendEmqpEventPkgMsg(
            String endpoint,
            String tz,
            String tc,
            String category,
            String eventType,
            String pkg,
            String pkgVersion){
        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("category", category);
        json.put("eventType", eventType);
        json.put("pkg", pkg);
        json.put("pkgVersion", pkgVersion);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(event_pkg_queue_name, msg);
    }

    public static void sendEmqpServiceDetectMsg(
            String endpoint,
            String tz,
            String tc,
            String uuid,
            String keywords,
            String address,
            int status){
        JSONObject json = new JSONObject();
        json.put("deviceId", endpoint);
        json.put("tz",tz);
        json.put("tc", tc);
        json.put("uuid", uuid);
        json.put("keywords", keywords);
        json.put("address", address);
        json.put("status", status);
        MessageBuilder messageBuilder = new MessageBuilder();
        String msg = messageBuilder.getRequestMsg(endpoint, json);
        AMQPExchange amqpExchange = new AMQPExchange(AMQPServer.connectionFactory);
        amqpExchange.send(event_service_detect_name, msg);
    }
}
