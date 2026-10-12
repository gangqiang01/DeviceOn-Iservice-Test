package org.eclipse.leshan.standalone.webssh.service.impl;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.*;
import org.eclipse.leshan.standalone.servlet.constant.DefaultType;
import org.eclipse.leshan.standalone.webssh.constant.ConstantPool;
import org.eclipse.leshan.standalone.webssh.pojo.SSHConnectInfo;
import org.eclipse.leshan.standalone.webssh.pojo.WebSSHData;
import org.eclipse.leshan.standalone.webssh.service.WebSSHService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sun.rmi.runtime.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.*;


/**
* @Description: WebSSH业务逻辑实现
* @Author: NoCortY
* @Date: 2020/3/8
*/

public class WebSSHServiceImpl implements WebSSHService {
    private static final Logger LOG = LoggerFactory.getLogger(WebSSHServiceImpl.class);
    //存放ssh连接信息的map
    private static Map<String, Object> sshMap = new ConcurrentHashMap<>();
    public static Map<String, String> portMap = new ConcurrentHashMap<>();
    public static Map<String, String> endpointMap = new ConcurrentHashMap<>();
    public static Map<String, String> portCount = new ConcurrentHashMap<>();
    public static Map<String, String> httpPortMap = new ConcurrentHashMap<>();
    public static Map<String, String> httpPortCount = new ConcurrentHashMap<>();
    //file transfer via npc tunnel: device endpoint -> nps proxy port
    public static Map<String, String> filePortMap = new ConcurrentHashMap<>();
    public static Map<String, String> filePortCount = new ConcurrentHashMap<>();
    private String uuid = "";
    Session jsession = null;
    
    //线程池
//    private ExecutorService executorService = Executors.newCachedThreadPool();
    private static ThreadPoolExecutor executorService = new ThreadPoolExecutor(
            50,
            50,
            1,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(100),
            Executors.defaultThreadFactory(),
            new ThreadPoolExecutor.DiscardPolicy());

    @Override
    public void initConnection(org.eclipse.jetty.websocket.api.Session session) {
        JSch jSch = new JSch();
        SSHConnectInfo sshConnectInfo = new SSHConnectInfo();
        sshConnectInfo.setjSch(jSch);
        sshConnectInfo.setWebSocketSession(session);
        uuid = UUID.randomUUID().toString();
        //将这个ssh连接信息放入map中
        sshMap.put(uuid, sshConnectInfo);
    }


    @Override
    public void recvHandle(String buffer, final org.eclipse.jetty.websocket.api.Session session) {
        ObjectMapper objectMapper = new ObjectMapper();
        WebSSHData webSSHData = null;
        try {
            webSSHData = objectMapper.readValue(buffer, WebSSHData.class);
        } catch (IOException e) {
            LOG.error("Json转换异常");
            LOG.error("异常信息:{}", e.getMessage());
            return;
        }
        String userId = uuid;
        if (ConstantPool.WEBSSH_OPERATE_CONNECT.equals(webSSHData.getOperate())) {
            //找到刚才存储的ssh连接对象
            final SSHConnectInfo sshConnectInfo = (SSHConnectInfo) sshMap.get(userId);
            //启动线程异步处理
            final WebSSHData finalWebSSHData = webSSHData;
            executorService.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        connectToSSH(sshConnectInfo, finalWebSSHData, session);
                    } catch (JSchException e){
                        LOG.error("webssh连接异常");
                        LOG.error("Web ssh connect error:{}", e.getMessage());
                        try{
                            sendMessage(session, e.getMessage());
                            Thread.sleep(3000);
                        }catch (Exception ex){
                            ex.printStackTrace();
                        }

                        close(session);
                    }catch (IOException e) {
                        LOG.error("Web ssh send msg error:{}", e.getMessage());
                        close(session);
                    }
                }
            });
        } else if (ConstantPool.WEBSSH_OPERATE_COMMAND.equals(webSSHData.getOperate())) {
            String command = webSSHData.getCommand();
            SSHConnectInfo sshConnectInfo = (SSHConnectInfo) sshMap.get(userId);
            if (sshConnectInfo != null) {
                try {
                    transToSSH(sshConnectInfo.getChannel(), command);
                } catch (IOException e) {
                    LOG.error("webssh连接异常");
                    LOG.error("异常信息:{}", e.getMessage());
                    close(session);
                }
            }
        } else {
            LOG.error("不支持的操作");
            close(session);
        }
    }

    @Override
    public void sendMessage(org.eclipse.jetty.websocket.api.Session session, String  msg) throws IOException {
        session.getRemote().sendString(msg);
    }

    @Override
    public void close(org.eclipse.jetty.websocket.api.Session session) {
        String userId = uuid;
        if(endpointMap.containsKey(uuid)){
            String endpoint = endpointMap.get(uuid);
            portMap.remove(endpoint);
            portCount.remove(endpoint);
        }
        SSHConnectInfo sshConnectInfo = (SSHConnectInfo) sshMap.get(userId);
        if (sshConnectInfo != null) {
            //断开连接
            if (sshConnectInfo.getChannel() != null) {
                sshConnectInfo.getChannel().disconnect();
                sshConnectInfo.getWebSocketSession().close();
            }
            //map中移除
            sshMap.remove(userId);
        }
        session.close();
    }


    private void connectToSSH(SSHConnectInfo sshConnectInfo, WebSSHData webSSHData, org.eclipse.jetty.websocket.api.Session webSocketSession) throws JSchException, IOException {
        String host = DefaultType.NOVNC_INNER_SERVER_HOST;
        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        String endpoint = webSSHData.getEndpoint();
        int port = Integer.valueOf(WebSSHServiceImpl.portMap.get(endpoint));
        LOG.info("ip:"+host+"##port:"+port+"##username:"+webSSHData.getUsername()+"#pwd:"+webSSHData.getPassword());
        //获取jsch的会话
        jsession = sshConnectInfo.getjSch().getSession(webSSHData.getUsername(), host, port);
        jsession.setConfig(config);
        //设置密码
        jsession.setPassword(webSSHData.getPassword());

        jsession.connect(8000);

        ChannelShell channel = (ChannelShell)jsession.openChannel("shell");
        channel.setPty(true);
        channel.setPtySize(10000000, 24, 10000, 1000);
        channel.connect(8000);

        sshConnectInfo.setChannel(channel);

        transToSSH(channel, "\r");

        InputStream inputStream = channel.getInputStream();
        endpointMap.put(uuid, endpoint);
        try {
            //循环读取
            byte[] buffer = new byte[1024];
            int i = 0;
            while ((i = inputStream.read(buffer)) != -1) {
                sendMessage(webSocketSession, new String(Arrays.copyOfRange(buffer, 0, i)));
                System.gc();
            }
        } finally {
            LOG.info("disconnect ssh");
            jsession.disconnect();
            channel.disconnect();
            if (inputStream != null) {
                inputStream.close();
            }
        }

    }


    private void transToSSH(Channel channel, String command) throws IOException {
        if (channel != null) {
            OutputStream outputStream = channel.getOutputStream();
            outputStream.write(command.getBytes());
            outputStream.flush();
        }
    }
}
