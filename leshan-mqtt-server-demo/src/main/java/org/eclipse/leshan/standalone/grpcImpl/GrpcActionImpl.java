package org.eclipse.leshan.standalone.grpcImpl;


import com.advantech.mdm.dbmger.bean.*;
import com.advantech.mdm.dbmger.entity.*;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import leshan.server.mqtt.impl.AutoReportResource;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.codec.digest.DigestUtils;
import org.eclipse.jetty.util.StringUtil;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.core.node.LwM2mResource;
import org.eclipse.leshan.core.node.Value;
import org.eclipse.leshan.core.request.ContentFormat;
import org.eclipse.leshan.core.request.ReadParamRequest;
import org.eclipse.leshan.core.request.WriteRequest;
import org.eclipse.leshan.core.response.LwM2mResponse;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.standalone.servlet.CommonServlet;
import org.eclipse.leshan.standalone.servlet.constant.SystemConfigType;
import org.eclipse.leshan.standalone.servlet.json.ResponseSerializer;
import org.eclipse.leshan.standalone.utils.*;
import org.eclipse.leshan.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;
import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendProfileSettingStatusMsg;

/**
 * @date ：Created in 5/16/22 6:07 PM
 * @description：grpc action
 */
public class GrpcActionImpl {
    private static final Logger LOG = LoggerFactory.getLogger(GrpcActionImpl.class);
    private  LwM2mServer server = null;
    private static volatile GrpcActionImpl instance = null;
    private Gson gson;
    private GrpcActionImpl(LwM2mServer server){
        this.server = server;
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mResponse.class, new ResponseSerializer());
        this.gson = gsonBuilder.create();
    }
    private GrpcActionImpl(){
    }

    public static GrpcActionImpl getInstance(LwM2mServer server) {
        if (instance == null) {
            synchronized(GrpcActionImpl.class){
                if(instance == null){
                    instance = new GrpcActionImpl(server);
                }
            }
        }
        return instance;
    }

    public static GrpcActionImpl getInstance() {
        if (instance == null) {
            synchronized(GrpcActionImpl.class){
                if(instance == null){
                    instance = new GrpcActionImpl();
                }
            }
        }
        return instance;
    }

    private JSONObject createResponce(int code, String msg){
        JSONObject json = new JSONObject();
        json.put("code", code);
        json.put("msg", msg);
        return json;
    }
    private JSONObject sendMsgToAgent(String msg, String clientEndpoint, String target, String method){
        JSONObject resp = new JSONObject();
        LwM2mResponse cResponse;
        String responce = "";
        Client client = server.getClientRegistry().get(clientEndpoint);
        if(client == null) {
            return createResponce(500, "Client is null");
        }
        if(method.equals("GET")){
            ReadParamRequest request = new ReadParamRequest(target, msg);
            cResponse = server.send(client, request);
;
        }else{
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            cResponse =  server.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(msg)), ContentFormat.TEXT, true));
        }

        if (cResponse == null) {
            // may success, so I can't update to fail now
            resp = createResponce(500, "Request time out");
        } else{
            if (cResponse.getCode().equals(ResponseCode.CHANGED)
                    ||cResponse.getCode().equals(ResponseCode.CREATED)
                    ||cResponse.getCode().equals(ResponseCode.DELETED)) {
                resp = createResponce(200, "success");
            }else if (cResponse.getCode().equals(ResponseCode.CONTENT)){
                responce = this.gson.toJson(cResponse);
                JSONObject respBody = JSONObject.fromObject(responce);
                JSONObject content = respBody.getJSONObject("content");
                JSONArray values = content.getJSONArray("values");
                JSONObject valueJson = JSONObject.fromObject(values.get(0));
                String value = valueJson.getString("value");
                if(msg.indexOf("get_usb_status")>-1){
                    JSONArray jsonArray = JSONArray.fromObject(value);
                    List usbList = new ArrayList();
                    try {
                        for(int i = 0; i < jsonArray.size(); i++){
                            JSONObject usbJson = JSONObject.fromObject(jsonArray.get(i));
                            String usb = usbJson.getString("usb");
                            String status = usbJson.getString("status");
                            String[] usbData = usb.split(":");
                            JSONObject result = new JSONObject();
                            result.put("status", status);
                            result.put("usb", usb);
                            UsbAnalyse usbAnalyse = new UsbAnalyse();
                            String vidpid = usbAnalyse.usbAnalyse(usbData[0], usbData[1]);
                            String[] usbname = vidpid.split(":");
                            result.put("manufacturer", usbname[0]);
                            result.put("peripheral", usbname[1]);
                            usbList.add(result);
                        }
                        value = usbList.toString();
                    }catch (IOException e){
                        LOG.error("Read Usb info error:"+e.getMessage());
                        return resp = createResponce(500, "Read Usb info error");
                    }
                }
                resp = createResponce(200, value);
            }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                resp = createResponce(500, "Not found");
            }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                resp = createResponce(500, "Agent exec error");
            }else{
                resp = createResponce(500, "Unknown error");
            }
        }
        return resp;
    }


    private boolean reportMsg(String endpoint, String appName, String funcId, String content, int type, String subDevName){
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        String devname = clientDeviceBean.getDevnameByDevId(endpoint);
        if(!StringUtil.isBlank(devname)){
            devname = devname+"/"+subDevName;
        }
        AutoReportResource.getAutoReportRegistry().reportData(endpoint, devname, appName, funcId, content, type);
        AutoReportResource.getWebsocketRegistry().reportData(endpoint, devname, appName, funcId, content, type);
        return true;
    }


    public JSONObject handleGrpcMsg(String tag, String msg){
//        LOG.info("tag:"+tag+"##body:"+msg);
        JSONObject json = null, resp = null;
        String endpoint = "", action = "";
        ClientDevice client = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        if(!StringUtils.isEmpty(msg)){
            json = JSONObject.fromObject(msg);
            if(json.has("edgeId")){
                endpoint = json.getString("edgeId");
                client = clientDeviceBean.getClientDeviceByEp(endpoint);
                if(client == null){
                    LOG.error("Not found device:"+ endpoint);
                    resp = createResponce(500, "Edge device not found");
                    return resp;
                }
            }
        }
        if(tag.equals(GrpcImpl.CONTROL)){
            if(client != null&& !client.getIsOnline()){
                LOG.error("Device is offline:"+endpoint);
                resp = createResponce(500, "Edge device is offline");
                return resp;
            }
            String taction = "", value = "";
            if(json.has("action")){
                taction = json.getString("action");
            }
            if(json.has("value")){
                value = json.getString("value");
            }

            if(taction.equals("shutdown")){
                action = "{\"pluginname\":\"devicecontrol\",\"actions\":\"{\\\"shutdown\\\":true}\"}";
                return sendMsgToAgent(action, endpoint, "/40008/0/27601", "PUT");
            }else if(taction.equals("reboot")){
                action = "{\"pluginname\":\"devicecontrol\",\"actions\":\"{\\\"reboot\\\":true}\"}";
                return sendMsgToAgent(action, endpoint, "/40008/0/27601", "PUT");
            }
        }else if(tag.equals(GrpcImpl.REPORT)){
            int type = 0;
            int level = json.getInt("level");
            switch (level){
                case 0:
                    type = 0;
                    break;
                case 1:
                    type = 2;
                    break;
                case 2:
                    type = 1;
                    break;
            }
            //alart name
            String funcId = json.getString("type");
            String content = json.getString("details");
            String subDeviceName = json.getString("deviceName");
            String appName = "event";
            content = content.replaceAll("\n"," ");
            boolean res = this.reportMsg(endpoint, appName, funcId, content, type, subDeviceName);
            if(res){
                resp = createResponce(200, "success");
            }else{
                resp = createResponce(500, "Store event to db error");
            }
        }else if(tag.equals(GrpcImpl.NOTIFICATION)){
            String details = "", notification = "", title = "", edgeId = "";
            if(json.has("notification")){
                notification = json.getString("notification");
            }
            if(json.has("type")){
                title = json.getString("type");
            }
            if(json.has("details")){
                details = json.getString("details");
            }
            try{
                byte[] titleByte = title.getBytes("utf-8");
                title = new String(titleByte, "utf-8");
                byte[] detailsByte = details.getBytes("utf-8");
                details = new String(detailsByte, "utf-8");
            }catch (UnsupportedEncodingException e){
                e.printStackTrace();
            }
            JSONArray notificationJsonArray = JSONArray.fromObject(notification);
            boolean flag = false;
            for (int i=0; i< notificationJsonArray.size(); i++){
                JSONObject notifyJson = (JSONObject)notificationJsonArray.get(i);
                String type = notifyJson.getString("type");
                String config = notifyJson.getString("config");
                if(StringUtil.isBlank(type)|| StringUtil.isBlank(config)){
                    LOG.error("Email empty:"+ config);
                    continue;
                }
                String content = String.format("%s %s %s", client.getDevName(), title, details);
                if(type.equals("email")){
                    //config is email account
                    if(EmailUtil.sendMailByEvent(config,  content)){
                        flag = true;
                    }else{
                        LOG.error("Send email error:"+ config);
                    }
                }else if(type.equals("dingding")){
                    if(NotificationUtil.sendDingDingMsg(config, content)){
                        flag = true;
                    }else{
                        LOG.error("Send dingding error:"+ config);
                    }
                }
            }
            if(flag){
                resp = createResponce(200, "success");
            }else{
                resp = createResponce(500, "Notification failed");
            }

        }else if(tag.equals(GrpcImpl.DEVICENAME)){
            return createResponce(200, client.getDevName());
        }else if(tag.equals(GrpcImpl.BATCHDEVICENAME)){
            if(!json.has("edgeIds")){
                return createResponce(500, "EdgeIds is empty");
            }
            String edgeIds = json.getString("edgeIds");
            JSONArray edgeIdsJson = JSONArray.fromObject(edgeIds);
            List<JSONObject> deviceInfos = new ArrayList<>();
            for(int i=0; i< edgeIdsJson.size(); i++){
                ClientDevice device = clientDeviceBean.getClientDeviceByEp(edgeIdsJson.get(i).toString());
                JSONObject deviceInfoJson = new JSONObject();
                deviceInfoJson.put("edgeId", edgeIdsJson.get(i).toString());
                deviceInfoJson.put("name", device.getDevName());
                deviceInfos.add(deviceInfoJson);
            }
            return createResponce(200, deviceInfos.toString());
        }else if(tag.equals(GrpcImpl.DEVICETOPODATA)){
            List<JSONObject> topoData = new JSONArray();
            DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
            DeviceGroup[] deviceGroups = deviceGroupBean.getDeviceGroupAll();
            for (int i=0; i< deviceGroups.length; i++){
                JSONObject groupJson = new JSONObject();
                String groupName = deviceGroups[i].getName();
                groupJson.put("name", groupName);
                List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(groupName);
                JSONArray deviceArray = new JSONArray();
                for(ClientDevice clientDevice: clientDevices){
                    String status = clientDevice.getIsOnline()? "online": "offline";
                    JSONObject deviceObj = new JSONObject();
                    deviceObj.put("name", clientDevice.getDevName());
                    deviceObj.put("edgeId", clientDevice.getEndpoint());
                    deviceObj.put("status", status);
                    deviceArray.add(deviceObj);
                }
                groupJson.put("children", deviceArray);
                topoData.add(groupJson);
            }
            return createResponce(200, topoData.toString());
        }else if(tag.equals(GrpcImpl.VERIFYTOKEN)){
            if(!json.has("token")){
                return createResponce(500, "Token is empty");
            }
            if(!json.has("header")){
                return createResponce(500, "Header is empty");
            }
            String token = json.getString("token");
            String header = json.getString("header");
            boolean flag = false;
            if(header.equals(CommonServlet.headerName)){
                try{
                    String res = JwtUtil.getSubject(token);
                    if(res != null){
                        flag = true;
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }else{
                if(CommonServlet.isSrpToken(token)){
                    flag = true;
                }
            }
            if(flag){
                return createResponce(200, "");
            }

            return createResponce(500, "Verify token error");
        }else if(tag.equals(GrpcImpl.LOGIN)){
            if(!json.has("username")){
                return createResponce(500, "Username is empty");
            }
            if(!json.has("password")){
                return createResponce(500, "Password is empty");
            }
            String username = json.getString("username");
            String password = json.getString("password");
            UserBean userBean = new UserBean();
            User user = userBean.getUserByUserName(username);
            if(user == null){
                return createResponce(500, "User does not exist");
            }
            String encodePwd = DigestUtils.md5Hex(password);
            if(user.getPasswd().equals(encodePwd)){
                String token = JwtUtil.generateToken(username, 1000*60*60);
                return createResponce(200, token);

            }else {
                return createResponce(500, "Username or password error");
            }
        } else if(tag.equals(GrpcImpl.PARENTDEVICE)){
            List<ClientDevice> deviceList =  clientDeviceBean.getClientDeviceAllByIthingsEnable("true");
            JSONArray deviceArray = new JSONArray();
            for(ClientDevice device: deviceList){
                if(device.getIsOnline()) {
                    JSONObject deviceObj = new JSONObject();
                    deviceObj.put("name", device.getDevName());
                    deviceObj.put("edgeId", device.getEndpoint());
                    deviceArray.add(deviceObj);
                }
            }
            return createResponce(200, deviceArray.toString());
        } else if(tag.equals(GrpcImpl.AMQP)){
            if(json.getString("type").equals("event")|| json.getString("type").equals("recover")){
                if(!json.has("modelName")){
                    return createResponce(500, "ModelName is empty");
                }
                if(!json.has("eventName")){
                    return createResponce(500, "EventName is empty");
                }

                if(!json.has("deviceName")){
                    return createResponce(500, "DeviceName is empty");
                }

                if(!json.has("time")){
                    return createResponce(500, "Time is empty");
                }
                long timeTemp = new Date().getTime();
                String modelName = json.getString("modelName");
                String eventName = json.getString("eventName");
                String deviceName = json.getString("deviceName");
                if(json.has("time")){
                    timeTemp = json.getLong("time");
                }
                if(json.getString("type").equals("event")){
                    sendEmqpEventMsg(endpoint, client.getDevName(), 1, eventName, "peripheral", eventName, client.getTz(), String.valueOf(timeTemp), deviceName, deviceName, "", "", "", false, "", "", "", "", "", "", "", "");
                }else{
                    sendEmqpEventMsg(endpoint, client.getDevName(), 0, eventName, "peripheral", eventName, client.getTz(), String.valueOf(timeTemp), deviceName, deviceName, "", "", "", false, "", "", "", "", "", "", "", "");
                }

//            body:{"type":"peripheral","version":"1.0.0","status":1,"msgType":3}
            }else if(json.getString("type").equals("peripheral")){
                String version = json.getString("version");
                int status = json.getInt("status");
                int type = json.getInt("msgType");
                int errorCode = OtaCode.NO_ERROR;
                if(status == 0){
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                }
                
                sendProfileSettingStatusMsg(endpoint,  status, client.getTz(), String.valueOf(new Date().getTime()), version, type, errorCode);
            }
            return createResponce(200, "");
        }else{
            resp = createResponce(500, "Tag error");

        }
        return resp;
    }

    public static void sendNotification(String deviceName, String name, String description){
        SystemConfigBean systemConfigBean = new SystemConfigBean();
        List<SystemConfig> systemConfigs = systemConfigBean.getSystemConfigByType(SystemConfigType.NOTIFICATION);
        if(systemConfigs.size() > 0){
            SystemConfig systemConfig =systemConfigs.get(0);
            String notifyData = systemConfig.getCemailserver();
            if(!StringUtil.isBlank(notifyData)){
                JSONObject json = JSONObject.fromObject(notifyData);
                String content = String.format("%s %s %s", deviceName, name, description);
                if(json.has("email")){
                    String email = json.getString("email");
                    if(!StringUtil.isBlank(email)){
                        if(EmailUtil.sendMailByEvent(email,  content)){
                            LOG.info("Send email success:"+ email);
                        }else{
                            LOG.error("Send email error:"+ email);
                        }
                    }
                }

                if(json.has("dingding")){
                    String dingding = json.getString("dingding");
                    if(!StringUtil.isBlank(dingding)){
                        if(NotificationUtil.sendDingDingMsg(dingding, content)){
                            LOG.info("Send dingding success:"+ dingding);
                        }else{
                            LOG.error("Send dingding error:"+ dingding);
                        }
                    }

                }
            }
        }
    }

}
