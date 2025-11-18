/*
 * Copyright (c) 2013, Sierra Wireless
 *
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *
 *     * Redistributions of source code must retain the above copyright notice,
 *       this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above copyright notice,
 *       this list of conditions and the following disclaimer in the documentation
 *       and/or other materials provided with the distribution.
 *     * Neither the name of {{ project }} nor the names of its contributors
 *       may be used to endorse or promote products derived from this software
 *       without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package leshan.server.mqtt;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.File;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.*;

import com.advantech.mdm.dbmger.bean.*;

import com.advantech.mdm.dbmger.entity.*;

import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import com.advantech.mdm.dbmger.intf.IDeviceExecStatusBean;

import com.advantech.mdm.dbmger.intf.IPluginsStatusBean;
import com.advantech.mdm.dbmger.intf.ISolutionAppStatusBean;
import com.auth0.jwt.internal.org.apache.commons.lang3.StringUtils;
import leshan.server.mqtt.impl.*;
import com.advantech.mdm.dbmger.intf.*;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.core.node.LwM2mResource;
import org.eclipse.leshan.core.node.Value;
import org.eclipse.leshan.core.objectspec.Resources;
import org.eclipse.leshan.core.request.ContentFormat;
import org.eclipse.leshan.core.request.WriteRequest;
import org.eclipse.leshan.core.response.LwM2mResponse;
import org.eclipse.leshan.core.response.ExceptionConsumer;
import org.eclipse.leshan.core.response.ResponseConsumer;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.impl.ObservationRegistryImpl;
import org.eclipse.leshan.server.observation.ObservationRegistry;
import org.eclipse.leshan.core.request.DownlinkRequest;
import org.eclipse.leshan.server.security.SecurityRegistry;
import org.eclipse.leshan.standalone.heartBeat.Maintain;
import org.eclipse.leshan.standalone.servlet.*;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.servlet.constant.UserRole;
import org.eclipse.leshan.standalone.utils.*;
import org.eclipse.leshan.server.client.ClientRegistry;
import org.eclipse.leshan.server.client.ClientRegistryListener;

import com.advantech.mdm.dbmger.intf.IDeviceUpgradeStatusBean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mqttv3.binding.MQTTWrapper;
import com.ibm.mqttv3.binding.MqttV3MessageReceiver;
import net.sf.json.JSONObject;

import java.util.List;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.*;


public class LeshanServer implements LwM2mServer {


    public static final String SUBSCRIBE_TOPIC_START = "LWM/+";
    /** Default MQTT port is 1883 but I am using 1885 as 1883 has something else running*/
    public static final int PORT = 1885;

	private static final int QOS = 1;

	private static final Logger LOG = LoggerFactory.getLogger(LeshanServer.class);

    private final MQTTWrapper mqttClient;

    private final MQTTLwM2mRequestSender requestSender;

    private final ClientRegistry clientRegistry;

    private final ObservationRegistry observationRegistry;

    private final String endpointID;
    private final String applicationID;

	private MqttV3MessageReceiver callback;
	private boolean isConnected = false;


    private ArrayBlockingQueue<DeployContext> deployQueue = null;
    private ExecutorService executor = null;
    private Semaphore semaphore = null;

    private ArrayBlockingQueue<InstallApkContext> installApkQueue = null;
    private ExecutorService installExecutor = null;
    private Semaphore installSemaphore = null;



    public static ArrayBlockingQueue<List<WorkorderContext>> workorderQueue = null ;
    private ExecutorService wdExecutor = null;
    private Semaphore wdSemaphore = null;

    private ArrayBlockingQueue<ExecContext> execQueue = null;
    private static  ExecutorService execExecutor = null;
    private Semaphore execSemaphore = null;

    private ArrayBlockingQueue<DeployFileContext> deployFileQueue = null;
    private ExecutorService deployFileExecutor = null;
    private Semaphore deployFileSemaphore = null;

    private ArrayBlockingQueue<SolutionAppContext> solutionAppQueue = null;
    private ExecutorService solutionAppExecutor = null;
    private Semaphore solutionAppSemaphore = null;

    public static final String  MSGBODYITEM = "parameters";
    /**
     * Initialize a server which will bind to default UDP port for CoAP (5684).
     */

    public ArrayBlockingQueue<DeployContext> getQueue(){
        return deployQueue;
    }
    public ArrayBlockingQueue<InstallApkContext> getInstallApkQueue(){
        return installApkQueue;
    }

    public ArrayBlockingQueue<List<WorkorderContext>> getWorkorderQueue() {
        return workorderQueue;
    }
    public ArrayBlockingQueue<ExecContext> getExecQueue(){
        return execQueue;

    }
    public ArrayBlockingQueue<DeployFileContext> getDeployFileQueue(){
        return deployFileQueue;
    }

    public ArrayBlockingQueue<SolutionAppContext> getSolutionAppQueue(){
        return solutionAppQueue;
    }


    //device on begin/////////////////////////////////////
    public static ConcurrentHashMap<String, Boolean> profileMap= new ConcurrentHashMap<String, Boolean>();
    public static ConcurrentHashMap<String, Boolean> bspMap= new ConcurrentHashMap<String, Boolean>();
    private ArrayBlockingQueue<DeviceOnProfileContext> profileQueue = null;
    private ArrayBlockingQueue<DeviceOnProfileContext> batchExecQueue = null;
    private ExecutorService batchExecExecutor = null;
    private ExecutorService profileExecutor = null;
    private Semaphore profileSemaphore = null;

    public ArrayBlockingQueue<DeviceOnProfileContext> getDeviceOnProfileQueue(){
        return profileQueue;
    }

    private ExecutorService pluginsExecutor = null;
    private Semaphore pluginsSemaphore = null;

    private ArrayBlockingQueue<PluginsBatchScheduleContext>  pluginsbatchScheduleQueue =null;
    public ArrayBlockingQueue<PluginsBatchScheduleContext> getPluginsbatchScheduleQueue(){
        return pluginsbatchScheduleQueue;
    }

    //deviceon batch exec sync value
    public ArrayBlockingQueue<DeviceOnProfileContext> getDeviceOnBatchExecQueue(){
        return batchExecQueue;
    }
    protected DeviceOnProfileContext getDeviceOnBatchExecContext(){
        DeviceOnProfileContext batchExecContext;
        try {
            batchExecContext = batchExecQueue.take();
            return batchExecContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }
    // device ota|| system setting
    public void batchExec(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final DeviceOnProfileContext deviceOnProfileContext = getDeviceOnBatchExecContext();
                    while(deviceOnProfileContext != null) {
                        batchExecExecutor.execute(new Runnable() {
                            public void run() {// other threads
                            try {
                                doDeviceOnBatchExec(deviceOnProfileContext);
                            } catch (Throwable t) {
                                t.printStackTrace();
                            }
                            }
                        });
                        break;
                    }
                }
            }
        });
        t.start();
    }
    protected  void doDeviceOnBatchExec(DeviceOnProfileContext deviceOnProfileContext){
        LOG.info("doDeviceOnBatchExecContext() context="+ deviceOnProfileContext.toString());

        String deviceId = deviceOnProfileContext.getDeviceId();
        String dpName = deviceOnProfileContext.getTaskName();
        String profileVersion = deviceOnProfileContext.getProfileVersion();
        String content = deviceOnProfileContext.getContent();
        String target = deviceOnProfileContext.getTarget();
        String extraInfo = deviceOnProfileContext.getExtraInfo();
        Client client = this.getClientRegistry().get(deviceId);
        LwM2mResponse cResponse = null;
        String errorMsg = "", errorInfo="", enrollCode = "";
        if(target.equals(StatusType.START_MDNS)|| target.equals(StatusType.STOP_MDNS)){
            if(!StringUtils.isEmpty(content)){
                try{
                    JSONObject json = JSONObject.fromObject(content);
                    enrollCode = json.getString("enroll-code");
                }catch (Exception e){
                    LOG.error("parse value error: {}", e.getMessage());
                }
            }
        }
        if(client== null|| client.getIsOnline() == false){
            LOG.info("[doDeviceOnBatchExec]client is null or offline , devId="+deviceId);
            if(target.equals(StatusType.START_MDNS)|| target.equals(StatusType.STOP_MDNS)){
                sendDeviceProxyStatusMsg(deviceId,dpName,  OtaCode.PROFILE_SETTING_STATUS_FAIL, "", String.valueOf(new Date().getTime()), "Device is offline", enrollCode);
            }else{
                sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL,  OtaCode.ERROR_REQUEST_TIMEOUT ,target, "", String.valueOf(new Date().getTime()),extraInfo, "", "Device is offline");
            }
           return;
        }
        if(client != null){
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            try{
                cResponse =  this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));
            }catch (Exception e){
                LOG.error("[doDeviceOnBatchExec]send mqtt msg  error: "+ e.getMessage());
                if(target.equals(StatusType.START_MDNS)|| target.equals(StatusType.STOP_MDNS)){
                    sendDeviceProxyStatusMsg(deviceId,dpName, OtaCode.PROFILE_SETTING_STATUS_FAIL, "", String.valueOf(new Date().getTime()), "Send mqtt msg  error", enrollCode);
                }else {
                    sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, OtaCode.ERROR_REQUEST_TIMEOUT, target, "", String.valueOf(new Date().getTime()), extraInfo, "", "Send mqtt msg  error");
                }
                return;
            }

            int errorCode = OtaCode.NO_ERROR;
            if (cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED) {
                if(target.equals(StatusType.START_MDNS)|| target.equals(StatusType.STOP_MDNS)){
                    sendDeviceProxyStatusMsg(deviceId,dpName, OtaCode.PROFILE_SETTING_STATUS_SUCCESS, client.getTz(), String.valueOf(new Date().getTime()), "", enrollCode);
                }else {
                    sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_SUCCESS, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "", "");
                }

                LOG.info("[doDeviceOnBatchExec]send mqtt msg success, devId="+deviceId);
            }else{
                if (cResponse == null) {
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    LOG.error("[doDeviceOnBatchExec]error: response null , devId="+deviceId);
                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                    errorCode = OtaCode.NOT_SUPPORT;
                    LOG.error("[doDeviceOnBatchExec] error: get fail resp not support, devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                    if(cResponse.getErrmsg().equals("Request Timeout")){
                        errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                    }else{
                        errorCode =  OtaCode.ERROR_EXEC_ERROR;
                    }
                    LOG.error("[doDeviceOnBatchExec]error: get fail request timeout, devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else if(cResponse.getCode() == ResponseCode.BAD_REQUEST){
                    errorCode =  OtaCode.ERROR_EXEC_ERROR;
                    LOG.error("[doDeviceOnBatchExec]error: agent exec error, devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else{
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    // it is sure fail, so update status to fail
                    LOG.error("[doDeviceOnBatchExec] error: get fail resp , devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }
                if(target.equals(StatusType.START_MDNS)|| target.equals(StatusType.STOP_MDNS)){
                    sendDeviceProxyStatusMsg(deviceId,dpName, OtaCode.PROFILE_SETTING_STATUS_FAIL, client.getTz(), String.valueOf(new Date().getTime()), cResponse.getErrmsg(), enrollCode);
                }else {
                    sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()),extraInfo, "", cResponse.getErrmsg());
                }
                LOG.error("[doDeviceOnBatchExec]send mqtt msg error , dpName="+dpName+"**error:"+ cResponse.toString());
            }
        }else{
            LOG.error("Client null");
        }
    }

    protected DeviceOnProfileContext getDeviceOnProfileContext(){
        DeviceOnProfileContext profileContext;
        try {
            profileContext = profileQueue.take();
            return profileContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }
// device ota|| system setting
    public void scheduleProfile(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final DeviceOnProfileContext deviceOnProfileContext = getDeviceOnProfileContext();
                    while(deviceOnProfileContext != null) {
                        boolean canWork = false;
                        int permits = profileSemaphore.availablePermits();
                        LOG.info("profileSemaphore(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            profileExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doDeviceOnProfile(deviceOnProfileContext);
                                    } catch (Throwable t) {
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("scheduleProfile(), deploy threads are all busy, sleep 5 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }
    protected  void doDeviceOnProfile(DeviceOnProfileContext deviceOnProfileContext){
        boolean isSuc = false;
        Date bdt = new Date();
        Long bTimeStamp = bdt.getTime();
        LOG.info("deviceOnProfileContext() context="+ deviceOnProfileContext.toString());

        String deviceId = deviceOnProfileContext.getDeviceId();
        String dpName = deviceOnProfileContext.getTaskName();
        String profileVersion = deviceOnProfileContext.getProfileVersion();
        String content = deviceOnProfileContext.getContent();
        String target = deviceOnProfileContext.getTarget();
        String extraInfo = deviceOnProfileContext.getExtraInfo();
        Client client = this.getClientRegistry().get(deviceId);
        LwM2mResponse cResponse = null;
        String errorMsg = "", errorInfo="";
        if(client== null|| client.getIsOnline() == false){
            LOG.info("Ota profile() client is null or offline , devId="+deviceId);
            if(target.equals(StatusType.DEVICEON_SYSTEMSETTING)|| target.equals(StatusType.CANCEL_DEVICEON_SYSTEMSETTING)){
                sendProfileSettingStatusMsg(deviceId, OtaCode.PROFILE_SETTING_STATUS_FAIL, "", String.valueOf(new Date().getTime()), deviceOnProfileContext.getProfileVersion(), 4,  OtaCode.ERROR_REQUEST_TIMEOUT, errorInfo, errorMsg);
            }else{
                sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL,  OtaCode.ERROR_REQUEST_TIMEOUT ,target, "", String.valueOf(new Date().getTime()),extraInfo, "2", "");
            }
            return;
        }
        try{
            profileSemaphore.acquire();
        } catch (InterruptedException e) {
            LOG.error("profileSemaphore acquire error:"+ e.getMessage());
            if(target.equals(StatusType.DEVICEON_SYSTEMSETTING)|| target.equals(StatusType.CANCEL_DEVICEON_SYSTEMSETTING)){
                sendProfileSettingStatusMsg(deviceId, OtaCode.PROFILE_SETTING_STATUS_FAIL, "", String.valueOf(new Date().getTime()), deviceOnProfileContext.getProfileVersion(), 4,  OtaCode.ERROR_REQUEST_TIMEOUT, errorInfo, errorMsg);
            }else{
                sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL,  OtaCode.ERROR_REQUEST_TIMEOUT ,target, "", String.valueOf(new Date().getTime()),extraInfo, "2", "");
            }
            return;
        }
        if(client != null){
            JSONObject jsonObj = new JSONObject();
            jsonObj.put("dpname", dpName);
            jsonObj.put("target", deviceOnProfileContext.getTarget());
            jsonObj.put("profileVersion", profileVersion);
            jsonObj.put("content", content);
            jsonObj.put("extraInfo", extraInfo);
            //blob
            jsonObj.put(MSGBODYITEM, getBlobInfo());
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            try{
                cResponse =  this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(jsonObj.toString())), ContentFormat.TEXT, true));
            }catch (Exception e){
                LOG.error("[doDeviceOnProfile]send mqtt msg  error: "+ e.getMessage());
                if(target.equals(StatusType.DEVICEON_SYSTEMSETTING)|| target.equals(StatusType.CANCEL_DEVICEON_SYSTEMSETTING)){
                    sendProfileSettingStatusMsg(deviceId, OtaCode.PROFILE_SETTING_STATUS_FAIL, "", String.valueOf(new Date().getTime()), deviceOnProfileContext.getProfileVersion(), 4,  OtaCode.ERROR_REQUEST_TIMEOUT, errorInfo, errorMsg);
                }else{
                    sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL,  OtaCode.ERROR_REQUEST_TIMEOUT ,target, "", String.valueOf(new Date().getTime()),extraInfo, "2", "");
                }
                profileSemaphore.release();
                return;
            }

            int errorCode = OtaCode.NO_ERROR;
            if (cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED) {
                //set all tsBegin
                if(target.equals(StatusType.DEVICEON_SYSTEMSETTING)|| target.equals(StatusType.CANCEL_DEVICEON_SYSTEMSETTING)){
                    sendProfileSettingStatusMsg(deviceId, OtaCode.PROFILE_SETTING_STATUS_SUCCESS, client.getTz(), String.valueOf(new Date().getTime()), deviceOnProfileContext.getProfileVersion(), 4, errorCode, "", "");
                }else{
                    isSuc = true;
                }

                LOG.info("Ota profile() is running , devId="+deviceId);

            }else{
                if (cResponse == null) {
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    LOG.error("Deploy DeviceOnProfile() error: response null , devId="+deviceId);
                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                    errorCode = OtaCode.NOT_SUPPORT;
                    LOG.error("Deploy DeviceOnProfile()  error: get fail resp not support, devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                    if(cResponse.getErrmsg().equals("Request Timeout")){
                        errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                    }else{
                        errorCode =  OtaCode.ERROR_EXEC_ERROR;
                    }
                    LOG.error("Deploy DeviceOnProfile()  error: get fail request timeout, devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else if(cResponse.getCode() == ResponseCode.BAD_REQUEST){
                    errorCode =  OtaCode.ERROR_EXEC_ERROR;
                    LOG.error("Deploy DeviceOnProfile()  error: agent exec error, devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else{
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    // it is sure fail, so update status to fail
                    LOG.error("Deploy DeviceOnProfile()  error: get fail resp , devId="+deviceId+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }
//                LOG.info("errorMsg:"+cResponse.getErrmsg());
                if(target.equals(StatusType.DEVICEON_SYSTEMSETTING)|| target.equals(StatusType.CANCEL_DEVICEON_SYSTEMSETTING)){
                    if(cResponse!= null&& !StringUtils.isEmpty(cResponse.getErrmsg())){
                        String payload = cResponse.getErrmsg();
                        try{
                            JSONObject errorJson = JSONObject.fromObject(payload);
                            if( errorJson.containsKey("errinfo")&& errorJson.getString("errinfo") != null){
                                errorInfo = errorJson.getString("errinfo");
                            }
                            if( errorJson.containsKey("errcode")){
                                errorCode = Integer.valueOf(errorJson.getString("errcode"));
                            }
                            if( errorJson.containsKey("data")&& errorJson.getString("data") != null){
                                errorMsg = errorJson.getString("data");
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
//                    LOG.info("errorInfo:"+errorInfo+"##cResponce: "+cResponse);
                    sendProfileSettingStatusMsg(deviceId, OtaCode.PROFILE_SETTING_STATUS_FAIL, client.getTz(), String.valueOf(new Date().getTime()), deviceOnProfileContext.getProfileVersion(), 4, errorCode, errorInfo, errorMsg);
                }else{
                    sendEmqpCallBackStatusMsg(deviceId, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()),extraInfo, "2", "");
                    LOG.error("Ota profile is running , dpName="+dpName+"**error:"+ cResponse.toString());
                }
            }
        }else{
            LOG.error("Client null");
        }

        if(isSuc){
            while(true) {
                String mapKey = String.format("%s%s",deviceId, dpName);
                if(profileMap.containsKey(mapKey)&& profileMap.get(mapKey)){
                    LOG.info("profile deploying key:"+ mapKey);
                    Date fdt = new Date();
                    Long fTimeStamp = fdt.getTime();
                    if(fTimeStamp - bTimeStamp > AppStatusServlet.INSTALL_TIMEOUT){
                        profileMap.remove(mapKey);
                        break;
                    }
                    try {
                        Thread.sleep(5000);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    continue;
                }else{
                    // deploy is finish, can return now
                    break;
                }
            }
        }
        profileSemaphore.release();
    }
// ota bsp
    protected DeployContext getDpContext(){
        DeployContext dpContext;
        try {
            dpContext = deployQueue.take();
            return dpContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }
    // a simple bsp deploy scheduler, imps
    public void scheduleDeployBsp(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final DeployContext dpContext = getDpContext();
                    while(dpContext != null) {
                        boolean canWork = false;
                        int permits = semaphore.availablePermits();
                        LOG.info("scheduleDeployBsp(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            executor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doDeploy(dpContext);
                                    } catch (Throwable t) {
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("scheduleDeployBsp(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(10000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }
    // deviceon bsp ota
    protected void doDeploy(DeployContext dpContext){
        Boolean isSuc = false;
        Date bdt = new Date();
        Long bTimeStamp = bdt.getTime();
        //TODO
        LOG.info("doDeploy() context="+dpContext.toString());
        String clientEndpoint = dpContext.getEndpoint();
        String dpname = dpContext.getName();
        String comment = dpContext.getComment();
        String version = dpContext.getVersion();
        String bspUrl = dpContext.getBspUrl();
        String target = dpContext.getTarget();
        String boardname = dpContext.getBoardname();
        String type = dpContext.getType();
        String extraInfo = dpContext.getExtraInfo();

        Client client = this.getClientRegistry().get(clientEndpoint);
        LwM2mResponse cResponse = null;
        String errorMsg = "";
        if(client== null|| client.getIsOnline() == false){
            sendEmqpCallBackStatusMsg(clientEndpoint, dpname, OtaCode.OTA_UPDATE_STATUS_FAIL, OtaCode.ERROR_REQUEST_TIMEOUT ,target, client.getTz(), String.valueOf(new Date().getTime()),extraInfo, "2", "");
            return;
        }
        try{
            semaphore.acquire();
        } catch (InterruptedException e) {
            LOG.error("semaphore acquire error:"+ e.getMessage());
            sendEmqpCallBackStatusMsg(clientEndpoint, dpname, OtaCode.OTA_UPDATE_STATUS_FAIL, OtaCode.ERROR_REQUEST_TIMEOUT ,target, client.getTz(), String.valueOf(new Date().getTime()),extraInfo, "2", "");
            return;
        }
        if(client != null){
            JSONObject jsonObj = new JSONObject();
            jsonObj.put("dpname", dpname);
            jsonObj.put("dpcomment", comment);
            jsonObj.put("version", version);
            jsonObj.put("target", target);
            jsonObj.put("bspimageurl", bspUrl);
            jsonObj.put("boardname", boardname);
            jsonObj.put("extraInfo", extraInfo);
            //blob
            if(bspUrl != null&&bspUrl.startsWith("s3")){
                jsonObj.put(MSGBODYITEM, getBlobInfo());
            }
            String content = jsonObj.toString();
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            try{
                cResponse =  this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));
            }catch (Exception e){
                LOG.error("[doDeploy]send mqtt msg  error: "+ e.getMessage());
                sendEmqpCallBackStatusMsg(clientEndpoint, dpname, OtaCode.OTA_UPDATE_STATUS_FAIL, OtaCode.ERROR_REQUEST_TIMEOUT ,target, client.getTz(), String.valueOf(new Date().getTime()),extraInfo, "2", "");
                semaphore.release();
                return;
            }
            int errorCode = OtaCode.NO_ERROR;
            if (cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED) {
                isSuc = true;
            } else {
                if (cResponse.getCode() == ResponseCode.CHANGED) {
                    isSuc = true;
                    LOG.info("Ota bsp() is running , devId="+clientEndpoint);
                }else{
                    if (cResponse == null) {
                        errorCode = OtaCode.ERROR_EXEC_ERROR;
                        LOG.error("Deploy DeviceOnProfile() error: response null , devId="+clientEndpoint);
                    }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                        errorCode = OtaCode.NOT_SUPPORT;
                        LOG.error("Deploy DeviceOnProfile()  error: get fail resp not support, devId="+clientEndpoint);
                    }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                        if(cResponse.getErrmsg().equals("Request Timeout")){
                            errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                        }else{
                            errorCode =  OtaCode.ERROR_EXEC_ERROR;
                        }
                        LOG.error("Deploy DeviceOnProfile()  error: agent exec error, devId="+clientEndpoint+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                    }else if(cResponse.getCode() == ResponseCode.BAD_REQUEST){
                        errorCode =  OtaCode.ERROR_EXEC_ERROR;
                        LOG.error("Deploy DeviceOnProfile()  error:  agent exec error,, devId="+clientEndpoint+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                    }else{
                        errorCode = OtaCode.ERROR_EXEC_ERROR;
                        // it is sure fail, so update status to fail
                        LOG.error("Deploy DeviceOnProfile()  error: get fail resp , devId="+clientEndpoint+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                    }
                    sendEmqpCallBackStatusMsg(clientEndpoint, dpname, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()),extraInfo, "2", "");
                }
            }

            //now, wait deploy to finish if responce is success
            if(isSuc){
                while(true) {
                    String mapKey = String.format("%s%s",clientEndpoint, dpname);
                    if(bspMap.containsKey(mapKey)&& bspMap.get(mapKey)){
                        LOG.info("profile deploying key:"+ mapKey);
                        Date fdt = new Date();
                        Long fTimeStamp = fdt.getTime();
                        if(fTimeStamp - bTimeStamp > AppStatusServlet.INSTALL_TIMEOUT){
                            bspMap.remove(mapKey);
                            break;
                        }
                        try {
                            Thread.sleep(5000);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        continue;
                    }else{
                        // deploy is finish, can return now
                        break;
                    }
                }
            }
        }
        semaphore.release();
    }
    //plugin device on
    protected PluginsBatchScheduleContext getPluginsBatchScheduleContext(){
        PluginsBatchScheduleContext pluginsBatchScheduleContext;
        try {
            pluginsBatchScheduleContext = pluginsbatchScheduleQueue.take();
            return pluginsBatchScheduleContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    //batch setup
    public void schedulePluginsSetup(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final PluginsBatchScheduleContext pluginsBatchScheduleContext = getPluginsBatchScheduleContext();
                    while(pluginsBatchScheduleContext != null) {
                        boolean canWork = false;
                        int permits = pluginsSemaphore.availablePermits();
                        LOG.info("schedulePluginsSetup(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            pluginsExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doPluginsScheduleSetup(pluginsBatchScheduleContext);
                                    } catch (Throwable t) {
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("schedulePluginsSetup(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }

    //deviceOn plugin
    protected  void doPluginsScheduleSetup(PluginsBatchScheduleContext pluginsBatchScheduleContext){
        LOG.info("plugins() context="+ pluginsBatchScheduleContext.toString());
        String target = pluginsBatchScheduleContext.getTarget();
        String clientEndpoint = pluginsBatchScheduleContext.getEndpoint();
        String parseRequestBody = pluginsBatchScheduleContext.getParseRequestBody();
        String taskname = pluginsBatchScheduleContext.getTaskname();
        Client client = this.getClientRegistry().get(clientEndpoint);
        LwM2mResponse cResponse = null;
        String errorMsg = "", errorInfo="";
        if(client== null|| client.getIsOnline() == false){
            if(StringUtils.isEmpty(pluginsBatchScheduleContext.getVersion())){
                sendEmqpCallBackStatusMsg(clientEndpoint, taskname, OtaCode.OTA_UPDATE_STATUS_FAIL, OtaCode.ERROR_REQUEST_TIMEOUT ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
            }else{
                sendProfileSettingStatusMsg(clientEndpoint, OtaCode.PROFILE_SETTING_STATUS_FAIL , client.getTz(), String.valueOf(new Date().getTime()), pluginsBatchScheduleContext.getVersion(), pluginsBatchScheduleContext.getType(), OtaCode.ERROR_REQUEST_TIMEOUT, errorInfo, errorMsg);
            }
            return;
        }
        if(client != null){
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            try{
                cResponse =  this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(parseRequestBody)), ContentFormat.TEXT, true));
            }catch (Exception e){
                LOG.error("[doPluginsScheduleSetup]send mqtt msg  error: "+ e.getMessage());
                if(StringUtils.isEmpty(pluginsBatchScheduleContext.getVersion())){
                    sendEmqpCallBackStatusMsg(clientEndpoint, taskname, OtaCode.OTA_UPDATE_STATUS_FAIL, OtaCode.ERROR_REQUEST_TIMEOUT ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                }else{
                    sendProfileSettingStatusMsg(clientEndpoint, OtaCode.PROFILE_SETTING_STATUS_FAIL , client.getTz(), String.valueOf(new Date().getTime()), pluginsBatchScheduleContext.getVersion(), pluginsBatchScheduleContext.getType(), OtaCode.ERROR_REQUEST_TIMEOUT, errorInfo, errorMsg);
                }
                return;
            }
            //not send amqp msg when action contains set_device_lock or set_device_unlock
            if(pluginsBatchScheduleContext.getParseRequestBody().contains("set_device_lock")||
                    pluginsBatchScheduleContext.getParseRequestBody().contains("set_device_unlock")){
                LOG.info("action contains set_device_lock or set_device_unlock  return");
                return;
            }
            int errorCode = OtaCode.NO_ERROR;
            if (cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED) {
                if(StringUtils.isEmpty(pluginsBatchScheduleContext.getVersion())){
                    sendEmqpCallBackStatusMsg(clientEndpoint, taskname, OtaCode.OTA_UPDATE_STATUS_SUCCESS, OtaCode.NO_ERROR ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                }else{
                    sendProfileSettingStatusMsg(clientEndpoint, OtaCode.PROFILE_SETTING_STATUS_SUCCESS,  client.getTz(), String.valueOf(new Date().getTime()), pluginsBatchScheduleContext.getVersion(), pluginsBatchScheduleContext.getType(), errorCode, "", "");
                }

                LOG.info("[doPluginsScheduleSetup] is success , devId="+clientEndpoint+","+"taskname="+taskname);

            }else{

                if (cResponse == null) {
                    // may success, so I can't update to fail now
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    LOG.error("[doPluginsScheduleSetup] error: response null , devId="+clientEndpoint);
                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                    errorCode = OtaCode.NOT_SUPPORT;
                    errorMsg = cResponse.getErrmsg();
                    LOG.error("[doPluginsScheduleSetup] error: get fail resp not support, devId="+clientEndpoint+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());

                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                    if(cResponse.getErrmsg().equals("Request Timeout")){
                        errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                    }else{
                        errorCode =  OtaCode.ERROR_EXEC_ERROR;
                    }
                    errorMsg = cResponse.getErrmsg();
                    LOG.error("doPluginsScheduleSetup] error: get fail request timeout, devId="+clientEndpoint+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }else if(cResponse.getCode() == ResponseCode.BAD_REQUEST){
                    errorCode =  OtaCode.ERROR_EXEC_ERROR;
                    errorMsg = cResponse.getErrmsg();
                    LOG.error("doPluginsScheduleSetup()  error: get fail request timeout, devId="+clientEndpoint);
                }else{
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    errorMsg = cResponse.getErrmsg();
                    // it is sure fail, so update status to fail
                    LOG.error("[doPluginsScheduleSetup] error: get fail resp , devId="+clientEndpoint+"##errorCode:"+errorCode+"##errorMsg:"+cResponse.getErrmsg());
                }
                if(StringUtils.isEmpty(pluginsBatchScheduleContext.getVersion())){
                    sendEmqpCallBackStatusMsg(clientEndpoint, taskname, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                }else{
                    sendProfileSettingStatusMsg(clientEndpoint, OtaCode.PROFILE_SETTING_STATUS_FAIL , client.getTz(), String.valueOf(new Date().getTime()), pluginsBatchScheduleContext.getVersion(), pluginsBatchScheduleContext.getType(), errorCode, errorInfo, errorMsg);
                }
            }
        }
    }
//device on end//////////////////////////////////////


    protected SolutionAppContext getSolutionAppContext(){
        SolutionAppContext solutionAppContext;
        try {
            solutionAppContext = solutionAppQueue.take();
            return solutionAppContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    protected DeployFileContext getDeployFileContext(){
        DeployFileContext deployFileContext;
        try {
            deployFileContext = deployFileQueue.take();
            return deployFileContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }
    protected InstallApkContext getInstallApkContext(){
        InstallApkContext installApkContext;
        try {
            installApkContext = installApkQueue.take();
            return installApkContext;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    protected List<WorkorderContext> getWorkorderContextList(){
        List<WorkorderContext> workorderContextList;
        try {
            workorderContextList = workorderQueue.take();
            return workorderContextList;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    protected ExecContext getExecContext(){
        ExecContext execContext;
        try {
            execContext = execQueue.take();
            return execContext;

        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }
    //solutionapp
    //deploy file
    public void scheduleSolutionApp(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final SolutionAppContext solutionAppContext = getSolutionAppContext();
                    while(solutionAppContext != null) {
                        boolean canWork = false;
                        int permits = solutionAppSemaphore.availablePermits();
                        LOG.info("scheduleSolutionApp(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            solutionAppExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doSolutionApp(solutionAppContext);
                                    } catch (Throwable t) {
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("scheduleSolutionApp(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }

    //deploy file
    public void scheduleDeployFile(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final DeployFileContext deployFileContext = getDeployFileContext();
                    while(deployFileContext != null) {
                        boolean canWork = false;
                        int permits = deployFileSemaphore.availablePermits();
                        LOG.info("scheduleDeployFile(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            deployFileExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doDeployFile(deployFileContext);
                                    } catch (Throwable t) {
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("scheduleInstallApk(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }

    //install apk
    public void scheduleInstallApk(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final InstallApkContext installApkContext = getInstallApkContext();
                    while(installApkContext != null) {
                        boolean canWork = false;
                        int permits = installSemaphore.availablePermits();
                        LOG.info("scheduleInstallApk(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            installExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                try {
                                    doInstallApk(installApkContext);
                                } catch (Throwable t) {
                                    t.printStackTrace();
                                }
                                }
                            });
                            break;
                        } else {
//                            LOG.info("scheduleInstallApk(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }
    public void scheduleWorkorder(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final List<WorkorderContext> workorderContextList = getWorkorderContextList();
                    while(workorderContextList != null) {
                        boolean canWork = false;
                        int permits = wdSemaphore.availablePermits();
                        LOG.info("scheduleWorkorder(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            wdExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doWorkorder(workorderContextList);
                                    }catch (Throwable t){
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("scheduleWorkorder(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                    }
                }
            }
        });
        t.start();
    }

    //exec
    public void scheduleExec(){
        Thread t = new Thread(new Runnable() {
            public void run() {
                while (true) {
                    final ExecContext execContext = getExecContext();
                    while(execContext != null) {
                        boolean canWork = false;
                        int permits = execSemaphore.availablePermits();
                        LOG.info("scheduleExec(), permits="+permits);
                        if(permits > 0)
                            canWork = true;
                        if (canWork) {
                            execExecutor.execute(new Runnable() {
                                public void run() {// other threads
                                    try {
                                        doExec(execContext);
                                    } catch (Throwable t) {
                                        t.printStackTrace();
                                    }
                                }
                            });
                            break;
                        } else {
                            LOG.info("scheduleDeploy(), deploy threads are all busy, sleep 2 seconds");
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;

                        }
                    }
                }
            }
        });
        t.start();
    }
    public static  String getBlobInfo(){
        int tryCount = 3;
        String blobInfo = "";
        for (int i = 0; i < tryCount; i++) {
            blobInfo = runBlobInfoApi();
            if (!StringUtils.isEmpty(blobInfo)) {
                return blobInfo;
            }else{
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        return blobInfo;
    }

    private static String runBlobInfoApi(){
        RepoRestfulManager repoRestfulManager = new RepoRestfulManager();
        String resp = repoRestfulManager.doGet("/configMap");
        if(resp == null){
            LOG.error("Get Blob info null from repo");
            return null;
        }
        JSONObject responce = JSONObject.fromObject(resp);
        JSONObject blobData = new JSONObject();
        LOG.info("responce:"+responce);
        if(responce.getString("status").equals("success")){
            String blobInfo = responce.getString("data");
            JSONObject blobJson = JSONObject.fromObject(blobInfo);
            blobData.put("endpoint", blobJson.getString("endpoint"));
            blobData.put("bucket", blobJson.getString("bucket"));
            blobData.put("accesskey", blobJson.getString("accesskey"));
            blobData.put("secretkey", blobJson.getString("secretkey"));
            blobData.put("type", blobJson.getString("type"));
            return blobData.toString();
        }
        return null;
    }

    protected  void doWorkorder(List<WorkorderContext> workorderContextList) {
        Date bdt = new Date();
        Long bTimeStamp = bdt.getTime();
        Boolean isSuc = false;
        try {
            wdSemaphore.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
            return;
        }
//        LOG.info("wdcontextListLength:" + workorderContextList.size());
        for (WorkorderContext workorderContext : workorderContextList) {
            LOG.info("workorder context=" + workorderContext.toString());
            String target = workorderContext.getTarget();
            String downloadUrl = workorderContext.getDownloadUrl();
//            if(downloadUrl != null){
//                downloadUrl = downloadUrl.replaceAll(" ","%20");
//            }
            String clientEndpoint = workorderContext.getEndpoint();
            String dpName = workorderContext.getTaskName();
            String version = workorderContext.getVersionName();
            String pkgName = workorderContext.getPkgName();
            String versioncode = workorderContext.getVersionCode();
            Client client = this.getClientRegistry().get(clientEndpoint);
            String stime = workorderContext.getScheduleTime();
            LwM2mResponse cResponse = null;
            if (client != null) {
                //send msg content
                String content = "";
                if(target.equals(StatusType.EXTEND_PUT_TARGET)){
                    content  = pkgName;
                }else{
                    JSONObject jsonObj = new JSONObject();
                    jsonObj.put("dpname", dpName);
                    jsonObj.put("pkgname", pkgName);
                    jsonObj.put("version", version);
                    jsonObj.put("versioncode",versioncode);
                    jsonObj.put("downloadurl", downloadUrl);
                    jsonObj.put("target", target);
                    jsonObj.put("stime", stime);
                    //blob
                    if(downloadUrl != null&& downloadUrl.startsWith("s3")){
                        jsonObj.put(MSGBODYITEM, getBlobInfo());
                    }

                    if(target.equals(StatusType.WEXE_WD_TARGET)){
                        jsonObj.put("tool", versioncode);
                    }

                    content = jsonObj.toString();
                }

                int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
                cResponse = this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));

                WorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
                WorkorderStatus workorderStatus = workorderStatusBean.getStatus(clientEndpoint, dpName, pkgName, version, target);

                if(workorderStatus == null){
                    LOG.error("workorderStatus is null endpoint="+clientEndpoint);
                    continue;
                }
                if (cResponse != null && cResponse.getCode() == ResponseCode.CHANGED) {
                    isSuc = true;
                    if(target.equals(StatusType.BOOTANIMATION_WD_TARGET)){
                        workorderStatusBean.updateBeginTs(clientEndpoint, dpName, target);
                    }else if(target.equals(StatusType.EXTEND_PUT_TARGET)){
                        workorderStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_SUCCESS);
                        workorderStatus.setErrorCode(OtaCode.NO_ERROR);
                        Date dt = new Date();
                        workorderStatus.setTsEnd(dt.getTime());
                        workorderStatusBean.updateStatus(workorderStatus);
                        sendEmqpCallBackStatusMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_SUCCESS,OtaCode.NO_ERROR ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                    }else{
                        workorderStatusBean.updateBeginTs(clientEndpoint, dpName, pkgName,version, target);
                    }

                    // send success, wait ota-state-report
                    LOG.info("workorder() is running , devId=" + clientEndpoint + ", target="+ target);
                }else{
                    int dpCount = workorderStatus.getDpCount();
                    int errorCode = OtaCode.NO_ERROR;
                    //deploy workorder failed count
                    if(dpCount <2){
                        try {
                            Thread.sleep(15000);
                        }catch (Exception e){
                            e.printStackTrace();
                        }

                        WorkorderContext workorderContext1 = new WorkorderContext(downloadUrl);
                        workorderContext1.setEndpoint(clientEndpoint);
                        workorderContext1.setVersionCode(versioncode);
                        workorderContext1.setTaskName(dpName);
                        workorderContext1.setScheduleTime(stime);
                        workorderContext1.setTarget(target);
                        workorderContext1.setPkgName(pkgName);
                        workorderContext1.setVersionName(version);
                        List<WorkorderContext> wdInstallContextList = new CopyOnWriteArrayList<>();
                        wdInstallContextList.add(workorderContext);

                        boolean installRet = workorderQueue.offer(wdInstallContextList);
                        dpCount++;
                        workorderStatus.setDpCount(dpCount);
                        workorderStatusBean.updateStatus(workorderStatus);
                        if (installRet == false ) {
                            LOG.error("wd batch deploy error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                        continue;
                    }
                    if (cResponse == null) {
                        errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                        LOG.error("workorder() error: response null , devId=" + clientEndpoint);
                    } else {
                         if(cResponse.getCode() == (ResponseCode.NOT_FOUND)){
                             errorCode = OtaCode.NOT_SUPPORT;
                            LOG.error("workorder() error: get fail resp not support, devId=" + clientEndpoint);
                         } else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                             errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                             LOG.error("workorder() error: get fail request timeout, devId=" + clientEndpoint);
                         }else if(cResponse.getCode() == ResponseCode.BAD_REQUEST){
                             errorCode = OtaCode.ERROR_EXEC_ERROR;
                             LOG.error("workorder() error: get fail resp, exec error , devId=" + clientEndpoint);
                         }else {
                             errorCode = OtaCode.ERROR_EXEC_ERROR;

                            // it is sure fail, so update status to fail
                            LOG.error("workorder() error: get fail resp , devId=" + clientEndpoint);
                        }
                    }
                    sendEmqpCallBackStatusMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                    workorderStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                    workorderStatus.setErrorCode(errorCode);
                    Date dt = new Date();
                    workorderStatus.setTsEnd(dt.getTime());
                    workorderStatusBean.updateStatus(workorderStatus);
                }

                //now, wait deploy to finish if responce is success
                if(isSuc){
                    while (true) {
                        WorkorderStatus wdStatus = null;
                        if(target.equals(StatusType.BOOTANIMATION_WD_TARGET)){
                            wdStatus = workorderStatusBean.getStatus(clientEndpoint, dpName, target);
                        }else{
                            wdStatus = workorderStatusBean.getStatus(clientEndpoint, dpName, pkgName, version, target);
                        }
                        if (wdStatus == null) {
                            LOG.error("doWorkorderDeploy() error , can't find workorder deploy on db,  devId=" + clientEndpoint);
                            break;
                        }else {
                            int updstatus = wdStatus.getStatus();
                            if (updstatus == OtaCode.OTA_UPDATE_STATUS_IS_RUNNING
                            //   support offline deploy
                            ||updstatus == OtaCode.OTA_UPDATE_STATUS_WAITING) {
                                Date fdt = new Date();
                                Long fTimeStamp = fdt.getTime();
                                boolean isTimeout = false;
                                if(wdStatus.getTarget().equals(StatusType.INSTALL_WD_TARGET) && fTimeStamp - wdStatus.getTsBegin() > WorkorderStatusServlet.WD_APP_TIMEOUT){
                                    isTimeout = true;
                                }
                                if(wdStatus.getTarget().equals(StatusType.KIOSK_WD_TARGET) && fTimeStamp - wdStatus.getTsBegin() > WorkorderStatusServlet.WD_KIOSK_TIMEOUT){
                                    isTimeout = true;
                                }
                                if(wdStatus.getTarget().equals(StatusType.BOOTANIMATION_WD_TARGET) && fTimeStamp - wdStatus.getTsBegin() > WorkorderStatusServlet.WD_FILE_TIMEOUT){
                                    isTimeout = true;
                                }
                                if((wdStatus.getTarget().equals(StatusType.DOCKERCOMPOSE_WD_TARGET)
                                        ||wdStatus.getTarget().equals(StatusType.LINUXPKG_WD_TARGET)
                                        ||wdStatus.getTarget().equals(StatusType.WEXE_WD_TARGET)
                                        ||wdStatus.getTarget().equals(StatusType.WZIP_WD_TARGET)) && fTimeStamp - wdStatus.getTsBegin() > WorkorderStatusServlet.WD_FILE_TIMEOUT){
                                    isTimeout = true;
                                }
                                if(isTimeout){
                                    workorderStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                                    workorderStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                                    Date dt = new Date();
                                    workorderStatus.setTsEnd(dt.getTime());
                                    workorderStatusBean.updateStatus(workorderStatus);
                                    break;
                                }
                                // deploy is running, waiting
                                try {
                                    Thread.sleep(5000);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                continue;
                            }else {
                                // deploy is finish, can return now
                                break;
                            }
                        }
                    }
                }

            }
        }
        wdSemaphore.release();
    }
    protected void doDeployFile(DeployFileContext deployFileContext){
        Date bdt = new Date();
        Long bTimeStamp = bdt.getTime();
        Boolean isSuc = false;
        try{
            deployFileSemaphore.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
            return;
        }
        LOG.info("doDeployFile() context="+ deployFileContext.toString());
        String target = deployFileContext.getTarget();
        String downloadUrl = deployFileContext.getDownloadurl();
//        if(downloadUrl != null){
//            downloadUrl = downloadUrl.replaceAll(" ","%20");
//        }
        String clientEndpoint = deployFileContext.getEndpoint();
        String dpName = deployFileContext.getDpname();
        String savepath = deployFileContext.getSavepath();
        String filename = deployFileContext.getFilename();

        Client client = this.getClientRegistry().get(clientEndpoint);
        LwM2mResponse cResponse = null;
        if(client != null){
            JSONObject jsonObj = new JSONObject();
            jsonObj.put("dpname", dpName);
            jsonObj.put("downloadurl", downloadUrl);
            jsonObj.put("target", target);
            jsonObj.put("filename", filename);
            jsonObj.put("savepath", savepath);
            //blob
            if(downloadUrl != null&& downloadUrl.startsWith("s3")){
                jsonObj.put(MSGBODYITEM, getBlobInfo());
            }

            String content = jsonObj.toString();
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));

            //async
            cResponse =  this.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));


            DeviceDeployFileStatusBean deviceDeployFileStatusBean = new DeviceDeployFileStatusBean();
            DeviceDeployFileStatus deviceDeployFileStatus = deviceDeployFileStatusBean.getStatus(clientEndpoint, dpName, target, filename);


            if (cResponse!= null&& cResponse.getCode() == ResponseCode.CHANGED) {
                isSuc = true;
                deviceDeployFileStatusBean.updateBeginTs(clientEndpoint, dpName, filename);
                LOG.info("doDeployFile() is running , devId="+clientEndpoint);

            }else{
                int errorCode = OtaCode.NO_ERROR;
                if (cResponse == null) {
                    errorCode=OtaCode.ERROR_REQUEST_TIMEOUT;
                    LOG.error("doDeployFile() error: response null , devId="+clientEndpoint);
                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                    errorCode=OtaCode.OTA_UPDATE_STATUS_FAIL;
                    LOG.error("doDeployFile() error: get fail resp not support, devId="+clientEndpoint);
                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                    errorCode=OtaCode.ERROR_REQUEST_TIMEOUT;
                    LOG.error("doDeployFile() error: get fail request timeout, devId="+clientEndpoint);
                }else {
                    errorCode=OtaCode.ERROR_EXEC_ERROR;
                    // it is sure fail, so update status to fail
                    LOG.error("doDeployFile() error: get fail resp , devId="+clientEndpoint);
                }
                sendEmqpCallBackStatusMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                deviceDeployFileStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                deviceDeployFileStatus.setErrorCode(errorCode);
                Date dt = new Date();
                deviceDeployFileStatus.setTsEnd(dt.getTime());
                deviceDeployFileStatusBean.updateStatus(deviceDeployFileStatus);
            }


            //now, wait deploy to finish if responce is success
            if(isSuc){
                while(true) {
                    DeviceDeployFileStatus deviceStatus = deviceDeployFileStatusBean.getStatus(clientEndpoint, dpName, target, filename);
                    if (deviceStatus == null) {
                        LOG.error("doDeployFile() error , can't find deploy on db,  devId="+clientEndpoint);
                        break;
                    }else {
                        int updstatus = deviceStatus.getStatus();
                        if(updstatus == 0){
                            Date fdt = new Date();
                            Long fTimeStamp = fdt.getTime();
                            if(fTimeStamp - bTimeStamp > FileStatusServlet.INSTALL_TIMEOUT){
                                deviceDeployFileStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                                deviceDeployFileStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                                Date dt = new Date();
                                deviceDeployFileStatus.setTsEnd(dt.getTime());
                                deviceDeployFileStatusBean.updateStatus(deviceDeployFileStatus);
                                break;
                            }
                            // deploy is running, waiting
                            try {
                                Thread.sleep(5000);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            continue;
                        }
                        else{
                            // deploy is finish, can return now
                            break;
                        }
                    }
                }
            }
        }
        deployFileSemaphore.release();
    }
//contain operation app and add or remove whitelist(async)
    protected  void doInstallApk(InstallApkContext installApkContext){
        Boolean isSuc = false;
        Date bdt = new Date();
        Long bTimeStamp = bdt.getTime();
        try{
            installSemaphore.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
            return;
        }
        LOG.info("installApk() context="+ installApkContext.toString());
        String target = installApkContext.getTarget();
        String downloadUrl = installApkContext.getDownloadUrl();
//        if(downloadUrl != null){
//            downloadUrl = downloadUrl.replaceAll(" ","%20");
//        }
        String clientEndpoint = installApkContext.getEndpoint();
        String dpName = installApkContext.getTaskName();
        String version = installApkContext.getVersionName();
        String pkgName = installApkContext.getPkgName();
        String versioncode = installApkContext.getVersionCode();
        Client client = this.getClientRegistry().get(clientEndpoint);
        LwM2mResponse cResponse = null;
        if(client != null){
            JSONObject jsonObj = new JSONObject();
            jsonObj.put("dpname", dpName);
            jsonObj.put("pkgname", pkgName);
            jsonObj.put("version", version);

            if(target.equals(StatusType.WIN_UNINSTALL_TARGET)
            ||target.equals(StatusType.WIN_UPGRADE_TARGET)
            ||target.equals(StatusType.WIN_INSTALL_TARGET)){
                jsonObj.put("tool", versioncode);
            }else{
                jsonObj.put("versioncode", versioncode);
            }

            jsonObj.put("downloadurl", downloadUrl);
            jsonObj.put("target", target);
            jsonObj.put("filename", installApkContext.getFileName());
            jsonObj.put("profileVersion", installApkContext.getProfileVersion());

            //blob
            if(downloadUrl != null&& downloadUrl.startsWith("s3")){
                jsonObj.put(MSGBODYITEM, getBlobInfo());
            }

            String content = jsonObj.toString();
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));


            DeviceInstallAppStatusBean deviceInstallApkStatusBean = new DeviceInstallAppStatusBean();
            DeviceInstallAppStatus deviceInstallAppStatus = deviceInstallApkStatusBean.getStatus(clientEndpoint, dpName, pkgName, version, target);
            Date bt = new Date();
            if(deviceInstallAppStatus != null){
                deviceInstallAppStatus.setTsBegin(bt.getTime());
                deviceInstallApkStatusBean.updateStatus(deviceInstallAppStatus);
            }

            //sync
            if(target.equals(StatusType.APP_UNINSTALL_TARGET)||
                    target.equals(StatusType.APP_START_TARGET)||
                    target.equals(StatusType.APP_STOP_TARGET)||
                    target.equals(StatusType.APP_ENABLE_TARGET)||
                    target.equals(StatusType.APP_DISABLE_TARGET)){
                cResponse =  this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(pkgName)), ContentFormat.TEXT, true));
            }else{
                //async
                cResponse =  this.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));
            }
            if (cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED) {
                //set all tsBegin
                deviceInstallApkStatusBean.updateBeginTs(clientEndpoint, dpName);

                //set uninstall app,stop app, enable app, disable app, start app
                if(target.equals(StatusType.APP_UNINSTALL_TARGET)||
                        target.equals(StatusType.APP_START_TARGET)||
                        target.equals(StatusType.APP_STOP_TARGET)||
                        target.equals(StatusType.APP_ENABLE_TARGET)||
                        target.equals(StatusType.APP_DISABLE_TARGET)){
                    if(deviceInstallAppStatus != null){
                        deviceInstallAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_SUCCESS);
                        deviceInstallAppStatus.setErrorCode(OtaCode.NO_ERROR);
                        Date dt = new Date();
                        deviceInstallAppStatus.setTsEnd(dt.getTime());
                        deviceInstallAppStatus.setTsBegin(dt.getTime());
                        deviceInstallApkStatusBean.updateStatus(deviceInstallAppStatus);
                    }

                    if(StringUtils.isEmpty(installApkContext.getProfileVersion())){
                        sendEmqpCallBackStatusMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_SUCCESS, OtaCode.NO_ERROR ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                    }else{
                        sendProfileSettingDeployMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_SUCCESS, OtaCode.NO_ERROR ,target, client.getTz(), String.valueOf(new Date().getTime()), installApkContext.getFileName(),installApkContext.getPkgName(), installApkContext.getVersionName(), installApkContext.getProfileVersion(), "", "2");
                    }

                }else{
                    isSuc = true;
                }
                LOG.info("installApk() is running , devId="+clientEndpoint);

            }else{
                int errorCode = OtaCode.NO_ERROR;
                if (cResponse == null) {
                    errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                    LOG.error("installApk() error: response null , devId="+clientEndpoint);
                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                    errorCode = OtaCode.NOT_SUPPORT;
                    LOG.error("installApk() error: get fail resp not support, devId="+clientEndpoint);
                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                    errorCode =  OtaCode.ERROR_REQUEST_TIMEOUT;
                    LOG.error("installApk() error: get fail request timeout, devId="+clientEndpoint);
                }else{
                   errorCode = OtaCode.ERROR_EXEC_ERROR;
                    // it is sure fail, so update status to fail
                    LOG.error("installApk() error: get fail resp , devId="+clientEndpoint);
                }
                if(StringUtils.isEmpty(installApkContext.getProfileVersion())){
                    sendEmqpCallBackStatusMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()), "", "2", "");
                }else{
                    sendProfileSettingDeployMsg(clientEndpoint, dpName, OtaCode.OTA_UPDATE_STATUS_FAIL, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()), installApkContext.getFileName(),installApkContext.getPkgName(), installApkContext.getVersionName(), installApkContext.getProfileVersion(), "", "2");
                }

                if(deviceInstallAppStatus != null){
                    deviceInstallAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                    deviceInstallAppStatus.setErrorCode(errorCode);
                    Date dt = new Date();
                    deviceInstallAppStatus.setTsEnd(dt.getTime());
                    deviceInstallApkStatusBean.updateStatus(deviceInstallAppStatus);
                }

            }


            //now, wait deploy to finish if responce is success
            if(deviceInstallAppStatus != null){
                if(isSuc){
                    while(true) {
                        DeviceInstallAppStatus deviceStatus = deviceInstallApkStatusBean.getStatus(clientEndpoint, dpName, pkgName, version, target);
                        if (deviceStatus == null) {
                            LOG.error("installApk() error , can't find deploy on db,  devId="+clientEndpoint);
                            break;
                        }else {
                            int updstatus = deviceStatus.getStatus();
                            if(updstatus == 0){
                                Date fdt = new Date();
                                Long fTimeStamp = fdt.getTime();
                                if(fTimeStamp - bTimeStamp > AppStatusServlet.INSTALL_TIMEOUT){
                                    deviceInstallAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                                    deviceInstallAppStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                                    Date dt = new Date();
                                    deviceInstallAppStatus.setTsEnd(dt.getTime());
                                    deviceInstallApkStatusBean.updateStatus(deviceInstallAppStatus);
                                    break;
                                }
                                // deploy is running, waiting
                                try {
                                    Thread.sleep(5000);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                continue;
                            }
                            else{
                                // deploy is finish, can return now
                                break;
                            }
                        }
                    }
                }
            }
        }else{
            LOG.error("Client null");
        }
        installSemaphore.release();
    }

    protected  void doExec(ExecContext execContext){
        try{
            execSemaphore.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
            return;
        }
        LOG.info("exec() context="+ execContext.toString());
        String target = execContext.getTarget();
        String clientEndpoint = execContext.getEndpoint();
        String taskName = execContext.getTaskName();
        String value = execContext.getValue();
        Client client = this.getClientRegistry().get(clientEndpoint);
        LwM2mResponse cResponse = null;
        if(client != null){
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            IDeviceExecStatusBean deviceExecStatusBean = new DeviceExecStatusBean();
            DeviceExecStatus deviceExecStatus = deviceExecStatusBean.getStatus(clientEndpoint, taskName, target);
            Date bt = new Date();
            deviceExecStatus.setTsBegin(bt.getTime());
            deviceExecStatusBean.updateStatus(deviceExecStatus);
            cResponse =  this.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(value)), ContentFormat.TEXT, true));


            if(deviceExecStatus == null){
                LOG.error("[doexec] getDeviceExecStatus is null");
                return;
            }
            int errorCode = OtaCode.NO_ERROR;
            int statusCode = OtaCode.OTA_UPDATE_STATUS_IS_RUNNING;
            if (cResponse!= null&& cResponse.getCode() == ResponseCode.CHANGED) {
                statusCode = OtaCode.OTA_UPDATE_STATUS_SUCCESS;
                errorCode = OtaCode.NO_ERROR;

            }else{
                if (cResponse == null) {
                    // may success, so I can't update to fail now
                    statusCode = OtaCode.OTA_UPDATE_STATUS_SUCCESS;
                    errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                    LOG.error("[doexec] error: response null , devId="+clientEndpoint);
                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){
                    statusCode = OtaCode.OTA_UPDATE_STATUS_FAIL;
                    errorCode = OtaCode.NOT_SUPPORT;
                    LOG.error("[doexec] error: get fail resp not support, devId="+clientEndpoint);

                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){
                    statusCode = OtaCode.OTA_UPDATE_STATUS_FAIL;
                    errorCode = OtaCode.ERROR_REQUEST_TIMEOUT;
                    LOG.error("[doexec] error: get fail request timeout, devId="+clientEndpoint);

                }else{
                    statusCode = OtaCode.OTA_UPDATE_STATUS_FAIL;
                    errorCode = OtaCode.ERROR_EXEC_ERROR;
                    LOG.error("[doexec] error: get fail resp , devId="+clientEndpoint);
                }
            }
            sendEmqpCallBackStatusMsg(clientEndpoint, taskName, statusCode, errorCode ,target, client.getTz(), String.valueOf(new Date().getTime()),"", "2", "");
            deviceExecStatus.setStatus(statusCode);
            deviceExecStatus.setErrorCode(errorCode);
            Date dt = new Date();
            deviceExecStatus.setTsEnd(dt.getTime());
            deviceExecStatusBean.updateStatus(deviceExecStatus);
        }
        execSemaphore.release();

    }
    protected void doSolutionApp(SolutionAppContext solutionAppContext){
        try{
            solutionAppSemaphore.acquire();
        } catch (InterruptedException e) {
            e.printStackTrace();
            return;
        }
        LOG.info("doSolutionApp() context="+ solutionAppContext.toString());
        String target = solutionAppContext.getTarget();
        String clientEndpoint = solutionAppContext.getEndpoint();
        String taskName = solutionAppContext.getTaskName();
        String value = solutionAppContext.getValue();
        Client client = this.getClientRegistry().get(clientEndpoint);
        String type = solutionAppContext.getType();
        String funcId = solutionAppContext.getFuncId();
        LwM2mResponse cResponse = null;
        if(client != null){
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            ISolutionAppStatusBean solutionAppSatusBean = new SolutionAppStatusBean();
            SolutionAppStatus solutionAppStatus = solutionAppSatusBean.getStatus(clientEndpoint, taskName, target, type, funcId);
            if(solutionAppStatus == null){
                LOG.error("[doSolutionApp] getSolutionAppStatus is null");
                return;
            }
            Date bt = new Date();
            solutionAppStatus.setTsBegin(bt.getTime());
            solutionAppSatusBean.updateStatus(solutionAppStatus);
            JSONObject content = new JSONObject();
            content.put("appname", type);
            content.put("funcid", funcId);
            content.put("param", value);
            cResponse =  this.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(content.toString())), ContentFormat.TEXT, true));

            if(cResponse == null) {
                // may success, so I can't update to fail now

                solutionAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                solutionAppStatus.setErrorCode(OtaCode.ERROR_REQUEST_TIMEOUT);
                Date dt = new Date();
                solutionAppStatus.setTsEnd(dt.getTime());
                solutionAppSatusBean.updateStatus(solutionAppStatus);

                LOG.error("[doSolutionApp] error: response null , devId="+clientEndpoint);
            }else{

                if (cResponse.getCode() == ResponseCode.CHANGED) {
                    solutionAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_SUCCESS);
                    solutionAppStatus.setErrorCode(OtaCode.NO_ERROR);
                    Date dt = new Date();
                    solutionAppStatus.setTsEnd(dt.getTime());
                    solutionAppSatusBean.updateStatus(solutionAppStatus);
//                    LOG.info("[doSolutionApp] is success , devId="+clientEndpoint+","+"taskname="+taskName);

                }else if(cResponse.getCode() == ResponseCode.NOT_FOUND){

                    solutionAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                    solutionAppStatus.setErrorCode(OtaCode.NOT_SUPPORT);
                    Date dt = new Date();
                    solutionAppStatus.setTsEnd(dt.getTime());
                    solutionAppSatusBean.updateStatus(solutionAppStatus);
                    LOG.error("[doSolutionApp] error: get fail resp not support, devId="+clientEndpoint);

                }else if(cResponse.getCode() == ResponseCode.SERVER_ERROR){

                    solutionAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                    solutionAppStatus.setErrorCode(OtaCode.ERROR_REQUEST_TIMEOUT);
                    Date dt = new Date();
                    solutionAppStatus.setTsEnd(dt.getTime());
                    solutionAppSatusBean.updateStatus(solutionAppStatus);
                    LOG.error("[doSolutionApp] error: get fail request timeout, devId="+clientEndpoint);

                }else if(cResponse.getCode() == ResponseCode.BAD_REQUEST){
                    String errorMsg  = cResponse.getErrmsg();
                    int errorCode = OtaCode.ERROR_EXEC_ERROR;
                    if(!StringUtils.isEmpty(errorMsg)){
                        try {
                            JSONObject errorMsgJson = JSONObject.fromObject(errorMsg);
                            errorCode = errorMsgJson.getInt("errcode");
                        }catch (Exception e) {
                        }
                    }
                    solutionAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                    solutionAppStatus.setErrorCode(errorCode);
                    Date dt = new Date();
                    solutionAppStatus.setTsEnd(dt.getTime());
                    solutionAppSatusBean.updateStatus(solutionAppStatus);
                    LOG.error("workorder() error: get fail resp, exec error , devId=" + clientEndpoint);
                }else{

                    solutionAppStatus.setStatus(OtaCode.OTA_UPDATE_STATUS_FAIL);
                    solutionAppStatus.setErrorCode(OtaCode.ERROR_EXEC_ERROR);
                    Date dt = new Date();
                    solutionAppStatus.setTsEnd(dt.getTime());
                    solutionAppSatusBean.updateStatus(solutionAppStatus);

                    // it is sure fail, so update status to fail
                    LOG.error("[doSolutionApp] error: get fail resp , devId="+clientEndpoint);
                }
            }

        }
        solutionAppSemaphore.release();
    }



    public LeshanServer(
    		String endpointID, String applicationID) {
        this(null, null, endpointID, applicationID);
    }

    /**
     * Initialize a server which will bind to default UDP port for CoAP (5684).
     */


    public LeshanServer(
            final ClientRegistry clientRegistry,
            final ObservationRegistry observationRegistry,
            String endpointID, String applicationID) {
        int appInstThreads = 50;
        int pluginsSetupThreads = 50;
        int bspInstThreads = 30;
        int wdInstThreads = 50;
        int execInstThreads = 50;
        int fileInstThreads = 50;
        int solutionAppThreads = 30;


        int wdInstQueue = 10000;
        int appInstQueue = 10000;
        int bspInstQueue = 10000;
        int pluginsSetupQueue = 10000;
        int execInstQueue = 10000;
        int fileInstQueue = 10000;
        int solutionAppIntQueue = 10000;

        this.endpointID = endpointID;
        this.applicationID = applicationID;
        // init registry
        if (clientRegistry == null) {
            //this.clientRegistry = new ClientRegistryAdvImpl();
			this.clientRegistry = new ClientRegistryAdvImpl();
		} else {
			this.clientRegistry = clientRegistry;
		}

        if (observationRegistry == null) {
			this.observationRegistry = new ObservationRegistryImpl();
		} else {
			this.observationRegistry = observationRegistry;
		}

        // Cancel observations on client unregistering
        this.clientRegistry.addListener(new ClientRegistryListener() {

            @Override
            public void updated(final Client clientUpdated) {
            }

            @Override
            public void unregistered(final Client client) {
                LeshanServer.this.observationRegistry.cancelObservations(client);
            }

            @Override
            public void registered(final Client client) {
            }
        });

        // init MQTT server
        mqttClient = new MQTTWrapper();

        // define /rd resource
        final RegisterResource rdResource = new RegisterResource(this.clientRegistry);
        mqttClient.add(rdResource);

        // define /dpstus resource
        final DeploystatusResource dpsResource = new DeploystatusResource();
        mqttClient.add(dpsResource);

        // define /report resource
        final AutoReportResource reportResource = new AutoReportResource();
        mqttClient.add(reportResource);

        //define /heartbeat resource
        final HeartBeatResource heartBeatResource = new HeartBeatResource(this.clientRegistry);
        mqttClient.add(heartBeatResource);

        //init heartbeat map
        Maintain maintain = Maintain.getInstance(this.clientRegistry);
        ConcurrentHashMap<String, String> hbMaintainMap =  maintain.getMaintainMap();
//        LOG.info("hbMaintainMapLength="+hbMaintainMap.keySet().size());
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice[] clientDevices = clientDeviceBean.getClientDeviceByStatus(true);
        for(int i=0; i<clientDevices.length; i++){
            Date dt = new Date();
            Long temp = dt.getTime();
            hbMaintainMap.put(clientDevices[i].getEndpoint(), String.valueOf(temp));
        }
        maintain.setMaintainMap(hbMaintainMap);
        new Thread(maintain).start();

        requestSender = new MQTTLwM2mRequestSender(endpointID, applicationID, this.observationRegistry);

        // get property for app & bsp thread number
        Properties properties = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream("server.conf");
            properties.load(in);
            if(properties.getProperty("APP_INST_THREADS") != null)
                appInstThreads = Integer.parseInt(properties.getProperty("APP_INST_THREADS"));

            if(properties.getProperty("PLUGINS_SETUP_THREADS") != null)
                pluginsSetupThreads = Integer.parseInt(properties.getProperty("PLUGINS_SETUP_THREADS"));

            if(properties.getProperty("BSP_INST_THREADS") != null)
                bspInstThreads = Integer.parseInt(properties.getProperty("BSP_INST_THREADS"));

            if(properties.getProperty("WD_INST_THREADS") != null)
                wdInstThreads = Integer.parseInt(properties.getProperty("WD_INST_THREADS"));

            if(properties.getProperty("EXEC_INST_THREADS") != null)
                execInstThreads = Integer.parseInt(properties.getProperty("EXEC_INST_THREADS"));

            if(properties.getProperty("FILE_INST_THREADS") != null)
                fileInstThreads = Integer.parseInt(properties.getProperty("FILE_INST_THREADS"));

            if(properties.getProperty("SOLUTION_APP_THREADS") != null)
                solutionAppThreads = Integer.parseInt(properties.getProperty("SOLUTION_APP_THREADS"));


            if(properties.getProperty("APP_INST_QUEUE") != null)
                appInstQueue = Integer.parseInt(properties.getProperty("APP_INST_QUEUE"));

            if(properties.getProperty("PLUGINS_SETUP_QUEUE") != null)
                pluginsSetupQueue = Integer.parseInt(properties.getProperty("PLUGINS_SETUP_QUEUE"));

            if(properties.getProperty("BSP_INST_QUEUE") != null)
                bspInstQueue = Integer.parseInt(properties.getProperty("BSP_INST_QUEUE"));

            if(properties.getProperty("WD_INST_QUEUE") != null)
                wdInstQueue = Integer.parseInt(properties.getProperty("WD_INST_QUEUE"));

            if(properties.getProperty("EXEC_INST_THREADS") != null)
                execInstQueue = Integer.parseInt(properties.getProperty("EXEC_INST_QUEUE"));

            if(properties.getProperty("FILE_INST_THREADS") != null)
                fileInstQueue = Integer.parseInt(properties.getProperty("FILE_INST_QUEUE"));

            if(properties.getProperty("SOLUTION_APP_QUEUE") != null)
                solutionAppIntQueue = Integer.parseInt(properties.getProperty("SOLUTION_APP_QUEUE"));

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != in) {
                    in.close();
                }
            }catch (IOException e) {
                e.printStackTrace();
            }
        }

        // init bsp-deploy queue and threads
        deployQueue = new ArrayBlockingQueue<DeployContext>(bspInstQueue);
        executor =
                new ThreadPoolExecutor(
                        bspInstThreads+1,
                        bspInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        semaphore = new Semaphore(bspInstThreads);

        // init batch-setup queue and threads
        pluginsbatchScheduleQueue = new ArrayBlockingQueue<PluginsBatchScheduleContext>(pluginsSetupQueue);
        pluginsExecutor =
                new ThreadPoolExecutor(
                        pluginsSetupThreads+1,
                        pluginsSetupThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        pluginsSemaphore = new Semaphore(pluginsSetupThreads);

        // init app-deploy queue and threads
        installApkQueue = new ArrayBlockingQueue<InstallApkContext>(appInstQueue);
        installExecutor =
                new ThreadPoolExecutor(
                        appInstThreads+1,
                        appInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        installSemaphore = new Semaphore(appInstThreads);
        
        workorderQueue = new ArrayBlockingQueue<List<WorkorderContext>>(wdInstQueue);
        wdExecutor =
                new ThreadPoolExecutor(
                        wdInstThreads+1,
                        wdInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        wdSemaphore = new Semaphore(wdInstThreads);

        // init exec queue and thread
        execQueue = new ArrayBlockingQueue<ExecContext>(execInstQueue);
        execExecutor =
                new ThreadPoolExecutor(
                        execInstThreads+1,
                        execInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        execSemaphore = new Semaphore(execInstThreads);

        deployFileQueue = new ArrayBlockingQueue<DeployFileContext>(fileInstQueue);
        deployFileExecutor =
                new ThreadPoolExecutor(
                        fileInstThreads+1,
                        fileInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        deployFileSemaphore = new Semaphore(fileInstThreads);

        solutionAppQueue = new ArrayBlockingQueue<SolutionAppContext>(solutionAppIntQueue);
        solutionAppExecutor =
                new ThreadPoolExecutor(
                        solutionAppThreads+1,
                        solutionAppThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        solutionAppSemaphore = new Semaphore(solutionAppThreads);

        //deviceon
        profileQueue = new ArrayBlockingQueue<DeviceOnProfileContext>(appInstQueue);
        profileExecutor =
                new ThreadPoolExecutor(
                        appInstThreads+1,
                        appInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
        profileSemaphore = new Semaphore(appInstThreads);
        batchExecQueue = new ArrayBlockingQueue<DeviceOnProfileContext>(appInstQueue);
        batchExecExecutor=
                new ThreadPoolExecutor(
                        appInstThreads+1,
                        appInstThreads+1,
                        3,
                        TimeUnit.SECONDS,
                        new LinkedBlockingQueue<Runnable>(10000),
                        Executors.defaultThreadFactory(),
                        new ThreadPoolExecutor.DiscardPolicy());
    }

    /**
     * Starts the server and binds it to the specified port.
     */
    @Override
	public void start() {
        // load resource definitions
        // jinxin added
        //String modelPath = this.getClass().getClassLoader().getResource("models").toExternalForm();
        String modelPath = System.getProperty("user.dir") + "/models";
        //String modelPath = this.getClass().getClassLoader().getResource("models").getPath();
        //jar:file:/app/web/leshan-2015/leshan-mqtt-server-demo/target/leshan-mqtt-server-demo-1.0.0-ADV-jar-with-dependencies.jar!/models
//        LOG.info("path = " + modelPath);

        File file = new File(modelPath);
        Resources.load(file);
        while (true){
            isConnected = mqttClient.start();
            if(isConnected) {
                LOG.info("mqtt connect success!");
                break;
            }else{
                LOG.error("mqtt connect fail!");
                try {
                    Thread.sleep(10 * 1000);
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        }

        // Create a server message receiver and set the callback
        callback = new MqttV3MessageReceiver(mqttClient);
        mqttClient.setCallBack(callback);
        requestSender.setMqttV3MessageReceiver(callback);
        requestSender.setMqttClient(mqttClient);

        // Subscribe a topic to broker
        StringBuilder sb = new StringBuilder(20);
        sb.append(SUBSCRIBE_TOPIC_START+"/+/")
          .append(this.endpointID)
          .append("/")
          .append(this.applicationID)
          .append("/#");

        mqttClient.subscribe(sb.toString(), QOS);

//        LOG.info("LW-M2M server started");

        // start client registry
        if (clientRegistry instanceof ClientRegistryAdvImpl) {
			((ClientRegistryAdvImpl) clientRegistry).start();
		}
    }

    /**
     * Stops the server and unbinds it from assigned ports (can be restarted).
     */
    @Override
	public void stop() {
        if(isConnected)
            mqttClient.stop();

        if (clientRegistry instanceof ClientRegistryAdvImpl) {
            /* try */ {
                ((ClientRegistryAdvImpl) clientRegistry).stop();
            } /* catch (final InterruptedException e) {
                LOG.info("LW-M2M server started");
            } */
        }
    }

    /**
     * Stops the server and unbinds it from assigned ports.
     */
    public void destroy() {
        mqttClient.destroy();

        if (clientRegistry instanceof ClientRegistryAdvImpl) {
            /* try */ {
                ((ClientRegistryAdvImpl) clientRegistry).stop();
            } /* catch (final InterruptedException e) {
                LOG.info("LW-M2M server started");
            } */
        }
    }

    @Override
    public ClientRegistry getClientRegistry() {
        return this.clientRegistry;
    }

    @Override
    public ObservationRegistry getObservationRegistry() {
        return this.observationRegistry;
    }

    @Override
    public SecurityRegistry getSecurityRegistry() {
        return null;
    }

    @Override
    public <T extends LwM2mResponse> T send(final Client destination, final DownlinkRequest<T> request) {
        return requestSender.send(destination, request);
    }

    @Override
    public <T extends LwM2mResponse> void send(final Client destination, final DownlinkRequest<T> request, final ResponseConsumer<T> responseCallback,
            final ExceptionConsumer errorCallback) {
        requestSender.send(destination, request, responseCallback, errorCallback);
    }
}
