package org.eclipse.leshan.standalone.webssh.service;

import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;

public interface WebSSHService {

    public void initConnection(Session session);


    public void recvHandle(String buffer, Session session);


    public void sendMessage(Session session, String msg) throws IOException;


    public void close(Session session);
}
