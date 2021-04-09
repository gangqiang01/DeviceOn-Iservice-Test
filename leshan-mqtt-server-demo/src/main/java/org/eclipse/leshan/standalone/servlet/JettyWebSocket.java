package org.eclipse.leshan.standalone.servlet;

import leshan.server.mqtt.impl.AutoReportResource;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketAdapter;
import org.eclipse.leshan.standalone.utils.WebsocketRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @date ：Created in 2/8/21 2:49 PM
 * @description：jetty websocket
 */
public class JettyWebSocket extends WebSocketAdapter {
    private static final Logger LOG = LoggerFactory.getLogger(JettyWebSocket.class);
    private WebsocketRegistry websocketRegistry = AutoReportResource.getWebsocketRegistry();
    public Session session;

    @Override
    public void onWebSocketConnect(Session session)
    {
        this.session = session;
        websocketRegistry.addListener(this);
        System.out.println("connect count:" + websocketRegistry.getListenerCount());
        websocketRegistry.reportSingleData("", "", "", "", "", 0, session);
    }

    @Override
    public void onWebSocketText(String message)
    {
        if(message.equals("overview")){
            websocketRegistry.reportSingleData("", "", "", "", "", 0, session);
        }

    }

    @Override
    public void onWebSocketClose(int statusCode, String reason)
    {
        websocketRegistry.removeListener(this);
        LOG.error("disconnect count:" + websocketRegistry.getListenerCount()+"statusCode:"+statusCode+"##reason:"+reason);
    }

    @Override
    public void onWebSocketError(Throwable cause)
    {
        cause.printStackTrace();
        LOG.error("websocket connect error:"+cause.getMessage());
    }


}
