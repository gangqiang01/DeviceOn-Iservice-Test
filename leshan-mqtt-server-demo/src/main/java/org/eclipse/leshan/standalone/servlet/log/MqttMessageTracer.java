package org.eclipse.leshan.standalone.servlet.log;

import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.client.ClientRegistry;

import java.net.InetAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MqttMessageTracer {

    static private final Map<String, MqttMessageListener> listeners = new ConcurrentHashMap<>();
    public MqttMessageTracer() {}

    static public void addListener(String endpoint, MqttMessageListener listener) {
        listeners.put(endpoint, listener);
    }

    static public void removeListener(String endpoint) {
        listeners.remove(endpoint);
    }

    static public void trace(String endpoint, String message){
        for(Map.Entry<String, MqttMessageListener> entry: listeners.entrySet()){
            MqttMessageListener listenr = (MqttMessageListener) entry.getValue();
            listenr.trace(message);
        }
    }

}
