package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.SystemConfigBean;
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.SystemConfig;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.ISolutionAppBean;
import com.advantech.mdm.dbmger.intf.IUserBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ibm.mqttv3.binding.ResponseError;
import leshan.standalone.LeshanStandalone;
import net.sf.json.JSON;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.util.StringUtil;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.constant.SystemConfigType;
import org.eclipse.leshan.standalone.servlet.constant.UserRole;
import org.eclipse.leshan.standalone.servlet.json.ConfigSerializer;
import org.eclipse.leshan.standalone.servlet.json.SystemConfigSerializer;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.eclipse.leshan.standalone.utils.RASUtil;
import org.eclipse.leshan.standalone.utils.SystemUtil;
import org.eclipse.leshan.standalone.utils.VerifyEnsaasLicense;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.mail.Session;
import javax.mail.Transport;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.util.*;

public class ConfigServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ConfigServlet.class);
    private final Gson gson;
    private final Gson systemConfigGson;
    private final String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDMIt/Eu8oXDvgmVEOi47TvqSHEjf2y3xw+ZninCFN+G3uPkp1Ve6DEQd1ZXBCBZkgWKQuLFdgrKZj3Oq1yvdbaqYBdcQjoEoYMG8gE4pPNPFUaRy5tVjcVuqyaMzjkUs5GR2RJR7rgYObDnAHWRbTWqLkyMjB0QAy71i/Vqotx/wIDAQAB";
    private final String privateKey = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAMwi38S7yhcO+CZUQ6LjtO+pIcSN/bLfHD5meKcIU34be4+SnVV7oMRB3VlcEIFmSBYpC4sV2CspmPc6rXK91tqpgF1xCOgShgwbyATik808VRpHLm1WNxW6rJozOORSzkZHZElHuuBg5sOcAdZFtNaouTIyMHRADLvWL9Wqi3H/AgMBAAECgYEAir8pWI5KzWFfSK39Srl6QWqziOT5ipoamE8Nsnn2RcBoOy1rwq5ElyAtUo9AqLLcTDOZpO8z/iJH1cIMIfDmFoJcTz1FSTWIY3DbG3HPXgRycoPB5kUVf5Vdyev9KAF3N/HDEl/TW6X++SB986qOcH88zxzvOgLdUGS46cki8AECQQDltlEmK6HAuSc5rR/QxkpmSEFJC6j+1v4ubUcJgBsW+BqDRajt+4MkRpVD5ujPMkpX0xDa5I9maiWHWckeY+UFAkEA439Hu0xRYkA+q08N0qkBnmpTKfj2UvxjElTYn8AHCOYGYZLVHZOevwwj3U5OVWT3o8PXQxN8eGXJbDU64WoqMwJAIF91SD/V5+cwE/zGAxIu4gNE0BqIkoGSCND1te0L5EzKz709dWyAqtgXqR4dqTWZLI9eTLrxSqmi6FRK97F0UQJANORRxB0hSsuPBnsxxomeo7sqrLaCZpbhXdC2MKYPvKTmVOczf1Xj8Z0b9YcQNVBtNvkAYkr0hHV92BekIeZx+wJBAIAKyQC9WcNFyXTOV4wXdjlX80LQmrajNsUNK6L9PZyCHw38N/lB8sDEzQcToZAv86J3ERswLUPsQzgNmnMxIAU=";
    private static final String adminUser = "admin";

    private final String configFileKey = "SERVER_INFO";

    public ConfigServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(User.class, new ConfigSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();

        GsonBuilder systemConfigGsonBuilder = new GsonBuilder();
        systemConfigGsonBuilder.registerTypeHierarchyAdapter(SystemConfig.class, new SystemConfigSerializer());
        this.systemConfigGson = systemConfigGsonBuilder.create();
    }
    private void get_1_getQRCodeData(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        JSONObject json = new JSONObject();
        JSONArray configurationJsonArray = new JSONArray();
        JSONObject mqttJson = new JSONObject();
        IUserBean userServer = new UserBean();
        List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
        if(us == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User is illegal")).flush();
            return;
        }
        User user = us.get(0);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
            return;
        }

        int isVpn = user.getIsvpn();
        String serverHost =  req.getServerName();
        if(isVpn == 1 || serverHost.indexOf("127.0.0.1") > -1 || serverHost.indexOf("localhost") > -1){
            if(user.getServerIp() != null && !user.getServerIp().equals("")){
                serverHost = user.getServerIp();
            }
        }

        if(!StringUtils.isBlank(System.getenv("SERVER_HOST"))){
            serverHost = System.getenv("SERVER_HOST");
        }
 	    Properties properties = new Properties();
        FileInputStream stream = null;
        String serverId="";
        try {
            stream = new FileInputStream("server.conf");
            properties.load(stream);
            serverId = properties.getProperty("SERVER_ID").trim();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != stream) {
                    stream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
//        LOG.info("ip:"+serverHost);
        mqttJson.put("name","mqtt");
        mqttJson.put("ip", serverHost);
        mqttJson.put("port", LeshanStandalone.PORT);
        mqttJson.put("sport", 8883);
        mqttJson.put("srpname", CommonServlet.SRPNAME);
        mqttJson.put("path", "/api/configmgr/v1.0");
        mqttJson.put("uid", adminUser);
        mqttJson.put("sid", serverId);
        configurationJsonArray.add(mqttJson);
        json.put("services", configurationJsonArray);
        String enJson = RASUtil.encrypt(json.toString(), publicKey);

        JSONObject toJson = new JSONObject();
        toJson.put("id", "WP.SRP");
        toJson.put("data", enJson);

        try{
            resp.setContentType("application/json");
            resp.getOutputStream().write(toJson.toString().getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }catch (Exception e){
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
            return;
        }
    }

    public void  get_1_downloadConfigFile(HttpServletRequest req, HttpServletResponse resp)throws ServletException, IOException {
        JSONObject json = new JSONObject();
        JSONArray configurationJsonArray = new JSONArray();
        JSONObject mqttJson = new JSONObject();
        IUserBean userServer = new UserBean();
        List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
        if(us == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User is illegal")).flush();
            return;
        }
        User user = us.get(0);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
            return;
        }

        int isVpn = user.getIsvpn();
        String serverHost =  req.getServerName();
        if(isVpn == 1 || serverHost.indexOf("127.0.0.1") > -1 || serverHost.indexOf("localhost") > -1){
            if(user.getServerIp() != null && !user.getServerIp().equals("")){
                serverHost = user.getServerIp();
            }
        }
        if(!StringUtils.isBlank(System.getenv("SERVER_HOST"))){
            serverHost = System.getenv("SERVER_HOST");
        }
        Properties properties = new Properties();
        FileInputStream stream = null;
        String serverId="";
        try {
            stream = new FileInputStream("server.conf");
            properties.load(stream);
            serverId = properties.getProperty("SERVER_ID").trim();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != stream) {
                    stream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
//        LOG.info("ip:"+serverHost);
        mqttJson.put("name","mqtt");
        mqttJson.put("ip", serverHost);
        mqttJson.put("port", LeshanStandalone.PORT);
        mqttJson.put("sport", 8883);
        mqttJson.put("srpname", CommonServlet.SRPNAME);
        mqttJson.put("path", "/api/configmgr/v1.0");
	    mqttJson.put("uid", adminUser);
        mqttJson.put("sid", serverId);
        configurationJsonArray.add(mqttJson);
        json.put("services", configurationJsonArray);
        String enJson = RASUtil.encrypt(json.toString(), publicKey);
//        LOG.info("enJson", enJson);
        String filename = "agent.conf";
        resp.setHeader("content-type", "application/octet-stream");
        resp.setContentType("application/x-download");
        resp.setHeader("Content-Disposition", "attachment;filename="+filename);
        String content = String.format("%s=%s", configFileKey, enJson.replace("\r\n",""));
        InputStream in = null;
        OutputStream os = null;
        in = new ByteArrayInputStream(content.getBytes());
        byte[] buffer = new byte[1024];
        int length = buffer.length;


        try {

            os = resp.getOutputStream();
            int i =0;
            while((i = in.read(buffer)) > 0)  {
                os.write(buffer, 0, i);
            }

            os.flush();
            System.out.println("Download the app successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            
        }
    }

    private void get_1_getConfigurationByUsername(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String json = "";
        IUserBean userServer = new UserBean();
        List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
        if(us == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User is illegal")).flush();
            return;
        }
        User u = us.get(0);
        if(u != null){
            json = this.gson.toJson(u);
        }

        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_serverId(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Properties properties = new Properties();
        FileInputStream stream = null;
        try {
            stream = new FileInputStream("server.conf");
            properties.load(stream);
            String serverId = properties.getProperty("SERVER_ID").trim();
            JSONObject toJson = new JSONObject();
            toJson.put("serverId", serverId);

            resp.setContentType("application/json");
            resp.getOutputStream().write(toJson.toString().getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != stream) {
                    stream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
        return;

    }

    private void get_1_serverInfo(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String serverHost =  req.getServerName();
        String uname = adminUser;
        if(uname == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Session error")).flush();
            return;
        }

        IUserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(uname);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
            return;
        }

        int isVpn = user.getIsvpn();
        if(isVpn == 1 || serverHost.indexOf("127.0.0.1") > -1 || serverHost.indexOf("localhost") > -1){
            if(user.getServerIp() != null && !user.getServerIp().equals("")){
                serverHost = user.getServerIp();
            }
        }

        if(!StringUtils.isBlank(System.getenv("SERVER_HOST"))){
            serverHost = System.getenv("SERVER_HOST");
        }
        JSONObject toJson = new JSONObject();
        toJson.put("serverHost",serverHost);
        toJson.put("serverPort",  LeshanStandalone.PORT);

        resp.setContentType("application/json");
        resp.getOutputStream().write(toJson.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_properties(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Properties properties = new Properties();
        FileInputStream stream = null;
        try {
            stream = new FileInputStream("server.conf");
            properties.load(stream);
            String serverId = properties.getProperty("SERVER_ID").trim();
            String username = properties.getProperty("MQTT_USERNAME").trim();
            String passwd = properties.getProperty("MQTT_PWD").trim();
            String orgid = properties.getProperty("ORGID").trim();
            int portNumber = Integer.parseInt(properties.getProperty("MQTT_PORT").trim());
            if(!StringUtils.isEmpty(System.getenv("MQTT_PASSWORD"))){
                passwd = System.getenv("MQTT_PASSWORD").trim();
            }
            if(!StringUtils.isEmpty(System.getenv("MQTT_USERNAME"))){
                username = System.getenv("MQTT_USERNAME").trim();
            }
            IUserBean userServer = new UserBean();
            List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
            if(us == null){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("User is illegal")).flush();
                return;
            }
            User user = us.get(0);
            if(user == null){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
                return;
            }
            String hostname =  user.getServerIp();
            if (StringUtil.isBlank(hostname)){
                hostname = properties.getProperty("MQTT_SERVER").trim();
            }else{
                if(hostname.indexOf(":")>-1){
                    String[] parts = hostname.split(":");
                    if (parts.length > 0) {
                        hostname =  parts[0];
                    }
                }
            }
            if(!StringUtils.isEmpty(System.getenv("MQTT_PORT"))){
                portNumber = Integer.parseInt(System.getenv("MQTT_PORT").trim());
            }
            JSONObject toJson = new JSONObject();
            toJson.put("serverId", serverId);
            toJson.put("username", username);
            toJson.put("hostname", hostname);
            toJson.put("passwd", passwd);
            toJson.put("port", 1883);
            toJson.put("sport", 8883);
            toJson.put("orgid", orgid);

            resp.setContentType("application/json");
            resp.getOutputStream().write(toJson.toString().getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != stream) {
                    stream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
        return;

    }

    private void get_1_time(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long time = System.currentTimeMillis();
        resp.setContentType("application/json");
        resp.getOutputStream().write(String.valueOf(time).getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private void get_1_menu(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String username = parseRequestBody.getReqBodyValue("username");
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(username);
        String menu = "";
        if(u.getMenu() != null){
            menu = u.getMenu();
        }
        resp.setContentType("application/json");
        resp.getOutputStream().write(menu.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_pnlevel(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("partnumberLevel", VerifyEnsaasLicense.level);
        resp.setContentType("application/json");
        resp.getOutputStream().write(jsonObject.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_systemConfig(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String type = parseRequestBody.getReqBodyValue("type");
        SystemConfigBean systemConfigBean = new SystemConfigBean();
        List<SystemConfig> systemConfigs = systemConfigBean.getSystemConfigByType(type);
        String json = this.systemConfigGson.toJson(systemConfigs);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_deskInfo(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
       JSONObject json = SystemUtil.getDeskInfo();
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 1:
                if(path[0].equals("byusername")){
                    get_1_getConfigurationByUsername(req, resp);
                    break;
                }else if(path[0].equals("getqrcodedata")){
                    get_1_getQRCodeData(req, resp);
                    break;
                }else if(path[0].equals("downloadConfigFile")){
                    get_1_downloadConfigFile(req, resp);
                    break;
                }else if(path[0].equals("serverId")){
                    get_1_serverId(req, resp);
                    break;
                }else if(path[0].equals("serverInfo")){
                    get_1_serverInfo(req, resp);
                    break;
                }else if(path[0].equals("getMenuByUsername")){
                    get_1_menu(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("v1.0")){
                    get_1_properties(req, resp);
                    break;
                }else if(path[0].equals("time")){
                    get_1_time(req, resp);
                    break;
                }else if(path[0].equals("partnumberLevel")){
                    get_1_pnlevel(req, resp);
                    break;
                }else if(path[0].equals("systemConfig")){
                    get_1_systemConfig(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("deskInfo")){
                    get_1_deskInfo(req, resp);
                    break;
                }
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void backAppIcon(){
        String leftIconAddress =  LeshanStandalone.appType+"/static/imgs/apphub.png",
                rightIconAddress =  LeshanStandalone.appType+"/static/imgs/powerByWisePaas.png";
        new File(leftIconAddress).delete();
        new File(rightIconAddress).delete();
        new File(leftIconAddress+".bk").renameTo(new File(leftIconAddress));
        new File(rightIconAddress+".bk").renameTo(new File(rightIconAddress));
    }

    private void post_1_setApplicationIcon(HttpServletRequest req, HttpServletResponse resp)  throws ServletException, IOException {
        JSONObject result = new JSONObject();
        String isShow = "", iconAddress="", productname ="",
            leftIconAddress =  LeshanStandalone.appType+"/static/imgs/apphub.png",
            rightIconAddress =  LeshanStandalone.appType+"/static/imgs/powerByWisePaas.png",
            loginIconAddress =  LeshanStandalone.appType+"/static/imgs/wisAppHub.png";
        DiskFileItemFactory factoy=new DiskFileItemFactory();
        ServletFileUpload sfu=new ServletFileUpload(factoy);
        //解析request
        try {
            List<FileItem> list=sfu.parseRequest(req);
            for (FileItem fileItem : list) {
                if(fileItem.isFormField()){
                    fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("isShow")) isShow = fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("productname")) productname = fileItem.getString("UTF-8");
                }else{
                    if(fileItem.getName().lastIndexOf("png")>-1
                            ||fileItem.getName().lastIndexOf("jpg")>-1
                    ||fileItem.getName().lastIndexOf("jpeg")>-1
                    ||fileItem.getName().lastIndexOf("svg")>-1){
//                        LOG.info("fieldName:"+fileItem.getFieldName());
                        if(fileItem.getFieldName().equals("leftIcon")){
                            iconAddress = leftIconAddress;
                        }else if(fileItem.getFieldName().equals("rightIcon")){
                            iconAddress = rightIconAddress;
                        }else if(fileItem.getFieldName().equals("loginIcon")){
                            iconAddress = loginIconAddress;
                        }else{
                            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
                            return;
                        }

                        File leftFile = new File(iconAddress);
                        leftFile.renameTo(new File(iconAddress+".bk"));
                        OutputStream out = null, loginout = null;
                        InputStream filecontent = null;
//                        LOG.info("iconAddress:"+iconAddress);
                        try {
                            File iconFile = new File(iconAddress);
                            out = new FileOutputStream(iconFile);
                            filecontent = fileItem.getInputStream();
                            int read = 0;
                            final byte[] bytes = new byte[1024];

                            while ((read = filecontent.read(bytes)) != -1) {
                                out.write(bytes, 0, read);
                            }

                        } catch (FileNotFoundException fne) {
                            fne.printStackTrace();
                            backAppIcon();
                            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                            resp.getWriter().format(ResponseError.genResponseError("Icon file not found")).flush();
                            return;
                        } catch (Exception ex){
                            ex.printStackTrace();
                            backAppIcon();
                            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                            resp.getWriter().format(ResponseError.genResponseError("Update icon error")).flush();
                            return;
                        }finally {
                            if (out != null) {
                                out.close();
                            }
                            if (filecontent != null) {
                                filecontent.close();
                            }
                        }
                    }else{
                        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        resp.getWriter().format(ResponseError.genResponseError("Supported file suffixes are jpg|jpeg|png|svg for image format")).flush();
                        return;
                    }
                }
            }

        } catch (FileUploadException e) {
            e.printStackTrace();
            backAppIcon();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Update icon error")).flush();
            return;
        }
//       init check
	    IUserBean userServer = new UserBean();
        List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
        if(us == null){
            backAppIcon();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User is illegal")).flush();
            return;
        }
        User user = us.get(0);
        
        if(user != null){
            user.setIsShow(Integer.valueOf(isShow));
            user.setProductname(productname);
            boolean isupdate = userServer.updateUser(user);
            if(isupdate){
                result.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(result);
                return;
            }else{
                backAppIcon();
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update managerIsShow fail")).flush();
                return;
            }
        }else{
            backAppIcon();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The configuration does not exist")).flush();
            return;
        }
    }
    //create qrcode for device on
    private void post_1_createConfigQrcode(HttpServletRequest req, HttpServletResponse resp,ParseRequestBody parseRequestBody) throws ServletException, IOException {
        JSONObject json = new JSONObject();
        String iotKey = parseRequestBody.getReqBodyValue("iotKey");
        String location = parseRequestBody.getReqBodyValue("location");
        String tenantId = parseRequestBody.getReqBodyValue("tenantId");
        String mode = parseRequestBody.getReqBodyValue("mode");
        JSONArray configurationJsonArray = new JSONArray();
        JSONObject mqttJson = new JSONObject();
        IUserBean userServer = new UserBean();
        List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
        if(us == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User is illegal")).flush();
            return;
        }
        User user = us.get(0);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
            return;
        }
        String serverHost =  req.getServerName();
        if(user.getServerIp() != null && !user.getServerIp().equals("")){
            serverHost = user.getServerIp();
        }

        if(!StringUtils.isBlank(System.getenv("SERVER_HOST"))){
            serverHost = System.getenv("SERVER_HOST");
        }
        Properties properties = new Properties();
        FileInputStream stream = null;
        String serverId="";
        try {
            stream = new FileInputStream("server.conf");
            properties.load(stream);
            serverId = properties.getProperty("SERVER_ID").trim();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if(null != stream) {
                    stream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
//        LOG.info("ip:"+serverHost);
        mqttJson.put("name","mqtt");
        mqttJson.put("ip", serverHost);
        mqttJson.put("port", LeshanStandalone.PORT);
        mqttJson.put("srpname", CommonServlet.SRPNAME);
        mqttJson.put("path", "/api/configmgr/v1.0");
        mqttJson.put("uid", adminUser);
        mqttJson.put("sid", serverId);
        mqttJson.put("iotkey", iotKey);
        mqttJson.put("location", location);
        mqttJson.put("tenantId", tenantId);
        mqttJson.put("mode", mode);
        configurationJsonArray.add(mqttJson);
        json.put("services", configurationJsonArray);
        String enJson = RASUtil.encrypt(json.toString(), publicKey);

        JSONObject toJson = new JSONObject();
        toJson.put("id", "WP.SRP");
        toJson.put("data", enJson.replace("\r\n",""));

        try{
            resp.setContentType("application/json");
            resp.getOutputStream().write(toJson.toString().getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }catch (Exception e){
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
            return;
        }
    }
    private void post_1_addSystenConfig(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String cemailserver = parseRequestBody.getReqBodyValue("cemailserver");
        String username = parseRequestBody.getReqBodyValue("username");
        String password = parseRequestBody.getReqBodyValue("password");
        String protocol = parseRequestBody.getReqBodyValue("protocol");
        String type = parseRequestBody.getReqBodyValue("type");
        LOG.info(cemailserver+"/"+username+"/"+ password);
        if(StringUtil.isBlank(type)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        SystemConfigBean systemConfigBean = new SystemConfigBean();
        if(systemConfigBean.getSystemConfigByTypeAndUsername(type, username) != null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("This systemConfig already exists")).flush();
            return;

        }
        SystemConfig systemConfig = new SystemConfig();
        systemConfig.setCemailserver(cemailserver);
        systemConfig.setUsername(username);
        systemConfig.setPassword(password);
        systemConfig.setProtocol(protocol);
        systemConfig.setType(type);
        JSONObject userResult = new JSONObject();
        if(systemConfigBean.add(systemConfig)){
            userResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(userResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Insert system config to db error")).flush();
            return;
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length){
            case 1:
                if(path[0].equals("setApplicationIcon")){
                    post_1_setApplicationIcon(req, resp);
                    break;
                }else if(path[0].equals("createConfigQrcode")){
                    post_1_createConfigQrcode(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("addSystemConfig")){
                    post_1_addSystenConfig(req, resp, parseRequestBody);
                    break;
                }
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }


    private void put_1_setConfigurationByusername(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {

        String username = adminUser;
        String repoip = parseRequestBody.getReqBodyValue("repoip");
        String isSep = parseRequestBody.getReqBodyValue("isSep");
        String vncip = parseRequestBody.getReqBodyValue("vncip");
        String vncport = parseRequestBody.getReqBodyValue("vncport");
        if(username == null || username.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject userResult = new JSONObject();
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(username);
        if(u != null){
            if(repoip != null) {
                u.setRepoIp(repoip);
            }
            if(isSep != null){
                if(!isSep.equals("true")){
                    u.setRepoIp(u.getServerIp());
                }
                u.setIsSep(isSep);
            }
            if(vncip != null){
                u.setVncIp(vncip);
            }
            if(vncport != null){
                u.setVncPort(vncport);
            }
            boolean isupdate = userServer.updateUser(u);
            if(isupdate){
                userResult.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(userResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update configuration fail")).flush();
                return;
            }
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The configuration does not exist")).flush();
            return;
        }
    }

    private void put_1_setMenuByusername(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String username = parseRequestBody.getReqBodyValue("username");
        String menu = parseRequestBody.getReqBodyValue("menu");
        if(menu == null || menu.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject userResult = new JSONObject();
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(username);
        if(u != null){
            u.setMenu(menu);
            boolean isupdate = userServer.updateUser(u);
            if(isupdate){
                userResult.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(userResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update menu fail")).flush();
                return;
            }
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The configuration does not exist")).flush();
            return;
        }
    }

    private void put_1_setEmailConfig(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String cemailserver = parseRequestBody.getReqBodyValue("cemailserver");
        String username = parseRequestBody.getReqBodyValue("username");
        String password = parseRequestBody.getReqBodyValue("password");
        String protocol = parseRequestBody.getReqBodyValue("protocol");

        boolean res = false;
        Properties properties = new Properties();
        properties.setProperty("mail.host", cemailserver);
        properties.setProperty("mail.transport.protocol", protocol);
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.ssl.enable", "true");
        try {
            Session session = Session.getDefaultInstance(properties);
            Transport transport = session.getTransport();
            transport.connect(cemailserver, username, password);
            transport.close();
        }catch (Exception e){
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The mailbox configuration is incorrect")).flush();
            return;
        }
        SystemConfigBean systemConfigBean = new SystemConfigBean();
        List<SystemConfig> systemConfigs = systemConfigBean.getSystemConfigByType(SystemConfigType.EMAIL);
        if(systemConfigs == null|| systemConfigs.size() == 0){
            SystemConfig serverEmail = new SystemConfig();
            serverEmail.setCemailserver(cemailserver);
            serverEmail.setUsername(username);
            serverEmail.setPassword(password);
            serverEmail.setProtocol(protocol);
            serverEmail.setType(SystemConfigType.EMAIL);
            res = systemConfigBean.add(serverEmail);
        }else{
            SystemConfig serverEmail = systemConfigs.get(0);
            serverEmail.setCemailserver(cemailserver);
            serverEmail.setUsername(username);
            serverEmail.setProtocol(protocol);
            serverEmail.setType(SystemConfigType.EMAIL);
            res = systemConfigBean.update(serverEmail);
        }
        JSONObject userResult = new JSONObject();
        if(res){
            userResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(userResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Insert mailbox configuration to db error")).flush();
            return;
        }
    }

    private void put_1_systemConfig(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String cemailserver = parseRequestBody.getReqBodyValue("cemailserver");
        String username = parseRequestBody.getReqBodyValue("username");
        String password = parseRequestBody.getReqBodyValue("password");
        String protocol = parseRequestBody.getReqBodyValue("protocol");
        String type = parseRequestBody.getReqBodyValue("type");
        if(StringUtil.isBlank(type)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        SystemConfigBean systemConfigBean = new SystemConfigBean();
        SystemConfig systemConfig = systemConfigBean.getSystemConfigByTypeAndUsername(type, username);
        boolean res = false;
        if(systemConfig != null){
            systemConfig.setCemailserver(cemailserver);
            systemConfig.setUsername(username);
            systemConfig.setProtocol(protocol);
            systemConfig.setPassword(password);
            res = systemConfigBean.update(systemConfig);

        }else{
            SystemConfig config = new SystemConfig();
            config.setCemailserver(cemailserver);
            config.setUsername(username);
            config.setPassword(password);
            config.setProtocol(protocol);
            config.setType(type);
            res = systemConfigBean.add(config);
        }
        JSONObject userResult = new JSONObject();
        if(res){
            userResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(userResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Update system config to db error")).flush();
            return;
        }
    }

    private void put_1_setServerAddress(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String host = parseRequestBody.getReqBodyValue("host");
        if(StringUtil.isBlank(host)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IUserBean userServer = new UserBean();
        List<User> us = userServer.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
        if(us == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Admin User not exist")).flush();
            return;
        }
        User user = us.get(0);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Admin User not exist")).flush();
            return;
        }
        user.setServerIp(host);
        JSONObject userResult = new JSONObject();
        if(userServer.updateUser(user)){
            userResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(userResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Update system config to db error")).flush();
            return;
        }
    }
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 1:
                if(path[0].equals("byusername")){
                    put_1_setConfigurationByusername(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("setmenubyusername")){
                    put_1_setMenuByusername(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("setEmailConfig")){
                    put_1_setEmailConfig(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("setSystemConfig")){
                    put_1_systemConfig(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("setServerAddress")){
                    put_1_setServerAddress(req, resp, parseRequestBody);
                    break;
                }
            case 2:

            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        String func = null;
        switch (length) {
            case 1:
                long id = Long.valueOf(path[0]);
                delete_1_byId(req, resp, id);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_1_byId(HttpServletRequest req, HttpServletResponse resp, long id) throws ServletException, IOException {
        SystemConfigBean systemConfigBean = new SystemConfigBean();
        JSONObject result = new JSONObject();
        if(systemConfigBean.deleteById(id)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete system config error")).flush();
            return;
        }
    }

}
