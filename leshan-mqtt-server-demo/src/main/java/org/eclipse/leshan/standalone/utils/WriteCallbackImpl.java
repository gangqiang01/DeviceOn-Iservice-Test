package org.eclipse.leshan.standalone.utils;

import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WriteCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * @date ：Created in 4/12/21 11:35 AM
 * @description：websocket write msg
 */
public class WriteCallbackImpl implements WriteCallback {
    private String data = "";
    private Session session;
    private static final Logger LOG = LoggerFactory.getLogger(WriteCallbackImpl.class);
    public WriteCallbackImpl(Session session, String data){
        this.session = session;
        this.data = data;
    }
    @Override
    public void writeFailed(Throwable x) {
        x.printStackTrace();
        LOG.error("websocket send msg error:"+x.getMessage());
        try{
            session.getRemote().sendString(data);
        }catch (IOException e){
            x.printStackTrace();
            LOG.error("send msg error:"+e.getMessage());
        }
    }

    @Override
    public void writeSuccess() {
//        LOG.info("websocket send msg success");
    }
}
