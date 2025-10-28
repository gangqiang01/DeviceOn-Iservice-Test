package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.entity.DeviceUpgradeStatus;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import leshan.server.mqtt.LeshanServer;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.standalone.grpcImpl.GrpcImpl;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.utils.DeployContext;
import org.eclipse.leshan.standalone.utils.DeviceOnProfileContext;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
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

    private final LwM2mServer server;
    private final Gson gson;
    public DeviceOnServlet(LwM2mServer server) {
        this.server = server;
        //reporter.start(3, TimeUnit.SECONDS);
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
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
