package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.EventMsgBean;
import com.advantech.mdm.dbmger.bean.SolutionAppBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.EventMsg;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.advantech.mdm.dbmger.intf.IEventMsgBean;
import com.advantech.mdm.dbmger.intf.ISolutionAppBean;
import com.ibm.mqttv3.binding.*;
import org.eclipse.leshan.standalone.servlet.constant.EventMsgType;
import org.eclipse.leshan.standalone.utils.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.*;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;

/**
 * Created by root on 12/20/18.
 */
public class AutoReportResource  extends MQTTResource {
    private static final Logger LOG = LoggerFactory.getLogger(AutoReportResource.class);
    public static final String RESOURCE_NAME = "report";
    private static final String QUERY_PARAM_ENDPOINT = "ep=";
    private static final String QUERY_PARAM_RESNAME = "res=";
    private static final String QUERY_PARAM_IDNAME = "id=";
    private static final String QUERY_PARAM_VALNAME = "val=";
    private static final String QUERY_PARAM_TYPE = "type=";

    //deviceon amqp param
    private static final String QUERY_PARAM_TZ = "tz";
    private static final String QUERY_PARAM_TC = "tc";
    private static final String QUERY_PARAM_TARGETNAME = "tgname";
    private static final String QUERY_PARAM_PID = "pid";
    private static AutoReportRegistry autoReportRegistry = new AutoReportRegistry();
    private static WebsocketRegistry websocketRegistry = new WebsocketRegistry();

    public AutoReportResource() {
        super(RESOURCE_NAME);
    }
    public static AutoReportRegistry getAutoReportRegistry(){
        return autoReportRegistry;
    }
    public static WebsocketRegistry getWebsocketRegistry(){
        return websocketRegistry;
    }

    public static ThreadPoolExecutor executor = new ThreadPoolExecutor(
            2,
            3,
            3,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(10000),
            Executors.defaultThreadFactory(),
            new ThreadPoolExecutor.DiscardPolicy());
    @Override
    public void handlePOST(MQTTExchange exchange){
        final Request request = exchange.getRequest();

//        LOG.info("AutoReportResource POST received : {}", request);
        executor.execute(new Runnable() {
            @Override
            public void run() {
                String endpoint = null;
                String appName = null;
                String funcId = null;
                String content = null, tz=null, tc = null, targetName = null, pid = null;
                Integer type = null;
                try {

                    for (String param : getParameters(request)) {
                        if (param.startsWith(QUERY_PARAM_ENDPOINT)) {
                            endpoint = param.substring(3);
                        } else if (param.startsWith(QUERY_PARAM_RESNAME)) {
                            appName = param.substring(4);
                        } else if (param.startsWith(QUERY_PARAM_IDNAME)) {
                            funcId = param.substring(3);
                        } else if (param.startsWith(QUERY_PARAM_VALNAME)) {
                            content = param.substring(4);
                        } else if (param.startsWith(QUERY_PARAM_TYPE)) {
                            type = Integer.valueOf(param.substring(5));
                        }else if(param.startsWith(QUERY_PARAM_TC)){
                            tc = param.substring(3);
                        }else if(param.startsWith(QUERY_PARAM_TZ)){
                            tz = param.substring(3);
                        }else if(param.startsWith(QUERY_PARAM_TARGETNAME)){
                            targetName = param.substring(7);
                        }else if(param.startsWith(QUERY_PARAM_PID)){
                            pid = param.substring(4);
                        }
                    }

//            LOG.info("endpoint:"+endpoint+"; appname:"+appName+"; id:"+funcId+"; content:"+content+"type:"+type);
                    if(funcId.equals("overview")){
                        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                        if(!clientDeviceBean.isExistClientDeviceByEp(endpoint)){
                            LOG.error("Client does not exist in AppHub server");
                            return;
                        }
                        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(endpoint);
                        long oldStatus = clientDevice.getDeviceStatus();
                        if(appName.equals("software")){
                            clientDevice.setSoftwarestatus(type);
                        }else if(appName.equals("hardware")){
                            clientDevice.setHardwarestatus(type);
                        }
                        if(clientDevice.getHardwarestatus()==1 || clientDevice.getSoftwarestatus() ==1){
                            clientDevice.setDeviceStatus(1);
                        }else if(clientDevice.getHardwarestatus()==2 || clientDevice.getSoftwarestatus() ==2){
                            clientDevice.setDeviceStatus(2);
                        }else{
                            clientDevice.setDeviceStatus(0);
                        }
                        boolean res = clientDeviceBean.updateClientDevice(clientDevice);
                        if(!res){
                            LOG.error("[AutoReportResource]update clientDeviceStatus error:"+ res);
                        }
                        long newStatus = clientDevice.getDeviceStatus();
                        if(oldStatus != newStatus){
                            String devname = clientDeviceBean.getDevnameByDevId(endpoint);
                            autoReportRegistry.reportData(endpoint, devname, appName, funcId, content, type);
//                    websocketRegistry.reportData(endpoint, devname, appName, funcId, content, type);
                        }
                    }else{
                        //type 0: info, 1: error, 2: warning
                        if(appName.equals("software") || appName.equals("hardware")){
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            if(!clientDeviceBean.isExistClientDeviceByEp(endpoint)){
                                LOG.error("Client does not exist in AppHub server");
                                return;
                            }
                            IEventMsgBean eventMsgBean = new EventMsgBean();
                            String devname = clientDeviceBean.getDevnameByDevId(endpoint);
                            EventMsg eventMsg = new EventMsg();
                            eventMsg.setDeviceId(endpoint);
                            eventMsg.setContent(content);
                            eventMsg.setDevname(devname);
                            eventMsg.setFuncId(funcId);
                            eventMsg.setPkgname(appName);
                            eventMsg.setType(type);
                            boolean res = eventMsgBean.insertEvent(eventMsg);
                            if(!res){
                                LOG.error("[AutoReportResource]insert eventMsg error:"+ res);
                            }
                            //report deviceon event
                            sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid);

                            autoReportRegistry.reportData(endpoint, devname, appName, funcId, content, type);
                            websocketRegistry.reportData(endpoint, devname, appName, funcId, content, type);
                        }else if(appName.equals("peripheral")){
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            if(!clientDeviceBean.isExistClientDeviceByEp(endpoint)){
                                LOG.error( "Client does not exist in AppHub server");
                                return;
                            }
                            String[] list = content.split(" ");
                            for(int i = 0; i < list.length; i++){
                                if(list[i].contains(":")){
                                    String[] usb = list[i].split(":");
                                    UsbAnalyse usbAnalyse = new UsbAnalyse();
                                    String usbname= usbAnalyse.usbAnalyse(usb[0], usb[1]);
                                    content = content.replace(list[i], usbname);
                                }else{
                                    continue;
                                }
                            }
                            IEventMsgBean eventMsgBean = new EventMsgBean();
                            String devname = clientDeviceBean.getDevnameByDevId(endpoint);
                            EventMsg eventMsg = new EventMsg();
                            eventMsg.setDeviceId(endpoint);
                            eventMsg.setContent(content);
                            eventMsg.setDevname(devname);
                            eventMsg.setFuncId(funcId);
                            eventMsg.setPkgname(appName);
                            eventMsg.setType(type);
                            boolean res = eventMsgBean.insertEvent(eventMsg);
                            if(!res){
                                LOG.error("[AutoReportResource]insert eventMsg error:"+ res);
                            }
                            //report deviceon event
                            sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid);

                            autoReportRegistry.reportData(endpoint, devname, appName, funcId, content, type);
                            websocketRegistry.reportData(endpoint, devname, appName, funcId, content, type);
                        }else if(appName.equals("status")){
                            if(funcId.equals("isBind")){
                                IClientDeviceBean deviceBean = new ClientDeviceBean();
                                ClientDevice clientDevice = deviceBean.getClientDeviceByEp(endpoint);
                                String devname = clientDevice.getDevName();
                                if(content.equals("true")){
                                    clientDevice.setIsBind(true);
                                }else{
                                    clientDevice.setIsBind(false);
                                }
                                deviceBean.updateClientDevice(clientDevice);
                                autoReportRegistry.reportData(endpoint, devname, appName, funcId, content, type);
                            }
                        }else{
                            ISolutionAppBean solutionAppBean = new SolutionAppBean();
                            boolean isAdd = solutionAppBean.isExistSolutionAppByAppname(appName);
                            if(!isAdd){
                                LOG.error( "Solution app does not exist in AndroidDM server");
                                return;
                            }
                            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                            if(!clientDeviceBean.isExistClientDeviceByEp(endpoint)){
                                LOG.error("Client does not exist in AndroidDM server");
                                return;
                            }
                            IEventMsgBean eventMsgBean = new EventMsgBean();
                            String devname = clientDeviceBean.getDevnameByDevId(endpoint);
                            EventMsg eventMsg = new EventMsg();
                            eventMsg.setDeviceId(endpoint);
                            eventMsg.setContent(content);
                            eventMsg.setDevname(devname);
                            eventMsg.setFuncId(funcId);
                            eventMsg.setPkgname(appName);
                            eventMsg.setType(EventMsgType.AUTOREPORT.ordinal());
                            boolean res = eventMsgBean.insertEvent(eventMsg);
                            if(!res){
                                LOG.error("[AutoReportResource]insert eventMsg error:"+ res);
                            }
                            autoReportRegistry.reportData(endpoint, devname, appName, funcId, content.replace("\"", "\'" ), type);
                        }
                    }
                } catch (NumberFormatException | IOException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        });
        exchange.respond(ResponseCode.CHANGED);
    }
    private List<String> getParameters(Request request) {
        String content = request.getPayloadText();
    	/*
    	 * Content will have following 2 parameters delimited by space,
    	 * list of registeration parameters delimited by &
    	 * list of objects supported by client
    	 *
    	 */
//        String[] parameters = content.split(" ", 2);
        // solve if has space in parameter error
        return Request.getParameters(content);
    }
}

