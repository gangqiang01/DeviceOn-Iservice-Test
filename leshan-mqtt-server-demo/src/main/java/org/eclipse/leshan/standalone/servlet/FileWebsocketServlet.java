package org.eclipse.leshan.standalone.servlet;

import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @description：文件上传websocket servlet
 *               浏览器连接 /api/file/* 后由 FileWebSocket 桥接到设备端WS(nps->npc隧道)
 */
public class FileWebsocketServlet extends WebSocketServlet {
    private static final Logger LOG = LoggerFactory.getLogger(FileWebsocketServlet.class);

    @Override
    public void configure(WebSocketServletFactory factory)
    {
        factory.getPolicy().setIdleTimeout(10*1000*60);
        factory.getPolicy().setMaxTextMessageBufferSize(1024*1024);
        factory.getPolicy().setMaxBinaryMessageBufferSize(30*1024*1024);
        factory.register(FileWebSocket.class);
    }
}
