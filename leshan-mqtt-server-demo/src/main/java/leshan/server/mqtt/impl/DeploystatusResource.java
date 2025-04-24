package leshan.server.mqtt.impl;


import com.advantech.mdm.dbmger.bean.*;
import com.advantech.mdm.dbmger.entity.*;

import com.advantech.mdm.dbmger.intf.IDeviceDeployFileStatusBean;
import com.advantech.mdm.dbmger.intf.IWorkorderStatusBean;
import com.auth0.jwt.internal.org.apache.commons.lang3.StringUtils;
import com.ibm.mqttv3.binding.MQTTExchange;
import com.ibm.mqttv3.binding.MQTTResource;

import leshan.server.mqtt.LeshanServer;
import org.eclipse.leshan.standalone.utils.LockObject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mqttv3.binding.Request;

import com.ibm.mqttv3.binding.ResponseCode;

import java.util.Date;
import java.util.List;

import com.advantech.mdm.dbmger.intf.IDeviceUpgradeStatusBean;

import org.eclipse.leshan.standalone.servlet.constant.StatusType;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.*;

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
    private static final String QUERY_PARAM_FILENAME = "fname";
    private static final String QUERY_PARAM_PROFILEVERSION = "pver";
    private static final String QUERY_PARAM_ALL = "all";

    private static final String QUERY_PARAM_TARGET = "target=";
    private static final String QUERY_PARAM_EXTRA = "extra";
    private static final String QUERY_PARAM_PROTOCOL_VERSION = "protocolVersion=";
    private static final String QUERY_PARAM_ERROR_MSG = "errorMsg=";

    private static final String QUERY_PARAM_SPS_VERSION = "sps_ver=";
    private static final String QUERY_PARAM_EVENT_TYPE = "eventType=";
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
        String target = null, tz=null, tc = null, fname = null, pversion = null, all=null, extra = null, protocolVersion = null, errorMsg=null, spsVersion=null, eventType=null;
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
                }else if(param.startsWith(QUERY_PARAM_PROFILEVERSION)){
                    pversion = param.substring(5);
                }else if(param.startsWith(QUERY_PARAM_FILENAME)){
                    fname = param.substring(6);
                }else if(param.startsWith(QUERY_PARAM_ALL)){
                    all = param.substring(4);
                }else if(param.startsWith(QUERY_PARAM_EXTRA)){
                    extra = param.substring(6);
                }else if(param.startsWith(QUERY_PARAM_PROTOCOL_VERSION)){
                    protocolVersion = param.substring(16);
                }else if(param.startsWith(QUERY_PARAM_ERROR_MSG)){
                    errorMsg = param.substring(9);
                }else if(param.startsWith(QUERY_PARAM_SPS_VERSION)){
                    spsVersion = param.substring(8);
                }else if(param.startsWith(QUERY_PARAM_EVENT_TYPE)){
                    eventType = param.substring(10);
                }
            }

            {
                //deviceon profile
                if(target.equals("/5/1/2")){
                    sendEmqpCallBackStatusMsg(endpoint, dpName, updstatus, errorcode ,target, tz, tc, extra, protocolVersion, errorMsg);
                    String key = String.format("%s%s", endpoint, dpName);
                    if(LeshanServer.bspMap.containsKey(key)){
                        LeshanServer.bspMap.remove(key);
                    }
                }else{
                    //分项
                    if(StringUtils.isEmpty(all)){
                        sendProfileSettingDeployMsg(endpoint, dpName, updstatus, errorcode ,target, tz, tc, fname, type, version, pversion, extra, protocolVersion);
                        if (!StringUtils.isEmpty(spsVersion)){
                            sendEmqpEventPkgMsg(endpoint, tz, tc, "sps", eventType, type, spsVersion);
                        }
                    //总项
                    }else{
                        sendEmqpCallBackStatusMsg(endpoint, dpName, updstatus, errorcode ,target, tz, tc, extra, protocolVersion, errorMsg);
                        String key = String.format("%s%s", endpoint, dpName);
                        if(LeshanServer.profileMap.containsKey(key)){
                            LeshanServer.profileMap.remove(key);
                        }
                    }
                }

                exchange.respond(ResponseCode.CHANGED);
                return;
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
