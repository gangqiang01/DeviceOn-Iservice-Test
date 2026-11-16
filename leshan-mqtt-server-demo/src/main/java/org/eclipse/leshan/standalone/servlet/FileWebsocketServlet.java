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
        // maxXxxMessageSize 是接收硬上限(超过即 statusCode:1009 关闭), 保持 200M.
        // 注意: maxXxxMessageBufferSize 是 Jetty 每次 I/O 实际分配的缓冲区大小, 不能设成 200M!
        // Jetty 的 MappedByteBufferPool 会把 direct buffer 按大小分桶缓存且进程内不释放,
        // 缓冲设成 200M 会导致多次上传后堆外内存只增不减, 最终 OOM: Direct buffer memory.
        // 大消息会自动拆成多个 64K 缓冲处理, 不影响消息上限.
        factory.getPolicy().setMaxTextMessageSize(200 * 1024 * 1024);
        factory.getPolicy().setMaxTextMessageBufferSize(64 * 1024);
        factory.getPolicy().setMaxBinaryMessageSize(200 * 1024 * 1024);
        factory.getPolicy().setMaxBinaryMessageBufferSize(64 * 1024);
        factory.register(FileWebSocket.class);
    }
}
