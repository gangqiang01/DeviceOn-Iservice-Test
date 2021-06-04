package org.eclipse.leshan.standalone.webssh.pojo;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.JSch;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.common.WebSocketSession;

/**
* @Description: ssh连接信息
* @Author: NoCortY
* @Date: 2020/3/8
*/
public class SSHConnectInfo {
    private Session webSocketSession;
    private JSch jSch;
    private Channel channel;


    public Session getWebSocketSession() {
        return webSocketSession;
    }

    public void setWebSocketSession(Session webSocketSession) {
        this.webSocketSession = webSocketSession;
    }

    public JSch getjSch() {
        return jSch;
    }

    public void setjSch(JSch jSch) {
        this.jSch = jSch;
    }

    public Channel getChannel() {
        return channel;
    }

    public void setChannel(Channel channel) {
        this.channel = channel;
    }
}
