package org.eclipse.leshan.standalone.heartBeat;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import leshan.server.mqtt.impl.ClientManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;

import static leshan.server.mqtt.impl.SimpleMqttClient.ibmcStatusMap;
import static leshan.server.mqtt.impl.SimpleMqttClient.sendAmqpEventMsg;

/**
 * @date ：Created in 11/22/19 11:01 AM
 * @description：maintain heartbeat
 */
public class IBMCMaintain implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger(IBMCMaintain.class);
    private ConcurrentHashMap<String, String> maintainMap ;

    private final int HEARTBEAT_TIMEOUT = 90*1000;//1.5 min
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
            for(String ibmcId: maintainMap.keySet()){
                Date dt = new Date();
                Long timeStamp = dt.getTime();
                String saveTimeStamp = maintainMap.get(ibmcId);
//                LOG.info("endpoint="+endpoint+"#saveTimeStamp="+ saveTimeStamp+"#timeStamp="+timeStamp);
                if(saveTimeStamp != null){
                    Long timeout = timeStamp - Long.valueOf(saveTimeStamp);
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
