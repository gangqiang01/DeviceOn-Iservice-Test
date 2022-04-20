package leshan.server.mqtt.impl;


import com.advantech.mdm.dbmger.bean.*;
import com.advantech.mdm.dbmger.entity.*;

import com.advantech.mdm.dbmger.intf.IClientDeviceBean;

import com.advantech.mdm.dbmger.intf.IDeviceDeployFileStatusBean;
import com.advantech.mdm.dbmger.intf.IWorkorderStatusBean;
import com.ibm.mqttv3.binding.MQTTExchange;
import com.ibm.mqttv3.binding.MQTTResource;

import org.eclipse.leshan.standalone.utils.LockObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mqttv3.binding.Request;

import com.ibm.mqttv3.binding.ResponseCode;

import java.util.Date;
import java.util.List;

import com.advantech.mdm.dbmger.intf.IDeviceUpgradeStatusBean;

import org.eclipse.leshan.standalone.servlet.constant.StatusType;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpDeployStatusMsg;

/**
 * Created by root on 12/20/18.
 */
public class DeploystatusResource  extends MQTTResource {
    private static final Logger LOG = LoggerFactory.getLogger(DeploystatusResource.class);
    private final String BSP_DEPLOY_NAME = "sysbsp";
    public static final String RESOURCE_NAME = "dpstus";
    private static final String QUERY_PARAM_ENDPOINT = "ep=";
    private static final String QUERY_PARAM_DEPLOYNAME = "name=";
    private static final String QUERY_PARAM_DEPLOYTYPE = "tp=";
    private static final String QUERY_PARAM_DEPLOYVERSION = "ver=";
    private static final String QUERY_PARAM_DEPLOYSTATUS = "st=";
    private static final String QUERY_PARAM_DEPLOYUPDATESTATUS = "updst=";
    private static final String QUERY_PARAM_ERRORCODE = "ecd=";
    private static final String QUERY_PARAM_TZ = "tz";
    private static final String QUERY_PARAM_TC = "tc";

    private static final String QUERY_PARAM_TARGET = "target=";

    public DeploystatusResource() {
        super(RESOURCE_NAME);
    }

    @Override
    public void handlePOST(MQTTExchange exchange) {
        Request request = exchange.getRequest();

        LOG.info("DeploystatusResource POST received : {}", request);

        String endpoint = null;
        String dpName = null;
        String type = null;
        String version = null;
        String target = null, tz=null, tc = null;
        int status = 0;
        int updstatus = 0;
        int errorcode = 0;
        boolean ret = false;
        

        try {

            for (String param : getParameters(request)) {
                if (param.startsWith(QUERY_PARAM_ENDPOINT)) {
                    endpoint = param.substring(3);
                } else if (param.startsWith(QUERY_PARAM_DEPLOYSTATUS)) {
                    status = Integer.valueOf(param.substring(3));
                } else if (param.startsWith(QUERY_PARAM_DEPLOYNAME)) {
                    dpName = param.substring(5);
                } else if (param.startsWith(QUERY_PARAM_DEPLOYTYPE)) {
                    type = param.substring(3);
                } else if (param.startsWith(QUERY_PARAM_DEPLOYVERSION)) {
                    version = param.substring(4);
                } else if (param.startsWith(QUERY_PARAM_DEPLOYUPDATESTATUS)) {
                    updstatus = Integer.valueOf(param.substring(6));
                } else if (param.startsWith(QUERY_PARAM_ERRORCODE)) {
                    errorcode = Integer.valueOf(param.substring(4));
                } else if (param.startsWith(QUERY_PARAM_TARGET)) {
                    target = param.substring(7);
                }else if(param.startsWith(QUERY_PARAM_TC)){
                    tc = param.substring(3);
                }else if(param.startsWith(QUERY_PARAM_TZ)){
                    tz = param.substring(3);
                }
            }
            //
            {
                sendEmqpDeployStatusMsg(endpoint, dpName, updstatus, errorcode, target, tz, tc);

                //bsp deploy
                if(type.equals(BSP_DEPLOY_NAME)) {
                    // for bsp update
                    // lock bsp-one-deploy only
                    synchronized(LockObject.class) {
                        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                        DeviceUpgradeStatus deviceStatus = upbean.getStatus(endpoint, dpName, type, version);
                        if (deviceStatus != null) {
                            // update
                            ret = upbean.updateStatus(endpoint, dpName, type, version, status, updstatus, errorcode);
                            if (!ret) {
                                LOG.error("DeploystatusResource, update bspdb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "update deploy status failed");
                                return;
                            } else {
//                                LOG.info("DeploystatusResource, update bspdb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        }else{
                            // insert
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            ClientDevice device = clientDeviceBean.getClientDeviceByEp(endpoint);
                            if(device == null){
                                LOG.error("DeploystatusResource, not exist clientDevice, id=" + endpoint);
                                return;
                            }
                            String devname = device.getDevName();
                            DeviceUpgradeStatus newStatus = new DeviceUpgradeStatus(endpoint, dpName, type, version);
                            newStatus.setStatus(status);
                            newStatus.setDevname(devname);
                            newStatus.setUpdstatus(updstatus);
                            newStatus.setErrorCode(errorcode);
                            Date dt = new Date();
                            Long time = dt.getTime();
                            newStatus.setTsEnd(time);
                            ret = upbean.insertStatus(newStatus, time);
                            if (!ret) {
                                LOG.error("DeploystatusResource, insert bspdb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "update deploy status failed");
                                return;
                            } else {
//                                LOG.info("DeploystatusResource, insert bspdb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        }
                    }

                }
                    //not bsp
                 else {
                     //appInstallStatus
                    //old version agent, install app, whitelist add and remove
                    if(target == null ||
                            target.equals(StatusType.APP_INSTALL_TARGET)||
                            target.equals(StatusType.APP_ADD_WL_TARGET)||
                            target.equals(StatusType.APP_REMOVE_WL_TARGET)||
                            target.equals(StatusType.APP_SETKIOSK_TARGET)||
                            target.equals(StatusType.APP_CANCELKIOSK_TARGET)||
                            //windows package install
                            target.equals(StatusType.WIN_INSTALL_TARGET)||
                            target.equals(StatusType.WIN_UPGRADE_TARGET)||
                            target.equals(StatusType.WIN_UNINSTALL_TARGET)||
                            target.equals(StatusType.WZIP_INSTALL_TARGET)||
                            target.equals(StatusType.WZIP_UNINSTALL_TARGET)||
                            target.equals(StatusType.WZIP_UPGRADE_TARGET)||

                            //docker install
                            target.equals(StatusType.DOCKER_INSTALL_TARGET)||
                            target.equals(StatusType.DOCKER_UNINSTALL_TARGET)||
                            //swarm action
                            target.equals(StatusType.SWARM_INSTALL_TARGET)||
                            target.equals(StatusType.SWARM_UNINSTALL_TARGET)||
                            target.equals(StatusType.SWARM_RESTART_TARGET)||
                            target.equals(StatusType.SWARM_START_TARGET)||
                            target.equals(StatusType.SWARM_STOP_TARGET)||
                            target.equals(StatusType.SWARM_CONTENT_TARGET)||
                            //service action
                            target.equals(StatusType.SERVICE_REMOVE_TARGET)||
                            //compose action
                            target.equals(StatusType.COMPOSE_RESTART_TARGET)||
                            target.equals(StatusType.COMPOSE_START_TARGET)||
                            target.equals(StatusType.COMPOSE_STOP_TARGET)||
                            //container action
                            target.equals(StatusType.CONTAINER_START_TARGET)||
                            target.equals(StatusType.CONTAINER_STOP_TARGET)||
                            target.equals(StatusType.CONTAINER_KILL_TARGET)||
                            target.equals(StatusType.CONTAINER_PAUSE_TARGET)||
                            target.equals(StatusType.CONTAINER_RESTART_TARGET)||
                            target.equals(StatusType.CONTAINER_REMOVE_TARGET)||
                            target.equals(StatusType.CONTAINER_RESUME_TARGET)||
                            //image action
                            target.equals(StatusType.IMAGE_REMOVE_TARGET)||
                            target.equals(StatusType.IMAGE_FREMOVE_TARGET)||
                            //deb install
                            target.equals(StatusType.DEB_PKG_INSTALL_TARGET)||
                            target.equals(StatusType.DEB_PKG_UPGRADE_TARGET)||
                            target.equals(StatusType.DEB_PKG_UNINSTALL_TARGET)||
                            //CDS EXEC
                            target.equals(StatusType.CDS_START_APP)||
                            target.equals(StatusType.CDS_STOP_APP)||
                            target.equals(StatusType.CDS_WARM_APP)||
                            target.equals(StatusType.CDS_COLD_APP)||
                            target.equals(StatusType.CDS_ORIGIN_APP)||
                            target.equals(StatusType.CDS_DEPLOY_APP)||
                            target.equals(StatusType.CDS_RELOAD_APP)){
                        DeviceInstallAppStatusBean deviceInstallApkStatusBean = new DeviceInstallAppStatusBean();
                        DeviceInstallAppStatus deviceInstallAppStatus = null;
                        //Compatible with older versions of no target
                        if(target == null){
                            //type = package
                            deviceInstallAppStatus = deviceInstallApkStatusBean.getStatus(endpoint, dpName, type, version);
                        }else{
                            deviceInstallAppStatus = deviceInstallApkStatusBean.getStatus(endpoint, dpName, type, version, target);
                        }


                        if(deviceInstallAppStatus != null) {
                            //update
                            deviceInstallAppStatus.setStatus(updstatus);
                            deviceInstallAppStatus.setErrorCode(errorcode);
                            Date dt = new Date();
                            deviceInstallAppStatus.setTsEnd(dt.getTime());
                            ret = deviceInstallApkStatusBean.updateStatus(deviceInstallAppStatus);
                            if (!ret) {
                                LOG.error("DeploystatusResource, update appdb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "update deploy status failed");
                                return;
                            } else {
//                                LOG.info("DeploystatusResource, update appdb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        } else {
                            //insert
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            ClientDevice device = clientDeviceBean.getClientDeviceByEp(endpoint);
                            if(device == null){
                                LOG.error("DeploystatusResource, not exist clientDevice, id=" + endpoint);
                                return;
                            }
                            String devname = device.getDevName();
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus(endpoint,null, type, version);
                            installStatus.setTaskname(dpName);
                            installStatus.setDevname(devname);
                            Date dt = new Date();
                            installStatus.setTsEnd(dt.getTime());
                            installStatus.setStatus(updstatus);
                            installStatus.setErrorCode(errorcode);
                            ret = deviceInstallApkStatusBean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("DeploystatusResource, insert appdb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "update deploy status failed");
                                return;
                            } else {
//                                LOG.info("DeploystatusResource, insert appdb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        }
                        //deploy file
                    }else if(target.equals(StatusType.FILE_DEPLOY_TARGET)){
                        //MSG { LWM/S/eclipse/56783/leshan-server/POST/dpstus [5 00:19:0f:2a:51:f5 mqtt-client ep=00:19:0f:2a:51:f5&name=fdsg1575017837118&tp=ZIP图标.png&target=/40003/0/27206&ver=/cache&st=0&updst=2&ecd=0]}
                        IDeviceDeployFileStatusBean deviceDeployFileStatusBean = new DeviceDeployFileStatusBean();
                        DeviceDeployFileStatus deviceDeployFileStatus = null;
                        deviceDeployFileStatus = deviceDeployFileStatusBean.getStatus(endpoint, dpName, target, type);

                        if(deviceDeployFileStatus != null) {
                            //update
                            deviceDeployFileStatus.setStatus(updstatus);
                            deviceDeployFileStatus.setErrorCode(errorcode);
                            Date dt = new Date();
                            deviceDeployFileStatus.setTsEnd(dt.getTime());
                            ret = deviceDeployFileStatusBean.updateStatus(deviceDeployFileStatus);
                            if (!ret) {
                                LOG.error("DeploystatusResource, update filedb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "update deploy status failed");
                                return;
                            } else {
//                                LOG.info("DeploystatusResource, update filedb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        } else {
                            //insert
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            ClientDevice device = clientDeviceBean.getClientDeviceByEp(endpoint);
                            if(device == null){
                                LOG.error("DeploystatusResource, not exist clientDevice, id=" + endpoint);
                                return;
                            }
                            String devname = device.getDevName();
                            DeviceDeployFileStatus deployFileStatus = new DeviceDeployFileStatus(endpoint, type, dpName);
                            deployFileStatus.setDevname(devname);
                            //version =savepath
                            deployFileStatus.setSavepath(version);
                            Date dt = new Date();
                            deployFileStatus.setTsEnd(dt.getTime());
                            deployFileStatus.setStatus(updstatus);
                            deployFileStatus.setErrorCode(errorcode);
                            ret = deviceDeployFileStatusBean.insertStatus(deployFileStatus);
                            if (!ret) {
                                LOG.error("DeploystatusResource, insert filedb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "update deploy file status failed");
                                return;
                            } else {
//                                LOG.info("DeploystatusResource, insert filedb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        }
                    }else{
                        //workorderStatus
                        //set workorder
                        IWorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
                        WorkorderStatus workorderStatus = null;
                        if(target.equals(StatusType.BOOTANIMATION_WD_TARGET)){
                            // set bootanimation
                            workorderStatus = workorderStatusBean.getStatus(endpoint, dpName , target);

                        }else{
                            //set pre-install app and kiosk
                            workorderStatus = workorderStatusBean.getStatus(endpoint, dpName , type, version, target);
                        }
                        if(workorderStatus != null){
                            workorderStatus.setStatus(updstatus);
                            workorderStatus.setErrorCode(errorcode);
                            Date dt = new Date();
                            workorderStatus.setTsEnd(dt.getTime());
                            ret = workorderStatusBean.updateStatus(workorderStatus);
                            if (!ret) {
                                LOG.error("workorderStatus, update workorderStatusdb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "workorder deploy status failed");
                                return;
                            } else {
//                                LOG.info("workorderStatus, update workorderStatusdb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        }else{
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            ClientDevice device = clientDeviceBean.getClientDeviceByEp(endpoint);
                            if(device == null){
                                LOG.error("workorderStatus, not exist clientDevice, id=" + endpoint);
                                return;
                            }
                            String devname = device.getDevName();
                            WorkorderStatus workorderStatus1 = new WorkorderStatus(dpName, null, type, version);
                            workorderStatus1.setDevname(devname);
                            workorderStatus1.setTarget(target);
                            Date dt = new Date();
                            workorderStatus1.setTsEnd(dt.getTime());
                            workorderStatus1.setStatus(updstatus);
                            workorderStatus1.setErrorCode(errorcode);
                            ret = workorderStatusBean.insertStatus(workorderStatus1);
                            if (!ret) {
                                LOG.error("workorderStatus, insert workorderStatusdb fail, id=" + endpoint);
                                exchange.respond(ResponseCode.SERVER_ERROR, "workorder deploy status failed");
                                return;
                            } else {
//                                LOG.info("workorderStatus, insert workorderStatusdb success, id=" + endpoint);
                                exchange.respond(ResponseCode.CHANGED);
                                return;
                            }
                        }

                    }

                }
            }
        } catch (NumberFormatException e) {
            exchange.respond(ResponseCode.BAD_REQUEST, "Lifetime parameter must be a valid number");
        }
    }
    private List<String> getParameters(Request request) {
        String content = request.getPayloadText();
    	/*
    	 * Content will have following 2 parameters delimited by space,
    	 * list of registeration parameters delimited by &
    	 * list of objects supported by client
    	 *
    	 */
//    	LOG.info("content="+content);
        // solve if has space in parameter error
//        String[] parameters = content.split(" ", 2);
        return Request.getParameters(content);
    }
}
