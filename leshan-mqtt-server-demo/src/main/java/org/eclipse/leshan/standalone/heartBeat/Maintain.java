package org.eclipse.leshan.standalone.heartBeat;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import leshan.server.mqtt.impl.ClientManager;
import org.eclipse.leshan.server.client.ClientRegistry;
import org.eclipse.leshan.standalone.grpcImpl.GrpcImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;
import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEventTrendMsg;

/**
 * @date ：Created in 11/22/19 11:01 AM
 * @description：maintain heartbeat
 */
public class Maintain implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger(Maintain.class);
    private ConcurrentHashMap<String, Long> maintainMap ;
    private final Long HEARTBEAT_TIMEOUT = 2*60*1000L;//2 min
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
        this.maintainMap = new ConcurrentHashMap<String, Long>();
    }

    public void updateMaintainMap(String endpoint){
        maintainMap.put(endpoint, System.currentTimeMillis());

    }

    public void deleteMaintainMap(String endpoint){
        if( this.maintainMap.containsKey(endpoint)){
            this.maintainMap.remove(endpoint);
            LOG.info("[maintain]delete hbMaintainMap endpoint="+endpoint);
        }
    }
    public void setMaintainMap(ConcurrentHashMap<String, Long> map) {
        this.maintainMap.clear();
        this.maintainMap.putAll(map);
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
            Iterator<Map.Entry<String, Long>> keyIt = maintainMap.entrySet().iterator();
            while (keyIt.hasNext()) {
                Map.Entry<String, Long> entry = keyIt.next();
                String endpoint = entry.getKey();
                Long saveTimeStamp = entry.getValue();
                if (saveTimeStamp == null) {
                    keyIt.remove();
                    continue;
                }
                long now = System.currentTimeMillis();
//                LOG.info("endpoint="+endpoint+"#saveTimeStamp="+ saveTimeStamp+"#timeStamp="+timeStamp);
                Long timeout =now - saveTimeStamp;
//                LOG.info("[MainTain]"+endpoint+":"+timeout);
                if(timeout > HEARTBEAT_TIMEOUT){
                   ClientDevice device = ClientManager.get(endpoint);
                    if(device != null&& device.getIsOnline() == true){
                        LOG.info("[maintain heartbeat]set offline, endpointId = " + endpoint);
                        if(clientDeviceBean.setClientDeviceOnlineByEp(endpoint, false)){
                            device.setIsOnline(false);
                            ClientManager.add(device);
                            sendEmqpEventMsg(device.getEndpoint(), device.getDevName(), 4,  "", "info", "offline",  device.getTz(),  String.valueOf(new Date().getTime()), device.getDevName(), "",  "", "", "", true, "", "", "", "", "", "", "", "", "", "", "","","", "", "");
                            sendEventTrendMsg(endpoint, device.getTz(), String.valueOf(new Date().getTime()), "", "", "offline", "0", "0", "");
                            maintainMap.remove(endpoint);
                        }else{
                            LOG.error("[maintain heartbeat]set offline, endpointId = " + endpoint+" failed");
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
