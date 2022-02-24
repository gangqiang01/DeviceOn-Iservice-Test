package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.SolutionAppBean;
import com.advantech.mdm.dbmger.bean.SolutionAppStatusBean;
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.SolutionApp;
import com.advantech.mdm.dbmger.entity.SolutionAppStatus;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.ISolutionAppBean;
import com.advantech.mdm.dbmger.intf.ISolutionAppStatusBean;
import com.advantech.mdm.dbmger.intf.IUserBean;
import com.auth0.jwt.internal.org.apache.commons.lang3.StringUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.ibm.mqttv3.binding.ResponseCode;
import com.ibm.mqttv3.binding.ResponseError;
import leshan.server.mqtt.LeshanServer;
import net.sf.json.JSON;
import net.sf.json.JSONObject;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.io.IOUtils;
import org.eclipse.jetty.http.HttpFields;
import org.eclipse.leshan.core.node.LwM2mNode;
import org.eclipse.leshan.core.node.LwM2mResource;
import org.eclipse.leshan.core.node.Value;
import org.eclipse.leshan.core.request.ContentFormat;
import org.eclipse.leshan.core.request.ExecuteRequest;
import org.eclipse.leshan.core.request.ReadParamRequest;
import org.eclipse.leshan.core.request.WriteRequest;
import org.eclipse.leshan.core.response.LwM2mResponse;
import org.eclipse.leshan.core.response.ValueResponse;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.request.ResourceAccessException;
import org.eclipse.leshan.standalone.servlet.json.*;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.eclipse.leshan.standalone.utils.SolutionAppContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.util.*;

/**
 * @date ：Created in 12/3/19 1:59 PM
 * @description：solution app api
 */
public class SolutionAppServlet extends CommonServlet {
    private String solutionAppIconDir = System.getProperty("user.dir") + "/solutionAppIcon";
    private static final Logger LOG = LoggerFactory.getLogger(SolutionAppServlet.class);
    private final Gson gson;
    private final LwM2mServer server;
    private final String EXTENDGETTARGET = "/40007/0/27600";
    private final String EXTENDSETTARGET = "/40007/0/27601";


    public SolutionAppServlet(LwM2mServer server) {
        this.server = server;

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(Client.class, new ClientSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(SolutionApp.class, new SolutionAppSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mResponse.class, new ResponseSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeDeserializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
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
            case 0:
                get_0_getAllSolutionApp(req, resp, parseRequestBody);
                break;
            case 1:
                if(path[0].equals("byname")){
                    get_1_getSolutionAppByName(req, resp, parseRequestBody);
                }else{
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                    return;
                }
                break;
            case 2:
                if(path[0].equals("getIconByName")){
                    get_2_getSolutionAppIconByName(req, resp, path[1]);
                }else{
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                    return;
                }
                break;
            case 4:
                // /clients/endPoint/LWRequest : do LightWeight M2M read request on a given client.
                get_4_readresource(req, resp, parseRequestBody);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void get_4_readresource(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        if(!clientDeviceBean.isOnlineClientDeviceByEp(clientEndpoint)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        try {
            String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                String param = parseRequestBody.getReqJsonContent();
                String pkgname = parseRequestBody.getReqBodyValue("appname");
                if(pkgname == null){
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Parameter error"), clientEndpoint).flush();
                    return;
                }
//                SolutionAppBean solutionAppBean = new SolutionAppBean();
//                boolean isAdd = solutionAppBean.isExistSolutionAppByAppname(pkgname);
//                if(!isAdd){
//                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//                    resp.getWriter().format(ResponseError.genResponseError("Please add solution app in AdroidDM"), clientEndpoint).flush();
//                    return;
//                }

                ReadParamRequest request = new ReadParamRequest(target, param);
                ValueResponse cResponse = server.send(client, request);
                processDeviceResponse(resp, cResponse);
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
                return;
            }
        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid request", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append(ResponseError.genResponseError(e.getMessage())).flush();
        } catch (ResourceAccessException e) {
            LOG.warn(String.format("Error accessing resource %s%s.", req.getServletPath(), req.getPathInfo()), e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append(ResponseError.genResponseError(e.getMessage())).flush();
        }
    }

    private void get_0_getAllSolutionApp(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        ISolutionAppBean solutionAppService = new SolutionAppBean();
        SolutionApp[] solutionApps = solutionAppService.getSolutionAppAll();
        if(solutionApps != null){
            String json = this.gson.toJson(solutionApps);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get solutionApp fail")).flush();
            return;
        }
    }

    private void get_2_getSolutionAppIconByName(HttpServletRequest req, HttpServletResponse resp, String name)  throws ServletException, IOException {
        ISolutionAppBean solutionAppService = new SolutionAppBean();
        if(name == null || name.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        SolutionApp solutionApp = solutionAppService.getSolutionAppByName(name);
        if(solutionApp == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String iconAddress = solutionApp.getIconAddress();
        if(iconAddress ==null || iconAddress.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Get icon address error")).flush();
            return;
        }
        FileInputStream fileInputStream = null;
        try{
            fileInputStream = new FileInputStream(iconAddress);
            int i = fileInputStream.available();
            byte data[]=new byte[i];
            fileInputStream.read(data);
            resp.setContentType("image/png");
            resp.getOutputStream().write(data);
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }catch(IOException ex){
            ex.printStackTrace();
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            if(fileInputStream != null){
                fileInputStream.close();
            }
        }
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.getWriter().format(ResponseError.genResponseError("Get icon error")).flush();
        return;
    }

    private void get_1_getSolutionAppByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        ISolutionAppBean solutionAppService = new SolutionAppBean();
        String name = parseRequestBody.getReqBodyValue("name");
//        LOG.info("name="+name);
        if(name == null || name.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        SolutionApp solutionApp = solutionAppService.getSolutionAppByName(name);
        if(solutionApp != null){
            String json = this.gson.toJson(solutionApp);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get solutionApp fail")).flush();
            return;
        }

    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        String func = null;
        switch (length){
            case 1:
                if(path[0].equals("add")){
                    post_1_insertSolutionApp(req, resp, parseRequestBody);
                }

                break;

            case 4:
                if (path[0].equals("batchdeploy")) {
                    String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
                    // eg: /batchdeploy/40004/0/27308 -- do batch install app
                    post_4_batch_solutionApp(req, resp, parseRequestBody);

                }else if(path[0].equals("redeploy")){
                    String target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
                    // eg: /redeploy/40004/0/27308 -- do reinstall app
                    post_4_solutionApp_one(req, resp, parseRequestBody);

                } else {
                    post_4_exec(req, resp);

                }

                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_insertSolutionApp(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        ISolutionAppBean solutionAppService = new SolutionAppBean();
        boolean res = true;
        JSONObject result = new JSONObject();
        String name = "", description = "", url = "", appname = "" ,username = "", iconAddress = "";
        DiskFileItemFactory factoy=new DiskFileItemFactory();
        ServletFileUpload sfu=new ServletFileUpload(factoy);
        //解析request
        try {
            List<FileItem> list=sfu.parseRequest(req);
            for (FileItem fileItem : list) {
                if(fileItem.isFormField()){
                    fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("name")) name = fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("desc")) description = fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("url")) url = fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("username")) username = fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("appname")) appname = fileItem.getString("UTF-8");
                }else{

                    String ofilename = fileItem.getName().toLowerCase();
                    if(ofilename.endsWith(".png")
                            || ofilename.endsWith(".jpg")
                            || ofilename.endsWith("jpeg")
                            || ofilename.endsWith("bmp")){
                        String suffix = ofilename.substring(ofilename.lastIndexOf(".") + 1);
                        String filename = UUID.randomUUID().toString()+"."+suffix;
                        String saveAddress = solutionAppIconDir + "/"+filename;

                        OutputStream out = null;
                        InputStream filecontent = null;

                        try {
                            File solutionAppFile = new File(solutionAppIconDir);
                            if(!solutionAppFile.exists()){
                                solutionAppFile.mkdirs();
                            }
                            out = new FileOutputStream(new File(saveAddress));
                            filecontent = fileItem.getInputStream();
                            int read = 0;
                            final byte[] bytes = new byte[1024];

                            while ((read = filecontent.read(bytes)) != -1) {
                                out.write(bytes, 0, read);
                            }
//                            LOG.info("upload success");
                            iconAddress = saveAddress;

                        } catch (FileNotFoundException fne) {
                            fne.printStackTrace();
                            res = false;
                        } catch (Exception ex){
                            ex.printStackTrace();
                            res = false;
                        }finally {
                            if (out != null) {
                                out.close();
                            }
                            if (filecontent != null) {
                                filecontent.close();
                            }
                        }
                    }else{
                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        resp.getWriter().format(ResponseError.genResponseError("File must be image")).flush();
                        return;
                    }

                }

            }

        } catch (FileUploadException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
//       init check

        if(name == null || username == null || appname== null
                || name.equals("") || username.equals("")|| appname.equals("")){
            new File(iconAddress).delete();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        if(solutionAppService.isExistSolutionAppByAppname(appname)){
            new File(iconAddress).delete();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("solutionApp package name cannot be duplicated")).flush();
            return;
        }

        if(solutionAppService.isExistSolutionAppByName(name)){
            new File(iconAddress).delete();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("solutionApp name cannot be duplicated")).flush();
            return;
        }

        if(res == false){
//            LOG.info("upload error");
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Upload file error")).flush();
            return;
        }

        IUserBean userService = new UserBean();
        User user = userService.getUserByUserName(username);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Username error")).flush();
            return;
        }
        SolutionApp solutionApp = new SolutionApp(name);
        solutionApp.setDescription(description);
        solutionApp.setIconAddress(iconAddress);
        solutionApp.setUrl(url);
        solutionApp.setAppname(appname);
        solutionApp.setUser(user);
        if(solutionAppService.insertSolutionApp(solutionApp)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            new File(iconAddress).delete();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("solutionApp name or package name cannot be duplicated")).flush();
            return;
        }
    }

    private void post_4_solutionApp_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {

        String clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
        String target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");

        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String value = parseRequestBody.getReqBodyValue("value");
        String type = parseRequestBody.getReqBodyValue("pkgname");
        String funcId = parseRequestBody.getReqBodyValue("funcId");

        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || type == null|| type.equals("")
                || funcId == null|| funcId.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type

        ISolutionAppStatusBean solutionAppStatusBean = new SolutionAppStatusBean();

        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        String devname = clientDevice.getDevName();
        ret = solutionAppStatusBean.isDevAndTypeExistAndRunning(clientEndpoint, type);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A application is running")).flush();
            return;
        }


        ret = solutionAppStatusBean.isInstallDevExitAndFail(clientEndpoint, taskname, type, funcId, target);
        if (ret == true) {
            SolutionAppStatus solutionAppStatus = solutionAppStatusBean.getStatus(clientEndpoint, taskname, target, type, funcId);
            if(solutionAppStatus != null){
                type = solutionAppStatus.getType();
            }

            solutionAppStatusBean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type, funcId, target);
        }


        //insert db building exec
        SolutionAppStatus solutionAppStatus = new SolutionAppStatus(clientEndpoint,value, taskname);
        solutionAppStatus.setTarget(target);
        solutionAppStatus.setType(type);
        solutionAppStatus.setFuncId(funcId);
        solutionAppStatus.setDevname(devname);
        solutionAppStatus.setStatus(0);
        solutionAppStatus.setErrorCode(0);
        ret = solutionAppStatusBean.insertStatus(solutionAppStatus);
        if (!ret) {
            LOG.error("post_4_batch_solutionApp error: insert exec status to db failed, devId=" + clientEndpoint);
        }

        SolutionAppContext solutionAppContext = new SolutionAppContext(value);
        solutionAppContext.setEndpoint(clientEndpoint);
        solutionAppContext.setTaskName(taskname);
        solutionAppContext.setTarget(target);
        solutionAppContext.setFuncId(funcId);
        solutionAppContext.setType(type);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getSolutionAppQueue().offer(solutionAppContext);
            if(installRet == false){
                LOG.error("post_4_batch_solutionApp error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_4_batch_solutionApp(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {

        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String value = parseRequestBody.getReqBodyValue("value");
        final String type = parseRequestBody.getReqBodyValue("pkgname");
        final String funcId = parseRequestBody.getReqBodyValue("funcId");


        // check Parameter
        if (gname== null|| gname.equals("")
                || taskname == null|| taskname.equals("")
                || type == null|| type.equals("")
                || funcId == null|| funcId.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
        if (clientDevices == null|| clientDevices.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
            return;
        }

        final Iterator<ClientDevice> it = clientDevices.iterator();
        boolean ret1 = false;
        //check taskname is used
        final ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        ret1 = solutionAppBean.isDeployNameAndTypeExist(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }

        Thread exect = new Thread(new Runnable() {
            @Override
            public void run() {
                while (it.hasNext()) {
                    ClientDevice device = it.next();
                    String devname = device.getDevName();
                    String clientEndpoint = device.getEndpoint();
                    boolean ret = false;
                    boolean isChecked = true;
                    int errorCode = OtaCode.NO_ERROR;
                    //prepare check
                    ret = solutionAppBean.isDevAndTypeExistAndRunning(clientEndpoint, type);
                    if (ret == true) {
                        isChecked = false;
                        errorCode = OtaCode. ERROR_APPLICATION_RUNNING;
                    }

                    if (device.getIsOnline() == false) {
                        isChecked = false;
                        errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
                    }

                    // save to db
                    if (isChecked) {
                        SolutionAppStatus solutionAppStatus = new SolutionAppStatus(clientEndpoint, value, taskname);
                        solutionAppStatus.setValue(value);
                        solutionAppStatus.setTaskname(taskname);
                        solutionAppStatus.setType(type);
                        solutionAppStatus.setFuncId(funcId);
                        solutionAppStatus.setDevname(devname);
                        solutionAppStatus.setTarget(target);
                        solutionAppStatus.setStatus(0);
                        solutionAppStatus.setErrorCode(errorCode);
                        ret = solutionAppBean.insertStatus(solutionAppStatus);
                        if (!ret) {
                            LOG.error("post_4_batch_solutionApp error: insert solutionApp status to db failed, devId=" + clientEndpoint);
                        }
                    } else {
                        SolutionAppStatus solutionAppStatus = new SolutionAppStatus(clientEndpoint, value, taskname);
                        solutionAppStatus.setValue(value);
                        solutionAppStatus.setType(type);
                        solutionAppStatus.setFuncId(funcId);
                        solutionAppStatus.setTarget(target);
                        solutionAppStatus.setDevname(devname);
                        Date dt = new Date();
                        solutionAppStatus.setTsEnd(dt.getTime());
                        solutionAppStatus.setStatus(1);
                        solutionAppStatus.setErrorCode(errorCode);
                        ret = solutionAppBean.insertStatus(solutionAppStatus);
                        if (!ret) {
                            LOG.error("post_4_batch_solutionApp error: insert solutionApp status to db failed, devId=" + clientEndpoint);
                        }
                        continue;
                    }

                    SolutionAppContext solutionAppContext = new SolutionAppContext(value);
                    solutionAppContext.setEndpoint(clientEndpoint);
                    solutionAppContext.setTaskName(taskname);
                    solutionAppContext.setTarget(target);
                    solutionAppContext.setFuncId(funcId);
                    solutionAppContext.setType(type);
                    if (server instanceof LeshanServer) {
                        boolean installRet = ((LeshanServer) server).getSolutionAppQueue().offer(solutionAppContext);
                        if (installRet == false) {
                            LOG.error("post_4_batch_solutionApp error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[post_4_batch_solutionApp] thread:server type unknown");
                    }

                }
            }
        });
        exect.start();

        try{
            if(clientDevices.size()>800){
                Thread.sleep(2000);
            }else{
                Thread.sleep(1000);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);

        return;
    }

    private void post_4_exec(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null;
        String target = null;
        clientEndpoint = path[0];
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        if(!clientDeviceBean.isOnlineClientDeviceByEp(clientEndpoint)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        try {
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
                ExecuteRequest request = new ExecuteRequest(target);
                LwM2mResponse cResponse = server.send(client, request);
                processDeviceResponse(resp, cResponse);
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format("No registered client with id '%s'", clientEndpoint).flush();
            }
        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid request", e);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().append(e.getMessage()).flush();
        } catch (ResourceAccessException e) {
            LOG.warn(String.format("Error accessing resource %s%s.", req.getServletPath(), req.getPathInfo()), e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append(e.getMessage()).flush();
        }
        return;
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
                if(path[0].equals("byname")){
                    put_1_setSolutionAppByname(req, resp, parseRequestBody);
                }else{
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                    return;
                }
                break;
            case 4:
                // eg: /52:54:4a:96:8d:c2/5/0/1 -- write value to some resource
                put_4_writevalue(req, resp, parseRequestBody);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }
    private void put_1_setSolutionAppByname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        ISolutionAppBean solutionAppService = new SolutionAppBean();
        JSONObject result = new JSONObject();
        String url = "";
        String name = parseRequestBody.getReqBodyValue("name");
        String oldName = parseRequestBody.getReqBodyValue("oldname");
        String description = parseRequestBody.getReqBodyValue("desc");
        String pkgname = parseRequestBody.getReqBodyValue("pkgname");
        url = parseRequestBody.getReqBodyValue("url");
        if(name == null  || oldName == null
                || name.equals("")  || oldName.equals("")
            ||pkgname.equals("")  || pkgname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        SolutionApp solutionApp = solutionAppService.getSolutionAppByName(oldName);
        solutionApp.setName(name);
        solutionApp.setAppname(pkgname);
        solutionApp.setUrl(url);
        if(solutionAppService.updateSolutionApp(solutionApp)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Update solutionApp fail")).flush();
            return;
        }

    }

    protected void put_4_writevalue(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        if(!clientDeviceBean.isOnlineClientDeviceByEp(clientEndpoint)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        try {
            String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            String solutionInfo = parseRequestBody.getReqBodyValue("value");
            JSONObject solutionInfoJSON = JSONObject.fromObject(solutionInfo);
            String appname = solutionInfoJSON.getString("appname");
            if(appname == null){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Parameter error"), clientEndpoint).flush();
                return;
            }
//            SolutionAppBean solutionAppBean = new SolutionAppBean();
//            boolean isAdd = solutionAppBean.isExistSolutionAppByAppname(appname);
//            if(!isAdd){
//                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//                resp.getWriter().format(ResponseError.genResponseError("Please add solution app in AndroidDM"), clientEndpoint).flush();
//                return;
//            }

            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                LwM2mResponse cResponse = this.writeRequest(client, target, req, resp, parseRequestBody);
                processDeviceResponse(resp, cResponse);
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
                return;
            }
        } catch (IllegalArgumentException e) {
            LOG.warn("Invalid request", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append(ResponseError.genResponseError(e.getMessage())).flush();
        } catch (ResourceAccessException e) {
            LOG.warn(String.format("Error accessing resource %s%s.", req.getServletPath(), req.getPathInfo()), e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().append(e.getMessage()).flush();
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
                long said = Long.valueOf(path[0]);
                delete_1_bysaid(req, resp, said);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_1_bysaid(HttpServletRequest req, HttpServletResponse resp, long said) throws ServletException, IOException {
        ISolutionAppBean solutionAppService = new SolutionAppBean();
        JSONObject result = new JSONObject();
        SolutionApp solutionApp = solutionAppService.getSolutionAppBySaid(said);
        if(solutionApp == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        if(solutionAppService.deleteSolutionAppBySaid(said)){
            String iconaddress = solutionApp.getIconAddress();
            File file = new File(iconaddress);
            if(file.exists()){
                file.delete();
//                LOG.info(iconaddress+":delete success");
            }
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The solutionApp you want to delete must be empty")).flush();
            return;
        }
    }


    private void processDeviceResponse(HttpServletResponse resp, LwM2mResponse cResponse) throws IOException {
        String response = null;
//        LOG.info(cResponse.getCode().toString());
        if (cResponse == null) {
            response = ResponseError.genResponseError("Mqtt request timeout");
        } else {
            response = this.gson.toJson(cResponse);
//            LOG.info(cResponse.getErrmsg());
            if(cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.CHANGED)
                    ||cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.CONTENT)
                    ||cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.CREATED)
                    ||cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.DELETED)){
                resp.setContentType("application/json");
                resp.getOutputStream().write(response.getBytes("UTF-8"));
                resp.setStatus(HttpServletResponse.SC_OK);
            }else if(cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.NOT_FOUND)){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("The current version of the client does not support this function")).flush();
                return;
            }else if(cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.BAD_REQUEST)){
                String errorMsg  = cResponse.getErrmsg();
                if(!StringUtils.isEmpty(errorMsg)){
                    try {
                        JSONObject errorMsgJson = JSONObject.fromObject(errorMsg);
                        errorMsg = errorMsgJson.getString("data");
                    }catch (Exception e) {
                    }
                }
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError(errorMsg)).flush();
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getOutputStream().write(cResponse.getErrmsg().getBytes("UTF-8"));
                return;
            }

        }
    }

    // TODO refactor the code to remove this method.requestbody = {id: "",value:""}
    private LwM2mResponse writeRequest(Client client, String target, HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)
            throws IOException {
        Map<String, String> parameters = new HashMap<String, String>();
        String contentType = HttpFields.valueParameters(req.getContentType(), parameters);
        if ("text/plain".equals(contentType)) {
            String content = IOUtils.toString(req.getInputStream(), parameters.get("charset"));
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            return server.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));

        } else if ("application/json".equals(contentType)
                ||"application/x-www-form-urlencoded".equals(contentType)) {
//            String content = IOUtils.toString(req.getInputStream(), parameters.get("charset"));
            String content = parseRequestBody.getReqJsonContent();
//            LOG.info("content="+content);
            HttpSession session = req.getSession();
            // hook end
            LwM2mNode node = null;
//            LOG.info("target:"+content);
            try {
                node = gson.fromJson(content, LwM2mNode.class);
            } catch (JsonSyntaxException e) {
                throw new IllegalArgumentException("unable to parse json to tlv:" + e.getMessage(), e);
            }
            return server.send(client, new WriteRequest(target, node, null, true));

        } else {
            throw new IllegalArgumentException("content type " + req.getContentType()
                    + " not supported for write requests");
        }
    }
}
