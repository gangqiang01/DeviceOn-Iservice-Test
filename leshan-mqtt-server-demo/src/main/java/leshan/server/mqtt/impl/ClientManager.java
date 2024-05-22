package leshan.server.mqtt.impl;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import org.eclipse.leshan.server.client.Client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientManager{
    private static Map<String, ClientDevice> clientMap = new ConcurrentHashMap<>();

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

    public static void add(ClientDevice client){
        clientMap.put(client.getEndpoint(), client);
    }

    public static void delete(String endpoint){
        clientMap.remove(endpoint);
    }
}