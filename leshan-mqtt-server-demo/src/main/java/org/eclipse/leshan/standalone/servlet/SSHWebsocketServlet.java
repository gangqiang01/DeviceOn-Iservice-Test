package org.eclipse.leshan.standalone.servlet;



import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @date ：Created in 2/8/21 2:20 PM
 * @description：websocket servlet
 */
public class SSHWebsocketServlet extends WebSocketServlet {
    private static final Logger LOG = LoggerFactory.getLogger(SSHWebsocketServlet.class);

    @Override
    public void configure(WebSocketServletFactory factory)
    {
        factory.getPolicy().setIdleTimeout(3*1000*60);
        factory.getPolicy().setMaxTextMessageBufferSize(30*1024*1024);
        factory.getPolicy().setMaxBinaryMessageBufferSize(30*1024*1024);
        factory.register(SSHWebSocket.class);
    }
}
