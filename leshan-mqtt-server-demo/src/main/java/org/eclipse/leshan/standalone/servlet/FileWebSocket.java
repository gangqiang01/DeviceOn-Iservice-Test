package org.eclipse.leshan.standalone.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.jetty.io.ArrayByteBufferPool;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketAdapter;
import org.eclipse.jetty.websocket.client.WebSocketClient;
import org.eclipse.leshan.standalone.servlet.constant.DefaultType;
import org.eclipse.leshan.standalone.webssh.constant.ConstantPool;
import org.eclipse.leshan.standalone.webssh.pojo.FileConnectData;
import org.eclipse.leshan.standalone.webssh.service.impl.WebSSHServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * @description：文件上传websocket桥接 (浏览器面向端)
 *               浏览器 --ws--> FileWebSocket --ws client--> apphub-nat:<port> --nps--> npc --> 设备文件WS
 *               首条消息: {"operate":"connect","endpoint":"<ep>","path":"/ws/file"}
 *               之后: 二进制帧为文件分块透传, 文本帧透传
 *               任一侧断开主动断开另一侧
 */
public class FileWebSocket extends WebSocketAdapter {
    private static final Logger LOG = LoggerFactory.getLogger(FileWebSocket.class);

    private static final ExecutorService connectPool = Executors.newCachedThreadPool();

    //共享Jetty WebSocketClient (懒加载, 进程级单例)
    private static volatile WebSocketClient wsClient;
    private static volatile boolean wsClientStarted = false;

    private Session browserSession;
    private Session deviceSession;
    private final FileWebSocketClient deviceClient = new FileWebSocketClient(this);
    private volatile boolean deviceConnected = false;
    private String endpoint = "";

    @Override
    public void onWebSocketConnect(Session session) {
        this.browserSession = session;
        LOG.info("file websocket browser connected: " + session.getRemoteAddress());
    }

    @Override
    public void onWebSocketText(String message) {
        if (browserSession == null || !browserSession.isOpen()) {
            return;
        }
        if (!deviceConnected) {
            //首条消息: 解析连接请求
            handleConnect(message);
            return;
        }
        //透传文本帧到设备
        try {
            if (deviceSession != null && deviceSession.isOpen()) {
                deviceSession.getRemote().sendString(message);
            }
        } catch (Exception e) {
            LOG.error("relay text to device error: {}", e.getMessage());
            closeDevice();
        }
    }

    @Override
    public void onWebSocketBinary(byte[] payload, int offset, int len) {
        if (!deviceConnected || deviceSession == null || !deviceSession.isOpen()) {
            LOG.warn("binary frame received but device not connected, drop {} bytes", len);
            return;
        }
        try {
            //透传二进制帧(文件分块)到设备
            deviceSession.getRemote().sendBytes(ByteBuffer.wrap(payload, offset, len));
        } catch (Exception e) {
            LOG.error("relay binary to device error: {}", e.getMessage());
            closeDevice();
        }
    }

    @Override
    public void onWebSocketClose(int statusCode, String reason) {
        LOG.info("file websocket browser closed statusCode:" + statusCode + "#reason:" + reason);
        closeDevice();
    }

    @Override
    public void onWebSocketError(Throwable cause) {
        LOG.error("file websocket browser error: " + cause.getMessage());
        closeDevice();
    }

    /**
     * 解析首条连接消息并异步连接设备端WS(nps端口)
     */
    private void handleConnect(String message) {
        LOG.info("handle connect message: " + message);
        ObjectMapper mapper = new ObjectMapper();
        FileConnectData data;
        try {
            data = mapper.readValue(message, FileConnectData.class);
        } catch (Exception e) {
            LOG.error("parse connect message error: {}", e.getMessage());
            sendToBrowser("{\"status\":\"error\",\"msg\":\"bad connect message\"}");
            closeBrowser();
            return;
        }
        if (!ConstantPool.WEBFILE_OPERATE_CONNECT.equals(data.getOperate())) {
            sendToBrowser("{\"status\":\"error\",\"msg\":\"invalid operate\"}");
            closeBrowser();
            return;
        }
        endpoint = data.getEndpoint();
        String path = data.getPath();
        if (path == null || path.trim().isEmpty()) {
            path = "/";
        }
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        final String port = WebSSHServiceImpl.filePortMap.get(endpoint);
        if (port == null || port.isEmpty()) {
            sendToBrowser("{\"status\":\"error\",\"msg\":\"no npc tunnel for endpoint " + endpoint + "\",\"endpoint\":\"" + endpoint + "\"}");
            closeBrowser();
            return;
        }
        final String fPath = path;
        connectPool.execute(new Runnable() {
            @Override
            public void run() {
                connectDevice(port, fPath);
            }
        });
    }

    private void connectDevice(String port, String path) {
        try {
            ensureWsClient();
            String url = "ws://" + DefaultType.NOVNC_INNER_SERVER_HOST + ":" + port + path;
            LOG.info("file websocket connect device: " + url + " endpoint:" + endpoint);
            Future<Session> future = wsClient.connect(deviceClient, new URI(url));
            Session session = future.get(8, TimeUnit.SECONDS);
            if (session == null || !session.isOpen()) {
                sendToBrowser("{\"status\":\"error\",\"msg\":\"connect device failed\"}");
                closeBrowser();
                return;
            }
            this.deviceSession = session;
            this.deviceConnected = true;
            sendToBrowser("{\"status\":\"connected\",\"endpoint\":\"" + endpoint + "\"}");
        } catch (Exception e) {
            LOG.error("connect device ws error: {}", e.getMessage());
            sendToBrowser("{\"status\":\"error\",\"msg\":\"" + e.getMessage() + "\"}");
            closeBrowser();
        }
    }

    private static synchronized void ensureWsClient() throws Exception {
        if (!wsClientStarted) {
            // 使用堆内(heap)缓冲池 ArrayByteBufferPool: 本 client 是进程级单例, 默认的
            // MappedByteBufferPool 是 direct 池, 缓冲按大小分桶缓存且进程内永不释放,
            // 多次文件上传后累积耗尽 MaxDirectMemorySize, 抛 OutOfMemoryError: Direct buffer memory.
            // 堆内池只占用受 -Xmx 管理的普通堆, GC 可正常回收.
            wsClient = new WebSocketClient(new ArrayByteBufferPool());
            // maxXxxMessageSize 是单条消息硬上限(超限 statusCode:1009), 保持 200M;
            // maxXxxMessageBufferSize 是每次 I/O 的实际缓冲, 必须保持小值(Jetty默认64K),
            // 大消息由 Jetty 自动拆成多个小缓冲, 否则会缓存大量大缓冲导致内存只增不减.
            wsClient.getPolicy().setMaxTextMessageSize(200 * 1024 * 1024);
            wsClient.getPolicy().setMaxTextMessageBufferSize(64 * 1024);
            wsClient.getPolicy().setMaxBinaryMessageSize(200 * 1024 * 1024);
            wsClient.getPolicy().setMaxBinaryMessageBufferSize(64 * 1024);
            wsClient.start();
            wsClientStarted = true;
        }
    }

    //----------- 供设备端 adapter 回调 -----------
    void forwardToBrowser(String text) {
        try {
            if (browserSession != null && browserSession.isOpen()) {
                browserSession.getRemote().sendString(text);
            }
        } catch (Exception e) {
            LOG.error("forward text to browser error: {}", e.getMessage());
            closeBrowser();
        }
    }

    void forwardToBrowser(byte[] data) {
        try {
            if (browserSession != null && browserSession.isOpen()) {
                browserSession.getRemote().sendBytes(ByteBuffer.wrap(data));
            }
        } catch (Exception e) {
            LOG.error("forward binary to browser error: {}", e.getMessage());
            closeBrowser();
        }
    }

    void onDeviceClosed() {
        if (deviceConnected) {
            deviceConnected = false;
        }
        closeBrowser();
    }

    //----------- 关闭逻辑 -----------
    private void closeDevice() {
        if (!deviceConnected) {
            return;
        }
        deviceConnected = false;
        try {
            if (deviceSession != null && deviceSession.isOpen()) {
                deviceSession.close();
            }
        } catch (Exception e) {
            LOG.error("close device session error: {}", e.getMessage());
        }
    }

    private void closeBrowser() {
        try {
            if (browserSession != null && browserSession.isOpen()) {
                browserSession.close();
            }
        } catch (Exception e) {
            LOG.error("close browser session error: {}", e.getMessage());
        }
    }

    private void sendToBrowser(String msg) {
        try {
            if (browserSession != null && browserSession.isOpen()) {
                browserSession.getRemote().sendString(msg);
            }
        } catch (Exception e) {
            LOG.error("send to browser error: {}", e.getMessage());
        }
    }
}
