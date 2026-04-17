package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.ibm.mqttv3.binding.*;
import org.eclipse.leshan.standalone.utils.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.*;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.*;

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
    private static final String QUERY_PARAM_TZ = "tz=";
    private static final String QUERY_PARAM_TC = "tc=";
    private static final String QUERY_PARAM_TARGETNAME = "tgname=";
    private static final String QUERY_PARAM_PID = "pid=";

    private static final String QUERY_PARAM_TREND_MSG = "trendMsg=";

    private static final String QUERY_PARAM_ADDRESS = "address=";
    private static final String QUERY_PARAM_KEYWORD = "keyword=";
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
                String content = null, tz=null, tc = null, targetName = null, pid = null, trendMsg= null, address=null, keyword=null;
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
                        }else if(param.startsWith(QUERY_PARAM_TREND_MSG)){
                            trendMsg = param.substring(9);
                        }else if(param.startsWith(QUERY_PARAM_ADDRESS)){
                            address = param.substring(8);
                        }else if(param.startsWith(QUERY_PARAM_KEYWORD)){
                            keyword = param.substring(8);
                        }
                    }
                    ClientDevice clientDevice = ClientManager.get(endpoint);
                    if(clientDevice == null){
                        LOG.error("Client does not exist in AppHub server");
                        return;
                    }
                    //type 0: info, 1: error, 2: warning
                    // appname=category, type = level, content=detail,pid=value,funcId = eventType
                    if(appName.equals("software") || appName.equals("hardware")){
                        String devname = clientDevice.getDevName();
                        //report deviceon event
                        sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid, "", "", "", false,  "", "", "", "", "", "", "", "", "", "", "","","", "", "");

                    }else if(appName.equals("peripheral")){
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
                        String devname = clientDevice.getDevName();
                        //report deviceon event
                        sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid, "", "", "",false, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
                    }else if(appName.equals("eventTrend")){
                        sendEventTrendMsg(endpoint, trendMsg);
                    }else if(appName.equals("reboot")){
                        String devname = clientDevice.getDevName();
                        sendEmqpEventMsg(endpoint, devname, type, content, "info", "reboot", tz, tc, targetName, pid, "", "", "", false, "", "", "", "", "", "", "", "", "", "", "", "", "", "", "");
                    }else if(appName.equals("battery")){
                        String devname = clientDevice.getDevName();
                        sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid, "", "", "", false, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
                    }else if(appName.equals("device_security")){
                        String devname = clientDevice.getDevName();
                        if(funcId.equals("network_status")){
                            sendEmqpEventMsg(endpoint, devname, type, content, "network_status", funcId, tz, tc, targetName, content, "", "", "", false, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
                        }else{
                            sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, content, "", "", "", false, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
                        }

                    }else if(appName.equals("software_change")){
                        String devname = clientDevice.getDevName();
                        sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid, "", "", "", false, "", "", "", "", "", "", "", "", "", "", "", "", "", "", "");
                    }else if(appName.equals("service_detect")){
                        sendEmqpServiceDetectMsg(endpoint,  tz, tc, funcId, keyword, address, Integer.valueOf(content));
                    }else{
                        String devname = clientDevice.getDevName();
                        sendEmqpEventMsg(endpoint, devname, type, content, appName, funcId, tz, tc, targetName, pid, "", "", "", false, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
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
// ithings alert level 0: info, 1: warning, 2 error
    private int switchGrpcAlertLevel(int level){
        switch (level){
            case 0:
                return 0;
            case 1:
                return 2;
            case 2:
                return 1;
        }
        return 0;
    }
}

