package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import leshan.server.mqtt.LeshanServer;
import leshan.server.mqtt.impl.ClientManager;
import leshan.server.mqtt.impl.SimpleMqttClient;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.utils.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import static leshan.server.mqtt.impl.SimpleMqttClient.SUCCESS_STATUS_CODE;
import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpCallBackStatusMsg;
import static org.eclipse.leshan.standalone.utils.OtaCode.ERROR_EXEC_ERROR;

/**
 * @date ：Created in 9/13/22 3:00 PM
 * @description：api for deviceon
 */
public class DeviceOnServlet  extends CommonServlet{
    private static final Logger LOG = LoggerFactory.getLogger(DeviceOnServlet.class);

    private final LeshanServer server;
    private final Gson gson;
    public DeviceOnServlet(LeshanServer server) {
        this.server = server;
        //reporter.start(3, TimeUnit.SECONDS);
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }
    private void get_2_bios(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws IOException {
        String deviceId = parseRequestBody.getReqBodyValue("deviceId");
        if(StringUtils.isEmpty(deviceId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        ClientDevice clientDevice = ClientManager.get(deviceId);
        if(clientDevice == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Device does not exist")).flush();
            return;
        }
        String ibmcId = clientDevice.getIbmcId();
        if(StringUtils.isEmpty(ibmcId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError(" This device does not have OOB")).flush();
            return;
        }

        if(SimpleMqttClient.ibmcStatusMap.containsKey(ibmcId)&& !SimpleMqttClient.ibmcStatusMap.get(ibmcId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("The oob module of the device is not online")).flush();
            return;
        }
        SimpleMqttClient simpleMqttClient = server.getSimpleMqttClient();
        String topic = simpleMqttClient.buildTopic(simpleMqttClient.AGENT_ACTION_TYPE, ibmcId);
        String msgId = simpleMqttClient.generateMessageId();
        String msg = simpleMqttClient.buildRequestMessage(ibmcId, simpleMqttClient.BIOS_ACTION, msgId, simpleMqttClient.BIOS_CMD);
//        simpleMqttClient.subscribe(respTopic, 1);
        JSONObject response = simpleMqttClient.send(topic, msg, msgId);
//        simpleMqttClient.unSubscribe(respTopic);
        if (response.getInt("code") == SUCCESS_STATUS_CODE){
            String res = response.getString("msg");
            JSONArray result2 = ibmcUtils.getBootOrderList(res);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result2);
            return;
        }else{
            String errorMsg = response.getString("msg");
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError(errorMsg)).flush();
            return;
        }
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;

        if (path.length < 1) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Invalid path")).flush();
            return;
        }
        switch(length){
            case 2:
                if(path[0].equals("oob")){
                    if(path[1].equals("bios")){
                        get_2_bios(req, resp, parseRequestBody);
                        break;
                    }
                    break;
                }
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_profile_ota(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
//        LOG.info("profile enter");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String target =  parseRequestBody.getReqBodyValue("target");
        final String profileVersion = parseRequestBody.getReqBodyValue("installListVersion");
        final String softList = parseRequestBody.getReqBodyValue("softList");
        final String cdnUrl = parseRequestBody.getReqBodyValue("cdnUrl");
        final String extraInfo = parseRequestBody.getReqBodyValue("extraInfo");
        final String taskType = parseRequestBody.getReqBodyValue("taskType");
        List<String> deviceIdArray = this.gson.fromJson(deviceIdsList, new TypeToken<List<String>>() {
        }.getType());

        final Iterator<String> otaIt = deviceIdArray.iterator();

        Thread otaTh = new Thread(new Runnable() {
            @Override
            public void run() {
                while (otaIt.hasNext()){
                    String deviceId = otaIt.next();
                    DeviceOnProfileContext deviceOnProfileContext = new DeviceOnProfileContext();
                    deviceOnProfileContext.setDeviceId(deviceId);
                    deviceOnProfileContext.setTaskName(taskname);
                    deviceOnProfileContext.setTarget(target);
                    deviceOnProfileContext.setContent(softList);
                    deviceOnProfileContext.setProfileVersion(profileVersion);
                    deviceOnProfileContext.setCdnUrl(cdnUrl);
                    deviceOnProfileContext.setExtraInfo(extraInfo);
                    deviceOnProfileContext.setTaskType(taskType);
                    if (server instanceof LeshanServer) {
                        boolean installRet = ((LeshanServer) server).getDeviceOnProfileQueue().offer(deviceOnProfileContext);
                        if (installRet) {
                            LeshanServer.profileMap.put(String.format("%s%s",deviceId, taskname), true);
                        }else{
                            LOG.error("Profile ota error: queue offer() fail, clientId=" + deviceId);
                        }
                    }else {
                        LOG.error("[post_1_profile ota] thread:server type unknown");
                    }
                }
            }
        });
        otaTh.start();

        try{
            Thread.sleep(3000);

        }catch (Exception e){
            e.printStackTrace();
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_1_bsp_ota(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        LOG.info("profile enter");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String target =  parseRequestBody.getReqBodyValue("target");
        final String version = parseRequestBody.getReqBodyValue("version");
        final String boardname = parseRequestBody.getReqBodyValue("boardname");
        final String cdnUrl = parseRequestBody.getReqBodyValue("cdnUrl");
        final String address = parseRequestBody.getReqBodyValue("address");
        final String extraInfo = parseRequestBody.getReqBodyValue("extraInfo");
        List<String> deviceIdArray = this.gson.fromJson(deviceIdsList, new TypeToken<List<String>>() {
        }.getType());

        final Iterator<String> otaIt = deviceIdArray.iterator();

        Thread otaTh = new Thread(new Runnable() {
            @Override
            public void run() {
                while (otaIt.hasNext()){
                    String deviceId = otaIt.next();
                    DeployContext dpContext = new DeployContext(taskname, "sysbsp", "", version, address, boardname);
                    dpContext.setEndpoint(deviceId);
                    dpContext.setTarget(target);
                    dpContext.setCdnUrl(cdnUrl);
                    dpContext.setExtraInfo(extraInfo);
                    if (server instanceof LeshanServer) {
                        boolean ret = ((LeshanServer) server).getQueue().offer(dpContext);
                        if (ret == true) {
                            LeshanServer.bspMap.put(String.format("%s%s",deviceId, taskname), true);
                        }else{
                            LOG.error("bsp ota error: queue offer() fail, clientId=" + deviceId);
                        }
                    } else {
                        LOG.error("[ota bsp] thread:server type unknown");
                    }
                }
            }
        });
        otaTh.start();

        try{
            Thread.sleep(3000);

        }catch (Exception e){
            e.printStackTrace();
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_1_set_periptheral(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String peripherals =  parseRequestBody.getReqBodyValue("peripherals");
        List<String> deviceIdArray = this.gson.fromJson(deviceIdsList, new TypeToken<List<String>>() {
        }.getType());
        final Iterator<String> otaIt = deviceIdArray.iterator();

        Thread otaTh = new Thread(new Runnable() {
            @Override
            public void run() {
            while (otaIt.hasNext()){
                String deviceId = otaIt.next();
//                GrpcImpl grpcImpl = GrpcImpl.getInstance();
//                grpcImpl.reportIthingsPeripheralMsg(peripherals, deviceId);
            }
            }
        });
        otaTh.start();

        try{
            Thread.sleep(3000);

        }catch (Exception e){
            e.printStackTrace();
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_1_profile_set_value(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String target =  parseRequestBody.getReqBodyValue("target");
        final String profileVersion = parseRequestBody.getReqBodyValue("version");
        final String value = parseRequestBody.getReqBodyValue("value");
        List<String> deviceIdArray = this.gson.fromJson(deviceIdsList, new TypeToken<List<String>>() {
        }.getType());

        final Iterator<String> otaIt = deviceIdArray.iterator();

        Thread otaTh = new Thread(new Runnable() {
            @Override
            public void run() {
                while (otaIt.hasNext()){
                    String deviceId = otaIt.next();
                    DeviceOnProfileContext deviceOnProfileContext = new DeviceOnProfileContext();
                    deviceOnProfileContext.setDeviceId(deviceId);
                    deviceOnProfileContext.setTaskName(taskname);
                    deviceOnProfileContext.setTarget(target);
                    deviceOnProfileContext.setContent(value);
                    deviceOnProfileContext.setProfileVersion(profileVersion);
                    if (server instanceof LeshanServer) {

                        //批量同步消息
                        if(target.equals(StatusType.START_MDNS)|| target.equals(StatusType.STOP_MDNS)){
                            boolean installRet = ((LeshanServer) server).getDeviceOnBatchExecQueue().offer(deviceOnProfileContext);
                            if(installRet == false){
                                LOG.error("Device on batch exec error: queue offer() fail, clientId=" + deviceId);
                            }
                        }else{
                            boolean installRet = ((LeshanServer) server).getDeviceOnProfileQueue().offer(deviceOnProfileContext);
                            if (installRet) {
                                LeshanServer.profileMap.put(String.format("%s%s",deviceId, taskname), true);
                            }else{
                                LOG.error("Profile ota error: queue offer() fail, clientId=" + deviceId);
                            }
                        }

                    }else {
                        LOG.error("[post_1_profile ota] thread:server type unknown");
                    }
                }
            }
        });
        otaTh.start();
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_2_powerControl(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws IOException {
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String type = parseRequestBody.getReqBodyValue("type");
        if(StringUtils.isEmpty(type)|| StringUtils.isEmpty(taskname)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        final SimpleMqttClient simpleMqttClient = server.getSimpleMqttClient();
        String action = "";
        if(type.equals("turnOn")){
            action = simpleMqttClient.TURN_ON_ACTION;
        }else if(type.equals("turnOff")){
            action = simpleMqttClient.TURN_OFF_ACTION;
        }else if(type.equals("forceTurnOff")){
            action = simpleMqttClient.FORCE_SHUTDOWN_ACTION;
        }else if(type.equals("reset")){
            action = simpleMqttClient.RESET_ACTION;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Type error")).flush();
            return;
        }
        List<String> deviceIdArray = this.gson.fromJson(deviceIdsList, new TypeToken<List<String>>() {
        }.getType());

        final Iterator<String> otaIt = deviceIdArray.iterator();
        final String faction = action;
        Thread th = new Thread(new Runnable() {
            @Override
            public void run() {
                while (otaIt.hasNext()){
                    String deviceId = otaIt.next();
                    ClientDevice clientDevice = ClientManager.get(deviceId);
                    if(clientDevice == null){
                       LOG.error("Device does not exist, id="+deviceId);
                        sendEmqpCallBackStatusMsg(deviceId, taskname, OtaCode.OTA_UPDATE_STATUS_FAIL, ERROR_EXEC_ERROR ,type, clientDevice.getTz(), String.valueOf(new Date().getTime()),"", "", "Device does not exist");
                        continue;
                    }
                    String ibmcId = clientDevice.getIbmcId();
                    if(StringUtils.isEmpty(ibmcId)){
                        LOG.error(" This device does not have IBMC, id="+deviceId);
                        sendEmqpCallBackStatusMsg(deviceId, taskname, OtaCode.OTA_UPDATE_STATUS_FAIL, ERROR_EXEC_ERROR ,type, clientDevice.getTz(), String.valueOf(new Date().getTime()),"", "", "The Device does not have OOB");
                        continue;
                    }

                    if(SimpleMqttClient.ibmcStatusMap.containsKey(ibmcId)&& !SimpleMqttClient.ibmcStatusMap.get(ibmcId)){
                        LOG.error("The oob module of the device is not online");
                        sendEmqpCallBackStatusMsg(deviceId, taskname, OtaCode.OTA_UPDATE_STATUS_FAIL, ERROR_EXEC_ERROR ,type, clientDevice.getTz(), String.valueOf(new Date().getTime()),"", "", "The oob module of the device is not online");
                        continue;
                    }
                    String topic = simpleMqttClient.buildTopic(simpleMqttClient.AGENT_ACTION_TYPE, ibmcId);
                    String msgId = simpleMqttClient.generateMessageId();
                    String msg = simpleMqttClient.buildRequestMessage(ibmcId, faction, msgId, simpleMqttClient.POWER_CONTROL_CMD);
                    SimpleMqttContext simpleMqttContext = new SimpleMqttContext();
                    simpleMqttContext.setDeviceId(deviceId);
                    simpleMqttContext.setTopic(topic);
                    simpleMqttContext.setTaskname(taskname);
                    simpleMqttContext.setMsg(msg);
                    simpleMqttContext.setType(type);
                    simpleMqttContext.setMsgId(msgId);
                    boolean installRet =  server.getSimpleMqttQueue().offer(simpleMqttContext);
                    if (installRet == false) {
                        LOG.error("post_1_powerControl smipleMqttQueue: queue offer() fail, clientId=" + deviceId);
                    }else{
                        LOG.info("post_1_powerControl smipleMqttQueue: queue offer() success, clientId=" + deviceId);
                    }
                }
            }
        });
        th.start();
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_2_bios(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws IOException {
        final String deviceId = parseRequestBody.getReqBodyValue("deviceId");
        String bootOptions = parseRequestBody.getReqBodyValue("bootOptions");
        if(StringUtils.isEmpty(deviceId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        final SimpleMqttClient simpleMqttClient = server.getSimpleMqttClient();
        List<JSONObject> orderList = this.gson.fromJson(bootOptions, new TypeToken<List<JSONObject>>() {
        }.getType());
        List<String> orderData = ibmcUtils.extractIdsByOrder(orderList);
        LOG.info("orderData:"+orderData);
        String value = ibmcUtils.generateSVFromDeviceCodes(orderData);
        ClientDevice clientDevice = ClientManager.get(deviceId);
        if(clientDevice == null){
            LOG.error("Device does not exist, id="+deviceId);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Device does not exist")).flush();
            return;
        }
        String ibmcId = clientDevice.getIbmcId();
        if(StringUtils.isEmpty(ibmcId)){
            LOG.error(" This device does not have IBMC, id="+deviceId);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("This device does not have OOB")).flush();
            return;
        }
        if(SimpleMqttClient.ibmcStatusMap.containsKey(ibmcId)&& !SimpleMqttClient.ibmcStatusMap.get(ibmcId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("The oob module of the device is not online")).flush();
            return;
        }
        String topic = simpleMqttClient.buildTopic(simpleMqttClient.AGENT_ACTION_TYPE, ibmcId);
        String msgId = simpleMqttClient.generateMessageId();
        String msg  = simpleMqttClient.buildRequestMessageWithValue(ibmcId, simpleMqttClient.BIOS_ACTION, value, msgId, simpleMqttClient.BIOS_CMD);
        JSONObject response = simpleMqttClient.send(topic, msg, msgId);
        LOG.info("[post_1_bios]responce: {}, msgId:{}", response.toString(), msgId);
        if (response.getInt("code") != SUCCESS_STATUS_CODE){
            String errorMsg = response.getString("msg");
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError(errorMsg)).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 1:
                if(path[0].equals("otaProfile")){
                    post_1_profile_ota(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("otaBsp")){
                    post_1_bsp_ota(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("setPeripheral")){
                    post_1_set_periptheral(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("setValue")){
                    post_1_profile_set_value(req, resp, parseRequestBody);
                    break;
                }
                break;
            case 2:
//                /oob/powerContorl
                if(path[0].equals("oob")){
                    if(path[1].equals("powerControl")) {
                        post_2_powerControl(req, resp, parseRequestBody);
                        break;
                    }else if(path[1].equals("bios")) {
                        post_2_bios(req, resp, parseRequestBody);
                        break;
                    }
                }
                break;
            default: {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
            }
        }
    }
}
