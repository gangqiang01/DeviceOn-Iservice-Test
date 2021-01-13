package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.PluginsStatusBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.PluginsStatus;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.advantech.mdm.dbmger.intf.IPluginsStatusBean;
import com.auth0.jwt.internal.org.apache.commons.lang3.StringUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import com.sun.org.apache.bcel.internal.generic.LineNumberGen;
import leshan.server.mqtt.LeshanServer;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.io.IOUtils;
import org.eclipse.jetty.http.HttpFields;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.core.node.LwM2mNode;
import org.eclipse.leshan.core.node.LwM2mResource;
import org.eclipse.leshan.core.node.Value;
import org.eclipse.leshan.core.request.ContentFormat;
import org.eclipse.leshan.core.request.ReadParamRequest;
import org.eclipse.leshan.core.request.WriteRequest;
import org.eclipse.leshan.core.response.LwM2mResponse;
import org.eclipse.leshan.core.response.ValueResponse;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.request.ResourceAccessException;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.servlet.json.*;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.eclipse.leshan.standalone.utils.PluginsBatchScheduleContext;
import org.eclipse.leshan.standalone.utils.UsbUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.net.URLDecoder;
import java.util.*;

/**
 * @date ：Created in 12/3/19 1:59 PM
 * @description：solution app api
 */
public class PluginsServlet extends CommonServlet {
    private String solutionAppIconDir = System.getProperty("user.dir") + "/solutionAppIcon";
    private static final Logger LOG = LoggerFactory.getLogger(PluginsServlet.class);
    private final Gson gson;
    private final LwM2mServer server;
    private final String EXTENDGETTARGET = "/40007/0/27600";
    private final String EXTENDSETTARGET = "/40007/0/27601";
    public static final int INSTALL_TIMEOUT = 15*60*1000;//1 hours = 3600*1000 ms

    final int UPDATE_STATUS_INSTALL = 0;
    final int UPDATE_STATUS_FAIL = 1;
    final int UPDATE_STATUS_SUCCESS = 2;

    public PluginsServlet(LwM2mServer server) {
        this.server = server;

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(Client.class, new ClientSerializer());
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
            case 1:
                if(path[0].equals("bypageingroup")){
                    get_1_getpluginsstatusbypageingroup(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("bypageandstatusingroup")){
                    get_1_getpluginsstatusbypageandstatusingroup(req, resp, parseRequestBody);
                    break;
                }
                else if(path[0].equals("overview")){
                    get_1_getpluginsstatusoverview(req, resp, parseRequestBody);
                    break;
                }
            case 4:
                // /clients/endPoint/LWRequest : do LightWeight M2M read request on a given client.
                get_4_readresource(req, resp, parseRequestBody);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void get_1_getpluginsstatusoverview(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String taskname = body.getReqBodyValue("taskname");
        String type = body.getReqBodyValue("type");
        if(taskname == null|| taskname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject overviewData = new JSONObject();
        IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        boolean ret1 = false;
        ret1 = pluginsStatusBean.isExistByTaskname(taskname, type);
        if (ret1 == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is not exist")).flush();
            return;
        }
        long total = pluginsStatusBean.getStatusCountByTaskname(taskname);
        long installing = pluginsStatusBean.getStatusCountByTaskname(taskname, UPDATE_STATUS_INSTALL);
        long success = pluginsStatusBean.getStatusCountByTaskname(taskname, UPDATE_STATUS_SUCCESS);
        long fail = pluginsStatusBean.getStatusCountByTaskname(taskname, UPDATE_STATUS_FAIL);
//            LOG.info("total:"+total+"installing:"+installing+"success:"+success+"fail:"+fail);
        if(total>0&& installing>= 0&& success>= 0&& fail>= 0 ){
            overviewData.put("total", total);
            overviewData.put("installing",installing);
            overviewData.put("fail", fail);
            overviewData.put("success", success);
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is not found")).flush();
            return;
        }

        resp.setContentType("application/json");
        resp.getOutputStream().write(overviewData.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getpluginsstatusbypageingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        if(groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        List<PluginsStatus> pluginsStatus = pluginsStatusBean.getStatusInGroupByPage(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), type);
        if (pluginsStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Plugins status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (PluginsStatus status: pluginsStatus) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    (status.getTs()+"") != "" &&
                    timeStamp - status.getTs() > INSTALL_TIMEOUT){
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorcode(OtaCode.ERROR_DISCARD);
                pluginsStatusBean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(pluginsStatus);
        long count = pluginsStatusBean.getStatusCountInGroup(groupname, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getpluginsstatusbypageandstatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String pstatus = body.getReqBodyValue("status");
        if(groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||pstatus == null || pstatus.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(pstatus, new TypeToken<List<Integer>>() {
        }.getType());

        IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        List<PluginsStatus> pluginsStatus = pluginsStatusBean.getStatusInGroupByPage(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList, type);
        if (pluginsStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Plugins status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (PluginsStatus status: pluginsStatus) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    (status.getTs()+"") != "" &&
                    timeStamp - status.getTs() > INSTALL_TIMEOUT){
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorcode(OtaCode.ERROR_DISCARD);
                pluginsStatusBean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(pluginsStatus);
        long count = pluginsStatusBean.getStatusCountByStatusInGroup(groupname, statusList, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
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
                ReadParamRequest request = new ReadParamRequest(target, param);
                JSONObject pluginValueJson = JSONObject.fromObject(param);
                final String actions =pluginValueJson.getString("actions");
                if(actions.equals("{'get_usb_status':true}")){
                    ValueResponse cResponse = server.send(client, request);
                    String[] list= (cResponse.getContent().toString()).split("value=");
                    String[] list1 = list[1].split(", type");
                    JSONArray jsonArray = JSONArray.fromObject(list1[0]);
                    List<UsbUtil> usbUtils = new ArrayList<UsbUtil>();
                    usbUtils = (List<UsbUtil>) JSONArray.toCollection(jsonArray, UsbUtil.class);
                    List usbList = new ArrayList();
                    for(int i = 0; i < usbUtils.size(); i++){
                        String[] usb = usbUtils.get(i).getUsb().split(":");
                        JSONObject result = new JSONObject();
                        result.put("manufacturer", usb[0]);
                        result.put("peripheral", usb[1]);
                        result.put("status", usbUtils.get(i).getStatus());
                        String manufacturer = null;
                        String peripheral = null;
                        boolean flag = true;
                        BufferedReader in = new BufferedReader(new FileReader("usb.ids"));
                        try {
                            String line = null;
                            while((line = in.readLine()) != null){
                                if(!flag && line.contains(usb[1])){
                                    peripheral = line.substring(usb[1].length()+3);
                                    result.put("peripheral", peripheral);
                                    break;
                                }else if(!(line.startsWith("\t")) && !flag){
                                    break;
                                }
                                if((line.startsWith("#") || line.startsWith("\t")) && flag){
                                    continue;
                                }else if(flag && line.contains(usb[0])){
                                    manufacturer = line.substring(usb[0].length()+2);
                                    result.put("manufacturer", manufacturer);
                                    flag = false;
                                }
                            }
                        } catch (IOException e){
                            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                            resp.getWriter().append(ResponseError.genResponseError(e.getMessage())).flush();
                        }finally {
                            try {
                                in.close();
                            } catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                        usbList.add(result);
                    }
                    resp.setContentType("application/json");
                    resp.getOutputStream().write(usbList.toString().getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_OK);
                    return;
                }else{
                    ValueResponse cResponse = server.send(client, request);
                    processDeviceResponse(resp, cResponse);
                }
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


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 1:
                if(path[0].equals("deletebygroup")){
                    post_1_deleteStatusByGroup(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("batchdelete")){
                    post_1_batchDeletePluginsStatus(req, resp, parseRequestBody);
                    break;
                }
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void post_1_batchDeletePluginsStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String psids = body.getReqBodyValue("psids");

        if(psids == null || psids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("psids is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> psidlist = this.gson.fromJson(psids, new TypeToken<List<String>>() {
            }.getType());
            for(String psidString: psidlist){
                IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
                long psid = Long.valueOf(psidString);
                isDelete = pluginsStatusBean.deleteStatusByPsid(psid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete plugins status status error")).flush();
                return;
            }
        }catch(JsonSyntaxException e){
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }catch(Exception e){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
            return;
        }
    }

    private void post_1_deleteStatusByGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        if(groupname == null|| groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(groupname);
        if(clientDevices == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Groupname error")).flush();
            return;
        }
        List<String> devIdArray = new ArrayList<>();
        for(ClientDevice clientDevice: clientDevices){
            devIdArray.add(clientDevice.getEndpoint());
        }

        IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = pluginsStatusBean.deleteStatusByDevIdArray(devIdArray, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete plugins status history by group fail")).flush();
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
            case 4:
                // eg: /52:54:4a:96:8d:c2/5/0/1 -- write value to some resource
                put_4_writevalue(req, resp, parseRequestBody);
                break;
            case 5:
                if(path[0].equals("batch")){
                    put_5_batchSetDeviceStatus(req, resp, parseRequestBody);
                    break;
                } else if(path[0].equals("repeat")){
                    put_5_repeatSetDeviceStatus(req, resp, parseRequestBody);
                    break;
                } else if(path[0].equals("batchsetthreshold")) {
                    put_5_batchSetThresholdStatus(req, resp, parseRequestBody);
                    break;
                } else if(path[0].equals("batchsetsoftwaremonitor")) {
                    put_5_batchSetSoftwareMonitorStatus(req, resp, parseRequestBody);
                    break;
                } else{
                    put_5_batchScheduleSetDeviceStatus(req, resp, parseRequestBody);
                    break;
                }

            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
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

    protected void put_5_repeatSetDeviceStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        final String value =parseRequestBody.getReqBodyValue("value");
        JSONObject pluginValueJson = JSONObject.fromObject(value);
        final String taskname =pluginValueJson.getString("taskname");
        String clientEndpoint = path[1];
        final String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/repeat/" + clientEndpoint);
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice device = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        boolean ret = false;
        boolean isChecked = true;
        int errorCode = OtaCode.NO_ERROR;
        if (device.getIsOnline() == false) {
            isChecked = false;
            errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
            PluginsStatus pluginsStatus = pluginsStatusBean.getStatus(clientEndpoint, taskname);
            pluginsStatus.setErrorcode(errorCode);
            pluginsStatus.setStatus(1);
            Date date = new Date();
            pluginsStatus.setTs(date.getTime());
            ret = pluginsStatusBean.updateStatus(pluginsStatus);
            if (!ret) {
                LOG.error("put_5_repeatSetDeviceStatus: update success status to db failed, devId=" + clientEndpoint);
            }
            return;
        }
        if (isChecked) {
            PluginsStatus pluginsStatus = pluginsStatusBean.getStatus(clientEndpoint, taskname);
            pluginsStatus.setErrorcode(errorCode);
            pluginsStatus.setStatus(0);
            Date date = new Date();
            pluginsStatus.setTs(date.getTime());
            ret = pluginsStatusBean.updateStatus(pluginsStatus);
            if (!ret) {
                LOG.error("put_5_repeatSetDeviceStatus: update success status to db failed, devId=" + clientEndpoint);
            }
        } else {
            PluginsStatus pluginsStatus = pluginsStatusBean.getStatus(clientEndpoint, taskname);
            pluginsStatus.setErrorcode(errorCode);
            pluginsStatus.setStatus(1);
            Date date = new Date();
            pluginsStatus.setTs(date.getTime());
            ret = pluginsStatusBean.updateStatus(pluginsStatus);
            if (!ret) {
                LOG.error("put_5_repeatSetDeviceStatus error: update fail status to db failed, devId=" + clientEndpoint);
            }
            return;
        }
        PluginsBatchScheduleContext pluginsBatchScheduleContext = new PluginsBatchScheduleContext(value);
        pluginsBatchScheduleContext.setEndpoint(clientEndpoint);
        pluginsBatchScheduleContext.setTaskname(taskname);
        pluginsBatchScheduleContext.setParseRequestBody(value);
        pluginsBatchScheduleContext.setTarget(target);
        if (server instanceof LeshanServer) {
            boolean setupRet = ((LeshanServer) server).getPluginsbatchScheduleQueue().offer(pluginsBatchScheduleContext);
            if (setupRet == false) {
                LOG.error("put_5_repeatSetDeviceStatus error: queue offer() fail, clientId=" + clientEndpoint);
                //isChecked = false;
            }
        } else {
            LOG.error("[put_5_repeatSetDeviceStatus] thread:server type unknown");
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;

    }

    protected void put_5_batchScheduleSetDeviceStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String value =parseRequestBody.getReqBodyValue("value");
        JSONObject pluginValueJson = JSONObject.fromObject(value);
        final String actions = pluginValueJson.getString("actions");
        final String cycle = pluginValueJson.getString("cycle");
        final String taskname =pluginValueJson.getString("taskname");
        final Long datetime = Long.valueOf(pluginValueJson.getString("time"));
        final String type;
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String gname = path[1];
        final String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/batchschedule/" + gname);
        if (gname== null|| gname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        type = StatusType.SYSTEM_SETUP_BATCH;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        final PluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        boolean ret1 = false;
        ret1 = pluginsStatusBean.isExistByTaskname(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);

        if (clientDevices == null|| clientDevices.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
            return;
        }

        final Iterator<ClientDevice> it = clientDevices.iterator();
        Thread pluginSchedule = new Thread(new Runnable() {
            @Override
            public void run() {
                while(it.hasNext()){
                    ClientDevice device = it.next();
                    String devname = device.getDevName();
                    String clientEndpoint = device.getEndpoint();

                    boolean ret = false;
                    boolean isChecked = true;
                    int errorCode = OtaCode.NO_ERROR;
                    if (device.getIsOnline() == false) {
                        isChecked = false;
                        errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
                    }
                    if (isChecked) {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        if(actions.contains("reboot")){
                            if (actions.contains("true")){
                                final String function = "Reboot Schedule";
                                pluginsStatus.setFunction(function);
                            } else {
                                final String function = "Cancel Reboot Schedule";
                                pluginsStatus.setFunction(function);
                            }
                        } else if (actions.contains("shutdown")){
                            if (actions.contains("true")){
                                final String function = "Shutdown Schedule";
                                pluginsStatus.setFunction(function);
                            } else {
                                final String function = "Cancel Shutdown Schedule";
                                pluginsStatus.setFunction(function);
                            }

                        }
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setCycle(cycle);
                        pluginsStatus.setDatetime(datetime);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(0);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setActions(actions);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchsystem_setup error: insert success status to db failed, devId=" + clientEndpoint);
                        }
                    } else {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        if(actions.contains("reboot")){
                            if (actions.contains("true")){
                                final String function = "Reboot Schedule";
                                pluginsStatus.setFunction(function);
                            } else {
                                final String function = "Cancel Reboot Schedule";
                                pluginsStatus.setFunction(function);
                            }
                        } else if (actions.contains("shutdown")){
                            if (actions.contains("true")){
                                final String function = "Shutdown Schedule";
                                pluginsStatus.setFunction(function);
                            } else {
                                final String function = "Cancel Shutdown Schedule";
                                pluginsStatus.setFunction(function);
                            }

                        }
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setCycle(cycle);
                        pluginsStatus.setDatetime(datetime);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(1);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setActions(actions);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchsystem_setup error: insert fail status to db failed, devId=" + clientEndpoint);
                        }
                        continue;
                    }
                    PluginsBatchScheduleContext pluginsBatchScheduleContext = new PluginsBatchScheduleContext(value);
                    pluginsBatchScheduleContext.setEndpoint(clientEndpoint);
                    pluginsBatchScheduleContext.setTaskname(taskname);
                    pluginsBatchScheduleContext.setParseRequestBody(value);
                    pluginsBatchScheduleContext.setTarget(target);
                    if (server instanceof LeshanServer) {
                        boolean setupRet = ((LeshanServer) server).getPluginsbatchScheduleQueue().offer(pluginsBatchScheduleContext);
                        if (setupRet == false) {
                            LOG.error("batchScheduleSetDeviceStatus error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[put_5_batchScheduleSetDeviceStatus] thread:server type unknown");
                    }
                }
            }
        });
        pluginSchedule.start();

        try{
            if(clientDevices.size()>500){
                Thread.sleep(2000);
            }else {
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

    protected void put_5_batchSetDeviceStatus(HttpServletRequest req, HttpServletResponse resp, final ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String value =parseRequestBody.getReqBodyValue("value");
        final String type;
        JSONObject pluginValueJson = JSONObject.fromObject(value);
        final String actions = pluginValueJson.getString("actions");
        final String taskname =pluginValueJson.getString("taskname");
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String gname = path[1];
        final String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/batch/" + gname);
        if (gname== null|| gname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        type = StatusType.SYSTEM_SETUP_BATCH;
        final PluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        boolean ret1 = false;
        ret1 = pluginsStatusBean.isExistByTaskname(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);

        if (clientDevices == null|| clientDevices.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
            return;
        }

        final Iterator<ClientDevice> it = clientDevices.iterator();
        Thread pluginSetup = new Thread(new Runnable() {
            @Override
            public void run() {
                while(it.hasNext()){
                    ClientDevice device = it.next();
                    String devname = device.getDevName();
                    String clientEndpoint = device.getEndpoint();

                    boolean ret = false;
                    boolean isChecked = true;
                    int errorCode = OtaCode.NO_ERROR;
                    if (device.getIsOnline() == false) {
                        isChecked = false;
                        errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
                    }
                    if (isChecked) {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        if(actions.contains("reboot")){
                            final String function = "Reboot Now";
                            pluginsStatus.setFunction(function);

                        } else if (actions.contains("shutdown")){
                            final String function = "Shutdown Now";
                            pluginsStatus.setFunction(function);
                        } else if (actions.contains("brightness")){
                            final String function = "Set Brightness";
                            pluginsStatus.setFunction(function);
                        } else if (actions.contains("audio")){
                            final String function = "Set Audio";
                            pluginsStatus.setFunction(function);
                        }
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(0);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setActions(actions);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchsystem_setup error: insert success status to db failed, devId=" + clientEndpoint);
                        }
                    } else {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        if(actions.contains("reboot")){
                            final String function = "Reboot Now";
                            pluginsStatus.setFunction(function);

                        } else if (actions.contains("shutdown")){
                            final String function = "Shutdown Now";
                            pluginsStatus.setFunction(function);
                        } else if (actions.contains("brightness")){
                            final String function = "Set Brightness";
                            pluginsStatus.setFunction(function);
                        } else if (actions.contains("audio")){
                            final String function = "Set Audio";
                            pluginsStatus.setFunction(function);
                        }
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(1);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setActions(actions);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchsystem_setup error: insert fail status to db failed, devId=" + clientEndpoint);
                        }
                        continue;
                    }
                    PluginsBatchScheduleContext pluginsBatchScheduleContext = new PluginsBatchScheduleContext(value);
                    pluginsBatchScheduleContext.setEndpoint(clientEndpoint);
                    pluginsBatchScheduleContext.setTaskname(taskname);
                    pluginsBatchScheduleContext.setParseRequestBody(value);
                    pluginsBatchScheduleContext.setTarget(target);
                    if (server instanceof LeshanServer) {
                        boolean setupRet = ((LeshanServer) server).getPluginsbatchScheduleQueue().offer(pluginsBatchScheduleContext);
                        if (setupRet == false) {
                            LOG.error("batchSetDeviceStatus error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[put_5_batchSetDeviceStatus] thread:server type unknown");
                    }
                }
            }
        });
        pluginSetup.start();

        try{
            if(clientDevices.size()>500){
                Thread.sleep(2000);
            }else {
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

    protected void put_5_batchSetThresholdStatus(HttpServletRequest req, HttpServletResponse resp, final ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String value =parseRequestBody.getReqBodyValue("value");
        final String type;
        final String function;
        JSONObject pluginValueJson = JSONObject.fromObject(value);
        final String taskname =pluginValueJson.getString("taskname");
        final String actions = pluginValueJson.getString("actions");
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String gname = path[1];
        final String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/batchsetthreshold/" + gname);
        if (gname== null|| gname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        type = StatusType.SOFTWARE_MONITOR_BATCH;
        function = StatusType.SETTHRESHOLD;
        final PluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        boolean ret1 = false;
        ret1 = pluginsStatusBean.isExistByTaskname(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);

        if (clientDevices == null|| clientDevices.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
            return;
        }

        final Iterator<ClientDevice> it = clientDevices.iterator();
        Thread pluginSetup = new Thread(new Runnable() {
            @Override
            public void run() {
                while(it.hasNext()){
                    ClientDevice device = it.next();
                    String devname = device.getDevName();
                    String clientEndpoint = device.getEndpoint();

                    boolean ret = false;
                    boolean isChecked = true;
                    int errorCode = OtaCode.NO_ERROR;
                    if (device.getIsOnline() == false) {
                        isChecked = false;
                        errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
                    }
                    if (isChecked) {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        pluginsStatus.setActions(actions);
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(0);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setFunction(function);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchSetThresholdStatus error: insert success status to db failed, devId=" + clientEndpoint);
                        }
                    } else {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        pluginsStatus.setActions(actions);
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(1);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setFunction(function);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchSetThresholdStatus error: insert fail status to db failed, devId=" + clientEndpoint);
                        }
                        continue;
                    }
                    PluginsBatchScheduleContext pluginsBatchScheduleContext = new PluginsBatchScheduleContext(value);
                    pluginsBatchScheduleContext.setEndpoint(clientEndpoint);
                    pluginsBatchScheduleContext.setTaskname(taskname);
                    pluginsBatchScheduleContext.setParseRequestBody(value);
                    pluginsBatchScheduleContext.setTarget(target);
                    if (server instanceof LeshanServer) {
                        boolean setupRet = ((LeshanServer) server).getPluginsbatchScheduleQueue().offer(pluginsBatchScheduleContext);
                        if (setupRet == false) {
                            LOG.error("batchSetThresholdStatus error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[put_5_batchSetThresholdStatus] thread:server type unknown");
                    }
                }
            }
        });
        pluginSetup.start();

        try{
            if(clientDevices.size()>500){
                Thread.sleep(2000);
            }else {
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

    protected void put_5_batchSetSoftwareMonitorStatus(HttpServletRequest req, HttpServletResponse resp, final ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String value =parseRequestBody.getReqBodyValue("value");
        final String type;
        final String function;
        JSONObject pluginValueJson = JSONObject.fromObject(value);
        final String taskname =pluginValueJson.getString("taskname");
        final String actions = pluginValueJson.getString("actions");
        final String pkgname = pluginValueJson.getString("pkgname");
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        String gname = path[1];
        final String target = org.apache.commons.lang.StringUtils.removeStart(req.getPathInfo(), "/batchsetsoftwaremonitor/" + gname);
        if (gname== null|| gname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        type = StatusType.SOFTWARE_MONITOR_BATCH;
        function = StatusType.SETMONITOR;
        final PluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        boolean ret1 = false;
        ret1 = pluginsStatusBean.isExistByTaskname(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);

        if (clientDevices == null|| clientDevices.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
            return;
        }

        final Iterator<ClientDevice> it = clientDevices.iterator();
        Thread pluginSetup = new Thread(new Runnable() {
            @Override
            public void run() {
                while(it.hasNext()){
                    ClientDevice device = it.next();
                    String devname = device.getDevName();
                    String clientEndpoint = device.getEndpoint();

                    boolean ret = false;
                    boolean isChecked = true;
                    int errorCode = OtaCode.NO_ERROR;
                    if (device.getIsOnline() == false) {
                        isChecked = false;
                        errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
                    }
                    if (isChecked) {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        pluginsStatus.setActions(actions);
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(0);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setFunction(function);
                        pluginsStatus.setPkgname(pkgname);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchSetSoftwareMonitorStatus error: insert success status to db failed, devId=" + clientEndpoint);
                        }
                    } else {
                        PluginsStatus pluginsStatus = new PluginsStatus();
                        pluginsStatus.setActions(actions);
                        pluginsStatus.setDevname(devname);
                        pluginsStatus.setEndpoint(clientEndpoint);
                        pluginsStatus.setErrorcode(errorCode);
                        pluginsStatus.setTaskname(taskname);
                        pluginsStatus.setStatus(1);
                        pluginsStatus.setTarget(target);
                        pluginsStatus.setType(type);
                        pluginsStatus.setFunction(function);
                        pluginsStatus.setPkgname(pkgname);
                        Date date = new Date();
                        pluginsStatus.setTs(date.getTime());
                        ret = pluginsStatusBean.insertPluginsStatus(pluginsStatus);
                        if (!ret) {
                            LOG.error("batchSetSoftwareMonitorStatus: insert fail status to db failed, devId=" + clientEndpoint);
                        }
                        continue;
                    }
                    PluginsBatchScheduleContext pluginsBatchScheduleContext = new PluginsBatchScheduleContext(value);
                    pluginsBatchScheduleContext.setEndpoint(clientEndpoint);
                    pluginsBatchScheduleContext.setTaskname(taskname);
                    pluginsBatchScheduleContext.setParseRequestBody(value);
                    pluginsBatchScheduleContext.setTarget(target);
                    if (server instanceof LeshanServer) {
                        boolean setupRet = ((LeshanServer) server).getPluginsbatchScheduleQueue().offer(pluginsBatchScheduleContext);
                        if (setupRet == false) {
                            LOG.error("batchSetSoftwareMonitorStatus error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[put_5_batchSetSoftwareMonitorStatus] thread:server type unknown");
                    }
                }
            }
        });
        pluginSetup.start();

        try{
            if(clientDevices.size()>500){
                Thread.sleep(2000);
            }else {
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

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = org.apache.commons.lang.StringUtils.split(req.getPathInfo(), '/');
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        String func = null;
        switch (length) {
            case 1:
                delete_1_pluginsstatusbyid(req, resp);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_1_pluginsstatusbyid(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        long psid = Long.valueOf(path[0]);
        IPluginsStatusBean pluginsStatusBean = new PluginsStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = pluginsStatusBean.deleteStatusByPsid(psid);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete plugins status history fail")).flush();
            return;
        }
    }


    private void processDeviceResponse(HttpServletResponse resp, LwM2mResponse cResponse) throws IOException {
        String response = null;
        if (cResponse == null) {
            response = ResponseError.genResponseError("Request timeout");
        } else {
            if(cResponse.getCode().equals(org.eclipse.leshan.ResponseCode.NOT_FOUND)){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("The current version of the client does not support this function")).flush();
                return;
            }
            response = this.gson.toJson(cResponse);
        }
        resp.setContentType("application/json");
        resp.getOutputStream().write(response.getBytes());
        resp.setStatus(HttpServletResponse.SC_OK);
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
            LOG.info("content="+content);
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
