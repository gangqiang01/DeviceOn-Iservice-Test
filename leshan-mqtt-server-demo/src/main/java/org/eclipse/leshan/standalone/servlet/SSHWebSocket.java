package org.eclipse.leshan.standalone.servlet;

import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketAdapter;

import org.eclipse.leshan.standalone.webssh.service.WebSSHService;
import org.eclipse.leshan.standalone.webssh.service.impl.WebSSHServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @date ：Created in 2/8/21 2:49 PM
 * @description：jetty websocket
 */
public class SSHWebSocket extends WebSocketAdapter {
    private static final Logger LOG = LoggerFactory.getLogger(SSHWebSocket.class);
    public Session session;
    private WebSSHService webSSHService = new WebSSHServiceImpl();

    @Override
    public void onWebSocketConnect(Session session)
    {
        this.session = session;
//        LOG.info(session.getLocalAddress()+"##"+session.getRemoteAddress());
        webSSHService.initConnection(session);
    }

    @Override
    public void onWebSocketText(String message)
    {
//        LOG.info("msg:"+message);
        webSSHService.recvHandle( message, session);
    }

    @Override
    public void onWebSocketClose(int statusCode, String reason)
    {
        LOG.error("webssh connect close statusCode:"+statusCode+"#reason:"+reason);
        webSSHService.close(session);
    }

    @Override
    public void onWebSocketError(Throwable cause)
    {
        cause.printStackTrace();
        LOG.error("webssh connect error:"+cause.getMessage());
    }


}
