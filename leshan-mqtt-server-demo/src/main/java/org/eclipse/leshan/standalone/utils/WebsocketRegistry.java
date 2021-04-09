package org.eclipse.leshan.standalone.utils;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import org.eclipse.jetty.websocket.api.Session;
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
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        Long onlinecount = clientDeviceBean.getOnlineClientDeviceCount();
        Long totalcount = clientDeviceBean.getClientDeviceCount();
        Long warningcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(2);
        Long errorcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(1);
        Long normalcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(0);
        String num = onlinecount+"/"+(totalcount-onlinecount)+"/"+warningcount+"/"+errorcount+"/"+normalcount;
        String data = new StringBuffer("{\"ep\":\"").append(endpoint)
                .append("\",\"devname\":\"").append(devname)
                .append("\",\"appname\":\"").append(appName)
                .append("\",\"id\":\"").append(funcId)
                .append("\",\"content\":\"").append(content)
                .append("\",\"level\":\"").append(type)
                .append("\",\"num\":\"").append(num)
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

    public void reportSingleData(String endpoint, String devname, String appName, String funcId, String content, int type, Session session){
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        Long onlinecount = clientDeviceBean.getOnlineClientDeviceCount();
        Long totalcount = clientDeviceBean.getClientDeviceCount();
        Long warningcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(2);
        Long errorcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(1);
        Long normalcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(0);
        String num = onlinecount+"/"+(totalcount-onlinecount)+"/"+warningcount+"/"+errorcount+"/"+normalcount;
        String data = new StringBuffer("{\"ep\":\"").append(endpoint)
                .append("\",\"devname\":\"").append(devname)
                .append("\",\"appname\":\"").append(appName)
                .append("\",\"id\":\"").append(funcId)
                .append("\",\"content\":\"").append(content)
                .append("\",\"level\":\"").append(type)
                .append("\",\"num\":\"").append(num)
                .append("\"}").toString();
        try {
            session.getRemote().sendString(data);
        } catch (IOException e) {
            e.printStackTrace();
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
