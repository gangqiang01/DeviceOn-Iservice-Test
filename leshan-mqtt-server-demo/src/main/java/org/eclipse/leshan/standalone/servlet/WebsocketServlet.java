package org.eclipse.leshan.standalone.servlet;



import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;

/**
 * @date ：Created in 2/8/21 2:20 PM
 * @description：websocket servlet
 */
public class WebsocketServlet extends WebSocketServlet {


    @Override
    public void configure(WebSocketServletFactory factory)
    {
        factory.getPolicy().setIdleTimeout(3*1000*60);

        factory.register(JettyWebSocket.class);
    }
}
