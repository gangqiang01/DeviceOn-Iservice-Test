/*
 * Copyright (c) 2013, Sierra Wireless
 *
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *
 *     * Redistributions of source code must retain the above copyright notice,
 *       this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above copyright notice,
 *       this list of conditions and the following disclaimer in the documentation
 *       and/or other materials provided with the distribution.
 *     * Neither the name of {{ project }} nor the names of its contributors
 *       may be used to endorse or promote products derived from this software
 *       without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package leshan.standalone;

import java.io.*;
import java.net.InetSocketAddress;
import java.util.Properties;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.server.*;
import org.eclipse.jetty.util.thread.QueuedThreadPool;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.webapp.WebAppContext;
import org.eclipse.leshan.standalone.deviceonChannel.AMQPServer;
import org.eclipse.leshan.standalone.grpcImpl.GrpcServer;
import org.eclipse.leshan.standalone.servlet.*;
import org.eclipse.leshan.standalone.truelicense.VerifyLicense;
import org.eclipse.leshan.standalone.utils.SystemUtil;
import org.eclipse.leshan.standalone.utils.VerifyEnsaasLicense;
import org.eclipse.leshan.standalone.utils.VerifyWpLicense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import leshan.server.mqtt.LeshanServer;

import org.apache.commons.codec.digest.DigestUtils;


import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;

import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.IUserBean;

public class LeshanStandalone {

    private static final Logger LOG = LoggerFactory.getLogger(LeshanStandalone.class);
    private static final String ENVIRONMENT = "MQTT";
    public static String DEFAULTGROUP = "default";
    public static String PORT = "18080";
/*    
    private static final String enpointID = "10";
    private static final String applicationID = "LeshanServer";
*/    
    private Server server;
	//jinxin modify 	
	//private LwM2mServer lwServer;
    private LeshanServer lwServer;
    public static String appType = System.getProperty("user.dir") + "/androidDM";
    

    public void startCOAPServer() {
        /* jiinxin mask it for only support mqtt
    	 // use those ENV variables for specifying the interface to be bound for coap and coaps
        String iface = System.getenv("COAPIFACE");
        String ifaces = System.getenv("COAPSIFACE");

        // LWM2M server
        if (iface == null || iface.isEmpty() || ifaces == null || ifaces.isEmpty()) {
            lwServer = new leshan.server.californium.LeshanServer();
        } else {
            String[] add = iface.split(":");
            String[] adds = ifaces.split(":");
            // user specified the iface to be bound
            lwServer = new leshan.server.californium.LeshanServer(new InetSocketAddress(add[0], Integer.parseInt(add[1])), new InetSocketAddress(
                    adds[0], Integer.parseInt(adds[1])));
        }
        lwServer.start();
        */
    }
    
    public void startMQTTServer() {
    	Properties properties = new Properties();
		String serverId = "56781";
		String applicationID = "ei-server";
		InetSocketAddress mqttBrokerAddress = new InetSocketAddress("localhost", 1883);
        FileInputStream in = null;
        String username = "admin";
        String passwd = "admin";
    	try {
            in = new FileInputStream("server.conf");
            //properties.load(Thread.currentThread().getContextClassLoader().getResourceAsStream("server.conf"));
			properties.load(in);
            serverId = properties.getProperty("SERVER_ID").trim();
			applicationID = properties.getProperty("SERVER_APPLICATIONID").trim();
			username = properties.getProperty("SERVER_USERNAME").trim();
			passwd = properties.getProperty("SERVER_PASSWORD").trim();
		} catch (IOException e) {
            e.printStackTrace();
		} finally {
            try {
                if(null != in) {
                    in.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // init db
        initDB(username, passwd);
    	//verify wp license
//        VerifyEnsaasLicense verifyEnsaasLicense = new VerifyEnsaasLicense();
//    	boolean res = verifyEnsaasLicense.verifyWithActiveInfo();
//    	if(res == false){
//    	    LOG.info("authcode verify fail!");
//    	    //verify local license
//            boolean ret = false;
//            File file = new File(VerifyLicense.licPath);
//            if(file.exists()) {
//                ret = verifyLicense();
//                if (ret == false) {
//                    LOG.error("file license verify fail!");
//                } else {
//                    LOG.info("file license verify success!");
//                }
//            } else {
//                LOG.error("no license found!");
//            }
//        }else{
//    	    verifyEnsaasLicense.timerVerifyLicense();
//            LOG.error("authcode verify success!");
//        }
    	lwServer = new LeshanServer(serverId, applicationID);
    	lwServer.start();
    	lwServer.scheduleDeploy();
    	lwServer.scheduleInstallApk();
    	lwServer.scheduleWorkorder();
    	lwServer.scheduleExec();
    	lwServer.scheduleDeployFile();
    	lwServer.scheduleSolutionApp();
    	//device on
        lwServer.schedulePluginsSetup();
        lwServer.scheduleProfile();
    }
    public void initDB(String username, String passwd){

        IUserBean userBean = new UserBean();
        User user;
        IDeviceGroupBean groupBean = new DeviceGroupBean();
        DeviceGroup group;
        long defaultGid = 1;
        String defName = username;
        String defPasswd = passwd;
        String encodePwd = DigestUtils.md5Hex(defPasswd);

        user = userBean.getUserByUserName(defName);
        if(user != null) {
            if(groupBean.getDeviceGroupByName(DEFAULTGROUP)== null){
                group = new DeviceGroup(DEFAULTGROUP);
                group.setType("mix");
                group.setDescription("default group in server");
                group.setUser(user);
                groupBean.insertDeviceGroup(group);
            }else{
                LOG.info("initDB do nothing");
            }
            return;
        }
        // add default user and devicegroup
        user = new User(defName, encodePwd);
        user.setRole(0);
        user.setIsvpn(0);
        user.setIsShow(0);
        group = new DeviceGroup(DEFAULTGROUP);
        group.setType("mix");
        group.setDescription("default group in server");
        group.setUser(user);
        user.getGroups().add(group);
        userBean.insertUser(user);
        groupBean.insertDeviceGroup(group);
        LOG.info("initDB Finished");
    }
    public void printfVersion(){
        String strAll = versionInformation();
        String gitCommitId = null;
        String gitBuildTime = null;
        String gitBuildVersion = null;
        JSONObject  jsonObj = JSONObject.fromObject(strAll);
        gitBuildTime = jsonObj.getString("git.build.time");
        gitCommitId = jsonObj.getString("git.commit.id");
        gitBuildVersion = jsonObj.getString("git.build.version");
//        LOG.info("build time: " + gitBuildTime);
//        LOG.info("commit id: " + gitCommitId);
//        LOG.info("build version: " + gitBuildVersion);

    }
    private String versionInformation() {
        return readGitProperties();
    }
    private String readGitProperties() {
        ClassLoader classLoader = getClass().getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream("git.properties");
        try {
            return readFromInputStream(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
            return "Version information could not be retrieved";
        }
    }
    private String readFromInputStream(InputStream inputStream)
            throws IOException {
        StringBuilder resultStringBuilder = new StringBuilder();
        try (BufferedReader br
                     = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = br.readLine()) != null) {
                resultStringBuilder.append(line).append("\n");
            }
        }
        return resultStringBuilder.toString();
    }
//    verify local license
    private boolean verifyLicense(){
        boolean ret = false;
        VerifyLicense vLicense = new VerifyLicense();
        vLicense.setParam("param.properties");
        ret = vLicense.verify();
        return ret;
    }

    //verify wp license
    private boolean verifyLicense(String uname){
        UserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(uname);
        String authCode = user.getAuthcode();
        String licenseKey = user.getLicenseKey();
//        LOG.info(String.format("authCode=%s", authCode));
        if(authCode == null || authCode.equals("")
                || licenseKey == null||licenseKey.equals("")){
            return false;
        }
        VerifyWpLicense verifyWpLicense = new VerifyWpLicense(licenseKey, authCode);
        Boolean ret = verifyWpLicense.verify();
        return ret;
    }

    /*
     * Based on the enviroment setting start MQTT or COAP binding
     */
    public void start() {

    	String env = System.getenv("ENVIRONMENT");
        String versionInfo = null;
    	if(env == null || env.equals("")) {
    		env = ENVIRONMENT;
    	}

    	printfVersion();

        startAMQPServer();
        //start amqp server
    	if(env.equals("COAP")) {
    		this.startCOAPServer();
    	} else {
    		this.startMQTTServer();
    	}

    	startJettyServer();


        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                LOG.info("run shutdownHook");
                if(lwServer != null && server != null) {
                    mystop();
                }
            }
        });

//        GrpcServer grpcServer = new GrpcServer(lwServer);
//        try {
//            grpcServer.start();
//        }catch (IOException e){
//            e.printStackTrace();
//        }catch (InterruptedException e){
//            e.printStackTrace();
//        }
    }
    private void startAMQPServer(){
        FileInputStream in = null;
        Properties properties = new Properties();
        String AMQP_HOST = "deviceon-2-dev-linux.southeastasia.cloudapp.azure.com";
        int AMQP_PORT = 5672;
        String AMQP_USERNAME = "admin";
        String AMQP_PASSWORD = "123456";

        try {
            in = new FileInputStream("server.conf");
            //properties.load(Thread.currentThread().getContextClassLoader().getResourceAsStream("server.conf"));
            properties.load(in);
            if(!StringUtils.isBlank(properties.getProperty("AMQP_HOST"))){
                AMQP_HOST = properties.getProperty("AMQP_HOST").trim();
                AMQP_PORT = Integer.valueOf(properties.getProperty("AMQP_PORT").trim());
                AMQP_USERNAME = properties.getProperty("AMQP_USERNAME").trim();
                AMQP_PASSWORD = properties.getProperty("AMQP_PASSWORD").trim();

                if(!StringUtils.isEmpty(System.getenv("AMQP_HOST"))){
                    AMQP_HOST = System.getenv("AMQP_HOST");
                }
                if(!StringUtils.isEmpty(System.getenv("AMQP_PORT"))){
                    AMQP_PORT = Integer.valueOf(System.getenv("AMQP_PORT"));
                }
                if(!StringUtils.isEmpty(System.getenv("AMQP_USERNAME"))){
                    AMQP_USERNAME = System.getenv("AMQP_USERNAME");
                }
                if(!StringUtils.isEmpty(System.getenv("AMQP_PASSWORD"))){
                    AMQP_PASSWORD = System.getenv("AMQP_PASSWORD");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != in) {
                    in.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        AMQPServer.getInstance(AMQP_HOST, AMQP_PORT, AMQP_USERNAME, AMQP_PASSWORD);
    }

    private void startJettyServer() {
    	// now prepare and start jetty
        Properties properties = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream("server.conf");
            //properties.load(Thread.currentThread().getContextClassLoader().getResourceAsStream("server.conf"));
            properties.load(in);
            PORT = properties.getProperty("SERVER_PORT").trim();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != in) {
                    in.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

//        String appType = System.getProperty("user.dir") + "/androidDM";

        // Setup Threadpool
        QueuedThreadPool threadPool = new QueuedThreadPool();
        threadPool.setMaxThreads(400);
        server = new Server(threadPool);

        // define our Connector
        HttpConfiguration http_config = new HttpConfiguration();
        http_config.setSecureScheme("https");
        http_config.setSecurePort(8443);
        http_config.setOutputBufferSize(32768);
        ServerConnector http = new ServerConnector(server,
                new HttpConnectionFactory(http_config));
        http.setPort(Integer.parseInt(PORT));
        http.setIdleTimeout(30000);
        server.setConnectors(new Connector[] { http });

        WebAppContext root = new WebAppContext();
        root.setContextPath("/");
//        root.setResourceBase(this.getClass().getClassLoader().getResource(appType).toExternalForm());
        root.setResourceBase(appType);
        root.setParentLoaderPriority(true);
        server.setHandler(root);

        // Create Servlet
        EventServlet eventServlet = new EventServlet(lwServer);
        ServletHolder eventServletHolder = new ServletHolder(eventServlet);
        root.addServlet(eventServletHolder, "/event/*");

        ServletHolder clientServletHolder = new ServletHolder(new ClientServlet(lwServer));
        root.addServlet(clientServletHolder, "/api/devicemgr/*");

        ServletHolder deviceOnServletHolder = new ServletHolder(new DeviceOnServlet(lwServer));
        root.addServlet(deviceOnServletHolder, "/api/deviceon/*");

        ServletHolder groupServletHolder = new ServletHolder(new GroupServlet());
        root.addServlet(groupServletHolder, "/api/groupmgr/*");

        ServletHolder configServletHolder = new ServletHolder(new ConfigServlet());
        root.addServlet(configServletHolder, "/api/configmgr/*");
        ServletHolder userServletHolder = new ServletHolder(new UserServlet());
        root.addServlet(userServletHolder, "/api/usermgr/*");


        ServletHolder securityServletHolder = new ServletHolder(new SecurityServlet(lwServer.getSecurityRegistry()));
        root.addServlet(securityServletHolder, "/api/security/*");

        ServletHolder objectSpecServletHolder = new ServletHolder(new ObjectSpecServlet());
        root.addServlet(objectSpecServletHolder, "/api/objectspecs/*");

        // for deploy
        ServletHolder deployServletHolder = new ServletHolder(new DeployServlet());
        root.addServlet(deployServletHolder, "/api/deploymgr/*");

        // for install app
        ServletHolder appStatusServletHolder = new ServletHolder(new AppStatusServlet());
        root.addServlet(appStatusServletHolder, "/api/appstatusmgr/*");

        // for batch exec device
        ServletHolder execStatusServletHolder = new ServletHolder(new ExecStatusServlet());
        root.addServlet(execStatusServletHolder, "/api/execstatusmgr/*");

        // for batch deploy file device
        ServletHolder fileStatusServletHolder = new ServletHolder(new FileStatusServlet());
        root.addServlet(fileStatusServletHolder, "/api/filestatusmgr/*");

        // login page
        ServletHolder loginServletHolder = new ServletHolder(new LoginServlet());
        root.addServlet(loginServletHolder, "/login/*");

        // service control
        ServletHolder serviceServletHolder = new ServletHolder(new ServiceServlet());
        root.addServlet(serviceServletHolder, "/api/service/*");

        // deal license
        ServletHolder licenseServletHolder = new ServletHolder(new LicenseServlet());
        root.addServlet(licenseServletHolder, "/api/license/*");
        // for workorderitem
        ServletHolder workorderItemServletHolder = new ServletHolder(new WorkorderItemServlet());
        root.addServlet(workorderItemServletHolder, "/api/workorderitem/*");
        //for workorder
        ServletHolder workorderServletHolder = new ServletHolder(new WorkorderServlet());
        root.addServlet(workorderServletHolder, "/api/workorder/*");
        //for workorderstatus
        ServletHolder workorderStatusServletHolder = new ServletHolder(new WorkorderStatusServlet());
        root.addServlet(workorderStatusServletHolder, "/api/workorderstatus/*");

        //for solution Apps status
        ServletHolder solutionAppServletHolder = new ServletHolder(new SolutionAppServlet(lwServer));
        root.addServlet(solutionAppServletHolder, "/api/solutionApp/*");
        ServletHolder solutionAppStatusServletHolder = new ServletHolder(new SolutionAppStatusServlet());
        root.addServlet(solutionAppStatusServletHolder, "/api/solutionAppStatus/*");

        //for event msgs status
        ServletHolder eventMsgServletHolder = new ServletHolder(new EventMsgServlet());
        root.addServlet(eventMsgServletHolder, "/api/eventMsg/*");

        //for plugins
        ServletHolder pluginsServletHolder = new ServletHolder(new PluginsServlet(lwServer));
        root.addServlet(pluginsServletHolder, "/api/plugins/*");

        //for websocket
        ServletHolder websocketServletHolder = new ServletHolder(new WebsocketServlet());
        root.addServlet(websocketServletHolder, "/api/socket/*");
        //for ssh
        ServletHolder sshWebsocketServletHolder = new ServletHolder(new SSHWebsocketServlet());
        root.addServlet(sshWebsocketServletHolder, "/api/ssh/*");

        // for test
        //ServletHolder helloServletHolder = new ServletHolder(new HelloSessionServlet());
        //root.addServlet(helloServletHolder, "/write/*");
        //ServletHolder sessionTestServlet = new ServletHolder(new SessionTestServlet());
        //root.addServlet(sessionTestServlet, "/read/*");

        // Start jetty
        try {
            server.start();
        } catch (Exception e) {
            LOG.error("jetty error", e);
        }
    }

    public void mystop() {
        try {
            lwServer.destroy();
            server.stop();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        new LeshanStandalone().start();
    }
}
