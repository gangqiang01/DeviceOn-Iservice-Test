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
        // maxTextMessageSize 是接收硬上限(Jetty默认65536, 超过即 statusCode:1009 关闭).
        // 200*1024*1024 = 209715200, 远小于 int 上限 Integer.MAX_VALUE, 不会溢出.
        // 限制单条消息上限为 200M, 兼顾大文件分块与堆内存(Java8 文本帧峰值约占 5~8 倍). BufferSize 同理.
        factory.getPolicy().setMaxTextMessageSize(200 * 1024 * 1024);
        factory.getPolicy().setMaxTextMessageBufferSize(200 * 1024 * 1024);
        factory.getPolicy().setMaxBinaryMessageSize(200 * 1024 * 1024);
        factory.getPolicy().setMaxBinaryMessageBufferSize(200 * 1024 * 1024);
        factory.register(FileWebSocket.class);
    }
}
