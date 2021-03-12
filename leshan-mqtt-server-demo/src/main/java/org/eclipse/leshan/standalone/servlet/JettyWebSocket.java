package org.eclipse.leshan.standalone.servlet;

import leshan.server.mqtt.impl.AutoReportResource;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketAdapter;
import org.eclipse.leshan.standalone.utils.WebsocketRegistry;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * @date ：Created in 2/8/21 2:49 PM
 * @description：jetty websocket
 */
public class JettyWebSocket extends WebSocketAdapter {

//    private static CopyOnWriteArraySet<JettyWebSocket> webSocketSet = new CopyOnWriteArraySet<JettyWebSocket>();
    private WebsocketRegistry websocketRegistry = AutoReportResource.getWebsocketRegistry();
    public Session session;

    @Override
    public void onWebSocketConnect(Session session)
    {
        this.session = session;
        websocketRegistry.addListener(this);
        System.out.println("connect count:" + websocketRegistry.getListenerCount());
        websocketRegistry.reportData("", "", "", "", "", 0);
    }

    @Override
    public void onWebSocketText(String message)
    {
        if(message.equals("overview")){
            websocketRegistry.reportData("", "", "", "", "", 0);
        }
//        System.out.println("message:" + message);
//        try {
//            System.out.println(this.session.getUpgradeRequest().getRequestURI());
//            System.out.println(this.session.getUpgradeRequest().getParameterMap());
//            this.session.getRemote().sendString("hello client");
//        }catch (IOException e){
//            e.printStackTrace();
//        }

    }

    @Override
    public void onWebSocketClose(int statusCode, String reason)
    {
        websocketRegistry.removeListener(this);
        System.out.println("connect count:" + websocketRegistry.getListenerCount());
    }

    @Override
    public void onWebSocketError(Throwable cause)
    {

        System.out.println(cause.getMessage());
    }


}
