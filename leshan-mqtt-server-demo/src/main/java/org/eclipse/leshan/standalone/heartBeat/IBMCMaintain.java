package org.eclipse.leshan.standalone.heartBeat;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import leshan.server.mqtt.impl.ClientManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static leshan.server.mqtt.impl.SimpleMqttClient.ibmcStatusMap;
import static leshan.server.mqtt.impl.SimpleMqttClient.sendAmqpEventMsg;

/**
 * @date ：Created in 11/22/19 11:01 AM
 * @description：maintain heartbeat
 */
public class IBMCMaintain implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger(IBMCMaintain.class);
    private ConcurrentHashMap<String, Long> maintainMap ;

    private final Long HEARTBEAT_TIMEOUT = 90*1000L;//1.5 min
    private static volatile IBMCMaintain instance = null;

    public static IBMCMaintain getInstance() {
        if (instance == null) {
            synchronized(IBMCMaintain.class){
                if(instance == null){
                    instance = new IBMCMaintain();
                }
            }
        }
        return instance;
    }

    private IBMCMaintain(){
        this.maintainMap = new ConcurrentHashMap<String, Long>();
    }

    public void updateMaintainMap(String ibmcId){
        this.maintainMap.put(ibmcId, System.currentTimeMillis());
    }

    public void deleteMaintainMap(String ibmcId){
        if( this.maintainMap.containsKey(ibmcId)){
            this.maintainMap.remove(ibmcId);
            LOG.info("[ibmc maintain]delete hbMaintainMap ibmcId="+ibmcId);
        }
    }

    @Override
    public void run() {
        while(true){

            if(maintainMap.isEmpty()){
                try {
                    Thread.sleep(60*1000);
                }catch (Exception e){
                    e.printStackTrace();
                }
                continue;
            }
            Iterator<Map.Entry<String, Long>> keyIt = maintainMap.entrySet().iterator();
            while (keyIt.hasNext()) {
//                String ibmcId = keyIt.next();
                Map.Entry<String, Long> entry = keyIt.next();
                String ibmcId = entry.getKey();
                Long saveTimeStamp = entry.getValue();
                if (saveTimeStamp == null) {
                    keyIt.remove();
                    continue;
                }
                long now = System.currentTimeMillis();
                Long timeout = now - saveTimeStamp;
//                LOG.info("[ibmcMainTain]"+ibmcId+":"+timeout);
                if(timeout > HEARTBEAT_TIMEOUT){
                    LOG.info("ibmcId: {} heartbeat offline", ibmcId);
                    ibmcStatusMap.put(ibmcId, false);
                    maintainMap.remove(ibmcId);
                    ClientDevice clientDevice = ClientManager.getByIbmcId(ibmcId);
                    if (clientDevice == null){
                        LOG.error("client is null, ibmcId="+ibmcId);
                        continue;
                    }
                    sendAmqpEventMsg(clientDevice, "oob_offline");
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
