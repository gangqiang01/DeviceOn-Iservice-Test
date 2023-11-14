package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.ibm.mqttv3.binding.MQTTExchange;
import com.ibm.mqttv3.binding.MQTTResource;
import com.ibm.mqttv3.binding.Request;
import com.ibm.mqttv3.binding.ResponseCode;

import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.client.ClientRegistry;
import org.eclipse.leshan.standalone.grpcImpl.GrpcImpl;
import org.eclipse.leshan.standalone.heartBeat.Maintain;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;

/**
 * @date ：Created in 11/22/19 2:15 PM
 * @description：receive heartBeat message
 */
public class HeartBeatResource extends MQTTResource {
    private static final Logger LOG = LoggerFactory.getLogger(HeartBeatResource.class);
    public static final String RESOURCE_NAME = "hb";
    private static final String QUERY_PARAM_ENDPOINT = "ep=";
    private final ClientRegistry clientRegistry;
    public HeartBeatResource(ClientRegistry clientRegistry) {
        super(RESOURCE_NAME);
        this.clientRegistry = clientRegistry;
    }

    @Override
    public void handlePOST(MQTTExchange exchange) {
        Request request = exchange.getRequest();

//        LOG.info("HeartBeatResource POST received : {}", request);

        String endpoint = null;

        try {

            for (String param : getParameters(request)) {
                if (param.startsWith(QUERY_PARAM_ENDPOINT)) {
                    endpoint = param.substring(3);
                }
            }

            if(endpoint != null){
                ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                Maintain hbMaintain = Maintain.getInstance(clientRegistry);
                ConcurrentHashMap<String, String> hbMaintainMap =  hbMaintain.getMaintainMap();
                //not add hbMaintainMap when first receive heart beat
//                ClientDevice device = clientDeviceBean.getClientDeviceByEpWithException(endpoint);
                ClientDevice device = null;
                try {
                    device  = clientDeviceBean.getClientDeviceByEpWithException(endpoint);
                }catch (Exception e){
                    LOG.error("Device register error:"+ e.getMessage());
                    exchange.respond(ResponseCode.BAD_REQUEST, "Sql error");
                    return;
                }
                if(device == null){
                    exchange.respond(ResponseCode.UNAUTHORIZED, "clear config");
                    return;
                }
                if(!device.getIsOnline()){
                   boolean res = clientDeviceBean.setOnlineClientDeviceByEp(endpoint);
                    //grpc
//                    GrpcImpl grpcImpl = GrpcImpl.getInstance();
//                    if(device.getIthingsEnable()!= null&&device.getIthingsEnable().equals("true")){
//                        grpcImpl.reportAgentState(endpoint, "online", device.getDevName());
//                    }
//                    grpcImpl.reportIthingsAlertMsg("Connect Status", "device online", 0, device.getEndpoint(), device.getDevName());
                    ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(endpoint);
                    sendEmqpEventMsg(endpoint, clientDevice.getDevName(), 4, clientDevice.getDevName()+" online", "info", "online", clientDevice.getTz(), String.valueOf(new Date().getTime()), clientDevice.getDevName(), "", "", "", "", true, "", "", "", "", "", "", "");
                   LOG.info("[HeartBeatResource][setOnlineClientDeviceByEp];endpoint="+endpoint + ";res="+res);
                }
                Date dt = new Date();
                Long temp = dt.getTime();
                hbMaintainMap.put(endpoint, String.valueOf(temp));
                String devName = "";
                if(!StringUtils.isEmpty(device.getDevName())){
                    devName = device.getDevName();
                }

                String signInfo = "";
                if(!StringUtils.isEmpty(device.getSignInfo())){
                    signInfo = device.getSignInfo();
                }
                if(device.getRunningStatus() != null&& device.getRunningStatus().equals(StatusType.DEVICE_STATUS_SLEEP)){
                    exchange.respond(ResponseCode.CHANGED, "deactivated&devname="+devName+"&sign="+signInfo);
                    return;
                }else if(device.getRunningStatus() != null&& device.getRunningStatus().equals(StatusType.DEVICE_STATUS_AWAKEN)){
                    exchange.respond(ResponseCode.CHANGED, "activate&devname="+devName+"&sign="+signInfo);
                    return;
                }
                exchange.respond(ResponseCode.CHANGED, "devname="+devName+"&sign="+signInfo);
                return;
            }
            exchange.respond(ResponseCode.CHANGED);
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
        String[] parameters = content.split(" ", 2);
        return Request.getParameters(parameters[0]);
    }
}
