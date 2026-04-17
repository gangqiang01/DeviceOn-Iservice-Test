package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientManager{
    private static Map<String, ClientDevice> clientMap = new ConcurrentHashMap<>();

    private static Map<String, ClientDevice> ibmcClientMap = new ConcurrentHashMap<>();

    public static ClientDevice get(String endpoint) {
        ClientDevice result =null;
        if (clientMap.containsKey(endpoint)){
            result = clientMap.get(endpoint);
        }else{
            IClientDeviceBean devBean = new ClientDeviceBean();
            result = devBean.getClientDeviceByEp(endpoint);
            if(result == null){
                return null;
            }
            clientMap.put(endpoint, result);
        }
        return result;
    }

    public static ClientDevice getByIbmcId(String ibmcId){
        ClientDevice result =null;
        if (ibmcClientMap.containsKey(ibmcId)){
            result = ibmcClientMap.get(ibmcId);
        }else{
            IClientDeviceBean devBean = new ClientDeviceBean();
            result = devBean.getClientDeviceByIBmcId(ibmcId);
            if(result == null){
                return null;
            }
            ibmcClientMap.put(ibmcId, result);
        }
        return result;
    }

    public static void add(ClientDevice client){
        clientMap.put(client.getEndpoint(), client);
        if(!StringUtils.isEmpty(client.getIbmcId())){
            ibmcClientMap.put(client.getIbmcId(), client);
        }
    }

    public static void delete(String endpoint){
        ClientDevice client = clientMap.get(endpoint);
        if(client != null){
            if(!StringUtils.isEmpty(client.getIbmcId())){
                String ibmcId = client.getIbmcId();
                if(ibmcClientMap.containsKey(ibmcId)){
                    ibmcClientMap.remove(ibmcId);
                }
            }
        }
        clientMap.remove(endpoint);
    }
}