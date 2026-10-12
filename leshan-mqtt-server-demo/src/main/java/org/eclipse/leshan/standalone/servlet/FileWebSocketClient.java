package org.eclipse.leshan.standalone.servlet;

import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * @description：设备端websocket client adapter (Jetty WebSocketClient 端)
 *               连接到 nps:port 经nps->npc隧道到达设备文件WS.
 *               收到设备端数据后转发给浏览器侧 FileWebSocket.
 *               设备端断开时主动断开浏览器侧.
 */
public class FileWebSocketClient extends WebSocketAdapter {
    private static final Logger LOG = LoggerFactory.getLogger(FileWebSocketClient.class);

    private final FileWebSocket parent;

    public FileWebSocketClient(FileWebSocket parent) {
        this.parent = parent;
    }

    @Override
    public void onWebSocketConnect(Session session) {
        super.onWebSocketConnect(session);
        LOG.info("file websocket device client connected: " + session.getRemoteAddress());
    }

    @Override
    public void onWebSocketText(String message) {
        parent.forwardToBrowser(message);
    }

    @Override
    public void onWebSocketBinary(byte[] payload, int offset, int len) {
        parent.forwardToBrowser(Arrays.copyOfRange(payload, offset, offset + len));
    }

    @Override
    public void onWebSocketClose(int statusCode, String reason) {
        LOG.info("file websocket device client closed statusCode:" + statusCode + "#reason:" + reason);
        parent.onDeviceClosed();
    }

    @Override
    public void onWebSocketError(Throwable cause) {
        LOG.error("file websocket device client error: " + cause.getMessage());
        parent.onDeviceClosed();
    }
}
