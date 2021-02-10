package org.eclipse.leshan.standalone.utils;

import org.eclipse.leshan.standalone.servlet.JettyWebSocket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @date ：Created in 2/9/21 4:45 PM
 * @description：websocket registry
 */
public class WebsocketRegistry {
    private static final Logger LOG = LoggerFactory.getLogger(WebsocketRegistry.class);
    private final List<JettyWebSocket> listeners = new CopyOnWriteArrayList<>();
    public void reportData(String endpoint, String devname, String appName, String funcId, String content, int type){
        String data = new StringBuffer("{\"ep\":\"").append(endpoint)
                .append("\",\"devname\":\"").append(devname)
                .append("\",\"appname\":\"").append(appName)
                .append("\",\"id\":\"").append(funcId)
                .append("\",\"content\":\"").append(content)
                .append("\",\"level\":\"").append(type)
                .append("\"}").toString();
        LOG.info("listener size:"+listeners.size());
        for(JettyWebSocket item: listeners){
            LOG.info("websocketRegistry data:"+data);
            try {
                item.session.getRemote().sendString(data);
            } catch (IOException e) {
                e.printStackTrace();
                continue;
            }
        }
    }

    public void addListener(JettyWebSocket listener) {
        listeners.add(listener);
        LOG.info("add listener:"+listeners.size());
    }

    public void removeListener(JettyWebSocket listener) {
        listeners.remove(listener);
        LOG.info("remove listener:"+listeners.size());
    }

    public int getListenerCount(){
        return listeners.size();
    }
}
