package org.eclipse.leshan.standalone.heartBeat;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import org.eclipse.leshan.server.client.ClientRegistry;
import org.eclipse.leshan.standalone.grpcImpl.GrpcImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;

/**
 * @date ：Created in 11/22/19 11:01 AM
 * @description：maintain heartbeat
 */
public class Maintain implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger(Maintain.class);
    private ConcurrentHashMap<String, String> maintainMap ;
    private final int HEARTBEAT_TIMEOUT = 2*60*1000;//2 min
    private static volatile Maintain instance = null;
    private final ClientRegistry clientRegistry;

    public static Maintain getInstance(ClientRegistry clientRegistry) {
        if (instance == null) {
            synchronized(Maintain.class){
                if(instance == null){
                    instance = new Maintain(clientRegistry);
                }
            }
        }
        return instance;
    }

    private Maintain(ClientRegistry clientRegistry){
        this.clientRegistry = clientRegistry;
        this.maintainMap = new ConcurrentHashMap<String, String>();
    }

    public ConcurrentHashMap<String, String>getMaintainMap(){
        return this.maintainMap;
    }

    public  void setMaintainMap(ConcurrentHashMap<String, String> maintainMap){
        this.maintainMap = maintainMap;
    }

    @Override
    public void run() {
//        LOG.info("maintain run");
        while(true){

            if(maintainMap.keySet().size() == 0){
                try {
                    Thread.sleep(60*1000);
                }catch (Exception e){
                    e.printStackTrace();
                }
                continue;
            }
            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
//            LOG.info("maintainMap Length="+maintainMap.keySet().size());
            for(String endpoint: maintainMap.keySet()){
                Date dt = new Date();
                Long timeStamp = dt.getTime();
                String saveTimeStamp = maintainMap.get(endpoint);
//                LOG.info("endpoint="+endpoint+"#saveTimeStamp="+ saveTimeStamp+"#timeStamp="+timeStamp);
                if(saveTimeStamp != null){
                    Long timeout = timeStamp - Long.valueOf(saveTimeStamp);
                    if(timeout > HEARTBEAT_TIMEOUT){
                        ClientDevice device = clientDeviceBean.getClientDeviceByEp(endpoint);
                        if(device != null&& device.getIsOnline() == true){
                            LOG.info("[maintain heartbeat]set offline, endpointId = " + endpoint);
                            device.setIsOnline(false);
                            if(clientDeviceBean.updateClientDevice(device)){
                                sendEmqpEventMsg(device.getEndpoint(), device.getDevName(), 4, device.getDevName()+" offline", "info", "offline",  device.getTz(),  String.valueOf(new Date().getTime()), device.getDevName(), "",  "", "", "", true, "", "", "", "", "", "", "");
                                maintainMap.remove(endpoint);
//                                GrpcImpl grpcImpl = GrpcImpl.getInstance();
//                                grpcImpl.reportAgentState(endpoint, "offline", device.getDevName());
//                                grpcImpl.reportIthingsAlertMsg( "Connect Status", "device abnormal offline", 2, device.getEndpoint(), device.getDevName());
                            }else{
                                LOG.error("[maintain heartbeat]set offline, endpointId = " + endpoint+" failed");
                            }
                        }
                    }
                }
            }
            try {
                Thread.sleep(30*1000);
                continue;
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
}
