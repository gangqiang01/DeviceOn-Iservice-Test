package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceUpgradeStatus;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import leshan.server.mqtt.LeshanServer;
import leshan.server.mqtt.impl.SimpleMqttClient;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.standalone.grpcImpl.GrpcImpl;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.utils.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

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
    private void get_1_bios(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws IOException {
        String deviceId = parseRequestBody.getReqBodyValue("deviceId");
        if(StringUtils.isEmpty(deviceId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(deviceId);
        if(clientDevice == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Device does not exist")).flush();
            return;
        }
        String ibmcId = clientDevice.getIbmcId();
        if(StringUtils.isEmpty(ibmcId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError(" This device does not have IBMC")).flush();
            return;
        }
        SimpleMqttClient simpleMqttClient = server.getSimpleMqttClient();
        String topic = simpleMqttClient.buildTopic(simpleMqttClient.AgentActionType, ibmcId);
        String msgId = simpleMqttClient.buildMsgId();
        String msg = simpleMqttClient.buildRequestMsg(ibmcId, simpleMqttClient.BIOSAction, msgId, simpleMqttClient.BiosCmd);
//        simpleMqttClient.subscribe(respTopic, 1);
        JSONObject response = simpleMqttClient.send(topic, msg, msgId);
//        simpleMqttClient.unSubscribe(respTopic);
        if (response.getInt("code") == ResponseCode.CHANGED.ordinal()){
            String res = response.getString("msg");
            LOG.info("get bios content:"+res);
            JSONArray result2 = ibmcUtils.getBootOrderList(res);
//            JSONObject repResult = new JSONObject();
//            repResult.put("status", ResponseCode.CHANGED);
//            repResult.put("data", result2);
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
        String func = null;
        switch(length){
            case 1:
                func = path[0];
                if(func.equals("bios")){
                    get_1_bios(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_profile_ota(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        LOG.info("profile enter");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String target =  parseRequestBody.getReqBodyValue("target");
        final String profileVersion = parseRequestBody.getReqBodyValue("installListVersion");
        final String softList = parseRequestBody.getReqBodyValue("softList");
        final String cdnUrl = parseRequestBody.getReqBodyValue("cdnUrl");
        final String extraInfo = parseRequestBody.getReqBodyValue("extraInfo");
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

    private void post_1_ibmc(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws IOException {
        final String deviceIdsList = parseRequestBody.getReqBodyValue("deviceIds");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String type = parseRequestBody.getReqBodyValue("type");
        String value = parseRequestBody.getReqBodyValue("value");
        if(StringUtils.isEmpty(type)|| StringUtils.isEmpty(taskname)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        final ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        final SimpleMqttClient simpleMqttClient = server.getSimpleMqttClient();

        int cmdCode = simpleMqttClient.PowerCtrolCmd;
        String action = "";
        if(type.equals("turnOn")){
            action = simpleMqttClient.TurnOnAction;
        }else if(type.equals("turnOff")){
            action = simpleMqttClient.TurnOffAction;
        }else if(type.equals("forceTurnOff")){
            action = simpleMqttClient.ForceShutDownAction;
        }else if(type.equals("reset")){
            action = simpleMqttClient.ResetAction;
        }else if(type.equals("biosOrder")){
            cmdCode = simpleMqttClient.BiosCmd;
            action = simpleMqttClient.BIOSAction;
            List<String> orderList = this.gson.fromJson(value, new TypeToken<List<String>>() {
            }.getType());
            value = ibmcUtils.generateSVFromDeviceCodes(orderList);
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Type error")).flush();
            return;
        }
        List<String> deviceIdArray = this.gson.fromJson(deviceIdsList, new TypeToken<List<String>>() {
        }.getType());

        final Iterator<String> otaIt = deviceIdArray.iterator();
        final String faction = action;
        final int fcmdCode = cmdCode;
        final String fvalue = value;
        Thread th = new Thread(new Runnable() {
            @Override
            public void run() {
                while (otaIt.hasNext()){
                    String deviceId = otaIt.next();
                    ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(deviceId);
                    if(clientDevice == null){
                       LOG.error("Device does not exist, id="+deviceId);
                        continue;
                    }
                    String ibmcId = clientDevice.getIbmcId();
                    if(StringUtils.isEmpty(ibmcId)){
                        LOG.error(" This device does not have IBMC, id="+deviceId);
                        continue;
                    }
                    String topic = simpleMqttClient.buildTopic(simpleMqttClient.AgentActionType, ibmcId);
                    String msgId = simpleMqttClient.buildMsgId();
                    String msg = "";
                    if(StringUtils.isEmpty(fvalue)){
                        msg = simpleMqttClient.buildRequestMsg(ibmcId, faction, msgId, fcmdCode);
                    }else{
                        msg = simpleMqttClient.buildRequestMsgWithValue(ibmcId, faction, fvalue, msgId, fcmdCode);
                    }
                    SimpleMqttContext simpleMqttContext = new SimpleMqttContext();
                    simpleMqttContext.setDeviceId(deviceId);
                    simpleMqttContext.setTopic(topic);
                    simpleMqttContext.setTaskname(taskname);
                    simpleMqttContext.setMsg(msg);
                    simpleMqttContext.setType(type);
                    simpleMqttContext.setMsgId(msgId);
                    boolean installRet =  server.getSimpleMqttQueue().offer(simpleMqttContext);
                    if (installRet == false) {
                        LOG.error("post_1_ibmc smipleMqttQueue: queue offer() fail, clientId=" + deviceId);
                    }else{
                        LOG.info("post_1_ibmc smipleMqttQueue: queue offer() success, clientId=" + deviceId);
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
                }else if(path[0].equals("ibmc")) {
                    post_1_ibmc(req, resp, parseRequestBody);
                    break;
                }else {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path or parameter");
                }
                break;

            default: {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
            }
        }
    }
}
