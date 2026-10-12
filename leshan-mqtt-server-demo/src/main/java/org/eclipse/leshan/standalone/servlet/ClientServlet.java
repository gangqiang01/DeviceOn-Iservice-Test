/*******************************************************************************
 * Copyright (c) 2013-2015 Sierra Wireless and others.
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v1.0 which accompany this distribution.
 *
 * The Eclipse Public License is available at
 *    http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 *    http://www.eclipse.org/org/documents/edl-v10.html.
 *
 * Contributors:
 *     Sierra Wireless - initial API and implementation
 *******************************************************************************/
package org.eclipse.leshan.standalone.servlet;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import javax.management.StringValueExp;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.advantech.mdm.dbmger.bean.*;
import com.advantech.mdm.dbmger.entity.*;

import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.advantech.mdm.dbmger.intf.IDeviceInstallAppStatusBean;

import com.advantech.mdm.dbmger.intf.*;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.Response;
import com.ibm.mqttv3.binding.ResponseError;
import leshan.server.mqtt.LeshanServer;
import leshan.server.mqtt.impl.ClientManager;
import leshan.server.mqtt.impl.SimpleMqttClient;
import net.sf.json.JSON;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.http.HttpFields;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.core.node.LwM2mNode;
import org.eclipse.leshan.core.node.LwM2mObjectInstance;
import org.eclipse.leshan.core.node.LwM2mResource;
import org.eclipse.leshan.core.node.Value;
import org.eclipse.leshan.core.request.*;
import org.eclipse.leshan.core.response.LwM2mResponse;
import org.eclipse.leshan.core.response.ValueResponse;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.request.ResourceAccessException;
import org.eclipse.leshan.standalone.grpcImpl.GrpcImpl;
import org.eclipse.leshan.standalone.heartBeat.IBMCMaintain;
import org.eclipse.leshan.standalone.heartBeat.Maintain;
import org.eclipse.leshan.standalone.servlet.constant.DefaultType;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.servlet.json.*;
import org.eclipse.leshan.standalone.servlet.log.MqttMessageTracer;
import org.eclipse.leshan.standalone.utils.*;
import org.eclipse.leshan.standalone.webssh.service.WebSSHService;
import org.eclipse.leshan.standalone.webssh.service.impl.WebSSHServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import com.advantech.mdm.dbmger.intf.IDeviceUpgradeStatusBean;


import com.codahale.metrics.Slf4jReporter;
import com.codahale.metrics.MetricRegistry;
import com.codahale.metrics.Timer;
import static com.codahale.metrics.MetricRegistry.name;
import static leshan.server.mqtt.LeshanServer.getBlobInfo;
import static org.eclipse.leshan.standalone.servlet.constant.StatusType.*;

/**
 * Service HTTP REST API calls.
 */
public class ClientServlet extends CommonServlet {
    private static Map<String, String> agentLogStatus = new HashMap<>();
    private static Map<String, Integer> batchStatusTotal = new HashMap<>();
    private static Map<String, Integer> batchStatusCount = new HashMap<>();
    private static final Logger LOG = LoggerFactory.getLogger(ClientServlet.class);

    private final String BSP_DEPLOY_NAME = "sysbsp";

    private static final long serialVersionUID = 1L;

    private final LwM2mServer server;

    private final Gson gson;

    private String screenShotDir = System.getProperty("user.dir") + "/screenShot";
    private String agentLogDir = System.getProperty("user.dir")+"/agentLog";

    private static final MetricRegistry metrics = new MetricRegistry();
    final Slf4jReporter reporter = Slf4jReporter.forRegistry(metrics)
            .outputTo(LoggerFactory.getLogger(ClientServlet.class))
            .convertRatesTo(TimeUnit.SECONDS)
            .convertDurationsTo(TimeUnit.MILLISECONDS)
            .build();
    private static final Timer requests = metrics.timer(name(ClientServlet.class, "ClientServlet"));

    public ClientServlet(LwM2mServer server) {
        this.server = server;

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(Client.class, new ClientSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(ClientDevice.class, new ClientDeviceSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mResponse.class, new ResponseSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeSerializer());
        gsonBuilder.registerTypeHierarchyAdapter(LwM2mNode.class, new LwM2mNodeDeserializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();

        //reporter.start(3, TimeUnit.SECONDS);
    }

    private void get_1_onlinedevicecount(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        JSONObject result = new JSONObject();
        Long count = clientDeviceBean.getOnlineClientDeviceCount();
        result.put("count", count);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        //context.stop();
        return;
    }
    private void get_0_alldevices(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Collection<Client> clients = server.getClientRegistry().allClients();
        String json = this.gson.toJson(clients.toArray(new Client[] {}));
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        //context.stop();
        return;
    }
    private void get_1_devicesbygroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String gname = parseRequestBody.getReqBodyValue("name");
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
        if(clientDevices == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Groupname error")).flush();
            return;
        }
        String json = this.gson.toJson(clientDevices);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_onlinedevicebygroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String gname = parseRequestBody.getReqBodyValue("gname");
        if(gname.equals("")|| gname == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice[] clientDevices = clientDeviceBean.getClientDeviceAliveAllByGroup(gname);

        String json = this.gson.toJson(clientDevices);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesbylikename(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String devname = parseRequestBody.getReqBodyValue("name");
        ClientDevice[] deviceArray = null;
        IClientDeviceBean deviceServer = new ClientDeviceBean();
        if(devname == null || devname.equals("")){
            deviceArray = deviceServer.getClientDeviceAll();
        }else{
            deviceArray = deviceServer.getClientDeviceLikeName(devname);
        }


        if(deviceArray == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesbylikenameByGname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String devname = parseRequestBody.getReqBodyValue("name");
        String groupname = parseRequestBody.getReqBodyValue("gname");
        if(groupname.equals("")|| groupname == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IDeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(groupname);
        if(deviceGroup != null){
            ClientDevice[] deviceArray = null;
            if(devname.equals("")|| devname == null){
                ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
                List<ClientDevice> deviceList = clientDeviceBean.getClientDeviceAllByGroup(groupname);
                deviceArray = (ClientDevice[])deviceList.toArray(new ClientDevice[0]);

            }else{
                long gid = deviceGroup.getGid();
                IClientDeviceBean deviceServer = new ClientDeviceBean();
                deviceArray = deviceServer.getClientDeviceLikeNameInGroup(gid, devname);
            }
            if(deviceArray == null){
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Groupname error")).flush();
                return;
            }
            
            String json = this.gson.toJson(deviceArray);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
    }

    private void get_1_deviceinfo(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        Client client = server.getClientRegistry().get(clientEndpoint);
        if (client != null) {
            resp.setContentType("application/json");
            resp.getOutputStream().write(this.gson.toJson(client).getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
        } else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
        }
        return;
    }
    private void get_4_readresource(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
//        if(!clientDeviceBean.isOnlineClientDeviceByEp(clientEndpoint)){
//            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
//            return;
//        }
        try {
            String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                String param = parseRequestBody.getReqJsonContent();
                LwM2mResponse cResponse = null;
                if(!StringUtils.isBlank(param)){
                    ReadParamRequest request = new ReadParamRequest(target, param);
                    cResponse = server.send(client, request);
                }else{
                    ReadRequest request = new ReadRequest(target);
                    cResponse = server.send(client, request);
                }
                processDeviceResponse(resp, cResponse,  "get");

            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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
    /**
     * {@inheritDoc}
     */

    private void get_1_devicesbypage(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        ClientDevice[] deviceArray = null;

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        deviceArray = clientDeviceBean.getClientDeviceByPage(Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCount();
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);

        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_devicesbypageandstatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        deviceArray = clientDeviceBean.getClientDeviceByPageAndStatus(Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        long count = clientDeviceBean.getClientDeviceCountByStatus(statusList);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }
    private void get_1_devicesbypageandkeywords(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String keywords = body.getReqBodyValue("keywords");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
            ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        long count = -1;
        if(keywords == null || keywords.equals("")){
            deviceArray = clientDeviceBean.getClientDeviceByPage(Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = clientDeviceBean.getClientDeviceCount();
        }else{
            deviceArray = clientDeviceBean.getClientDeviceByPageAndKeywords(keywords, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = clientDeviceBean.getClientDeviceCountByKeywords(keywords);
        }
        
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_devicesbypageandkeywordsingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String keywords = body.getReqBodyValue("keywords");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(gname == null|| gname.equals("")
            ||currentpage == null || currentpage.equals("")
            ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();

        long count = -1;
        if(keywords == null || keywords.equals("")){
            deviceArray = clientDeviceBean.getClientDeviceByPageInGroup(gid, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = clientDeviceBean.getClientDeviceCountInGroup(gid);
        }else{
            deviceArray = clientDeviceBean.getClientDeviceByPageAndKeywordsInGroup(gid ,keywords, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = clientDeviceBean.getClientDeviceCountByKeywordsInGroup(gid, keywords);
        }

        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesbypageandstatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(gname == null|| gname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();

        deviceArray = clientDeviceBean.getClientDeviceByPageAndStatusInGroup(gid, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        long count = clientDeviceBean.getClientDeviceCountByStatusInGroup(gid, statusList);

        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }

        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesbypageandhardwarestatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(gname == null|| gname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Long> statusList = this.gson.fromJson(status, new TypeToken<List<Long>>() {
        }.getType());
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();

        deviceArray = clientDeviceBean.getClientDeviceByPageAndHardwareStatusInGroup(gid, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        long count = clientDeviceBean.getClientDeviceCountByHardwareStatusInGroup(gid, statusList);

        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }

        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesbypageandsoftwarestatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(gname == null|| gname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Long> statusList = this.gson.fromJson(status, new TypeToken<List<Long>>() {
        }.getType());
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();

        deviceArray = clientDeviceBean.getClientDeviceByPageAndSoftwareStatusInGroup(gid, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        long count = clientDeviceBean.getClientDeviceCountBySoftwareStatusInGroup(gid, statusList);

        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }

        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesbypageingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        if(gname == null|| gname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();


        deviceArray = clientDeviceBean.getClientDeviceByPageInGroup(gid, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountInGroup(gid);


        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_classifyDeviceByStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        IClientDeviceBean deviceServer = new ClientDeviceBean();
        List<Object[]> alllist = deviceServer.getClientDeviceFieldAll();
        if(alllist == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get device error")).flush();
            return;
        }
        final Iterator<Object[]>  it = alllist.iterator();
        JSONArray onlineArray = new JSONArray();
        JSONArray offlineArray = new JSONArray();
        JSONObject online = new JSONObject();
        JSONObject offline = new JSONObject();

        while (it.hasNext()){
            Object[] deviceInfo = it.next();
            if(Boolean.valueOf(deviceInfo[2].toString())){
                online.put("endpoint", deviceInfo[0].toString());
                online.put("devName", deviceInfo[1].toString());
                onlineArray.add(online);
            }else{
                offline.put("endpoint", deviceInfo[0].toString());
                offline.put("devName", deviceInfo[1].toString());
                offlineArray.add(offline);
            }
        }

        JSONObject result = new JSONObject();
        result.put("offline",offlineArray);
        result.put("online",onlineArray);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_classifyDeviceByStatusInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        IClientDeviceBean deviceServer = new ClientDeviceBean();
        String gname = body.getReqBodyValue("groupname");
        if(gname.equals("")|| gname == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Object[]> alllist = deviceServer.getClientDeviceFieldAllByGroup(gname);
        if(alllist == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get device error")).flush();
            return;
        }
        final Iterator<Object[]>  it = alllist.iterator();
        JSONArray onlineArray = new JSONArray();
        JSONArray offlineArray = new JSONArray();
        JSONObject online = new JSONObject();
        JSONObject offline = new JSONObject();

        while (it.hasNext()){
            Object[] deviceInfo = it.next();
            String devicename = "";
            if(Boolean.valueOf(deviceInfo[2].toString())){
                if(deviceInfo[1] != null){
                    devicename = deviceInfo[1].toString();
                }
                online.put("endpoint", deviceInfo[0].toString());
                online.put("devName", devicename);
                online.put("os", deviceInfo[3].toString());
                onlineArray.add(online);
            }else{
                if(deviceInfo[1] != null){
                    devicename = deviceInfo[1].toString();
                }
                offline.put("endpoint", deviceInfo[0].toString());
                offline.put("devName", devicename);
                offline.put("os", deviceInfo[3].toString());
                offlineArray.add(offline);
            }
        }

        JSONObject result = new JSONObject();
        result.put("offline",offlineArray);
        result.put("online",onlineArray);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_screenImagePkg(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body)  throws ServletException, IOException {
        String taskname = body.getReqBodyValue("taskname");
        if(StringUtils.isEmpty(taskname)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        FileInputStream fileInputStream = null;
        File imageFile = null;
        File imagePkgFile = null;
        try{
            String screenImagePath = screenShotDir+"/"+ taskname;
            String ScreenImagePkgPath = screenShotDir+"/"+ taskname+".zip";
            boolean res = FileUtil.zipDirectory(screenImagePath, ScreenImagePkgPath);
            if(res == false){
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Failed to package screenshots.")).flush();
                return;
            }
            imageFile = new File(screenImagePath);
            imagePkgFile = new File(ScreenImagePkgPath);
            fileInputStream = new FileInputStream(ScreenImagePkgPath);
            byte[] buffer = new byte[4096];
            int bytesRead;
            OutputStream os = resp.getOutputStream();
            while ((bytesRead = fileInputStream.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + imagePkgFile.getName() + "\"");
            resp.setContentLength((int) imagePkgFile.length());
            resp.setStatus(HttpServletResponse.SC_OK);
        }catch(IOException ex){
            ex.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Reading screen package error")).flush();
        }catch (Exception e){
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Get screen package error")).flush();
        }finally{
            if(fileInputStream != null){
                fileInputStream.close();
            }
            final File iFile = imageFile;
            final File pkgFile = imagePkgFile;
            Thread thread = new Thread() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(1000* 60 *10);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    if(iFile.exists()){
                        iFile.delete();
                    }
                    if(pkgFile.exists()){
                        pkgFile.delete();
                    }
                }
            };
            thread.start();
        }
    }
    private void get_1_screenshotimg(HttpServletRequest req, HttpServletResponse resp, String endpoint)  throws ServletException, IOException {

        if(endpoint == null || endpoint.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String ep = endpoint.replaceAll(":", "");
        FileInputStream fileInputStream = null;
        String filename = ep+".jpg";
//        if(!new File(screenShotDir+"/"+ filename.toLowerCase()).exists()){
//            filename = ep+ ".png";
//        }
        try{
            File file = new File(screenShotDir+"/"+ filename.toLowerCase());
            fileInputStream = new FileInputStream(screenShotDir+"/"+ filename.toLowerCase());
            int i = fileInputStream.available();
            byte data[]=new byte[i];
            fileInputStream.read(data);
            resp.setContentType("image/jpg");
            resp.getOutputStream().write(data);
            resp.setStatus(HttpServletResponse.SC_OK);
            if(file.exists()){
                file.delete();
            }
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
        resp.getWriter().format(ResponseError.genResponseError("Get screen image error")).flush();
        return;
    }

    private void get_1_agentLog(HttpServletRequest req, HttpServletResponse resp, String endpoint, ParseRequestBody body)  throws ServletException, IOException {
        String filename = body.getReqBodyValue("filename");
        if(StringUtils.isBlank(endpoint)|| StringUtils.isBlank(filename)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        String ep = endpoint.replaceAll(":", "").toLowerCase();
        FileInputStream fileInputStream = null;
        String logPath = agentLogDir+"/"+ ep+".zip";
        String enfilename = new String(filename.getBytes(), "ISO-8859-1");
        try{
            fileInputStream = new FileInputStream(logPath);
            int i = fileInputStream.available();
            byte data[]=new byte[i];
            fileInputStream.read(data);
            resp.setHeader("content-type", "application/octet-stream");
            resp.setContentType("application/x-download");
            resp.setHeader("Content-Disposition", "attachment;filename="+enfilename);
            resp.getOutputStream().write(data);
            resp.setStatus(HttpServletResponse.SC_OK);
            File logFile = new File(logPath);
            if(logFile.exists()){
                logFile.delete();
            }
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
        resp.getWriter().format(ResponseError.genResponseError("Get log file error")).flush();
        return;
    }
//deviceon
    private void get_1_logStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body)  throws ServletException, IOException {
        String actionId = body.getReqBodyValue("actionId");
        if(StringUtils.isBlank(actionId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject res = new JSONObject();
        LOG.info("actionId:"+actionId+",logStatus:"+agentLogStatus);
        if(!agentLogStatus.containsKey(actionId)){
            res.put("result", "running");
            res.put("actionId", actionId);
        }else{
            String result = agentLogStatus.get(actionId);
            if(result.equals("success")){
                res.put("result", "success");
                res.put("actionId", actionId);
                agentLogStatus.remove(actionId);
            }else{
                res.put("result", "running");
                res.put("actionId", actionId);
            }
        }
        resp.setContentType("application/json");
        resp.getOutputStream().write(res.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
    }
    private void get_1_agent_common_Log(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body)  throws ServletException, IOException {
        String type = body.getReqBodyValue("type");
        String value = body.getReqBodyValue("value");
        String clientId = body.getReqBodyValue("clientId");
        String filename = body.getReqBodyValue("filename");
        if(StringUtils.isEmpty(type)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        String devicename = clientDeviceBean.getDevnameByDevId(clientId);
        String ep = clientId.replaceAll(":", "").toLowerCase();
        String logPath = "";
        if(type.equals("system")){
            logPath = agentLogDir+"/"+ ep+"_system_log.zip";
        }else if(type.equals("app")){
            if(StringUtils.isEmpty(value)){
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Parameter value cannot be empty")).flush();
                return;
            }
//            c400ad505f33_app_webchat_log.zip
            logPath = agentLogDir+"/"+ ep+"_app"+"_"+value.toLowerCase()+"_log.zip";
        }else if(type.equals("network")){
            logPath = agentLogDir+"/"+ ep+"_network_log.zip";
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter type error")).flush();
            return;
        }
        if(!new File(logPath).exists()){
            LOG.info("logPath:"+logPath);
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("The log file does not exist")).flush();
            return;
        }

        FileInputStream fileInputStream = null;
        String enfilename = new String(filename.getBytes(), "ISO-8859-1");
        try{
            fileInputStream = new FileInputStream(logPath);
            int i = fileInputStream.available();
            byte data[]=new byte[i];
            fileInputStream.read(data);
            resp.setHeader("content-type", "application/octet-stream");
            resp.setContentType("application/x-download");
            resp.setHeader("Content-Disposition", "attachment;filename="+enfilename);
            resp.getOutputStream().write(data);
            resp.setStatus(HttpServletResponse.SC_OK);
            final File logfile = new File(logPath);
            Thread thread = new Thread() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(1000* 60 *10);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    logfile.delete();
                }
            };
            thread.start();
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
        resp.getWriter().format(ResponseError.genResponseError("Get log error")).flush();
        return;
    }

    //get devices by os
    private void get_1_classifyDeviceByStatusAndOsInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        IClientDeviceBean deviceServer = new ClientDeviceBean();
        String gname = body.getReqBodyValue("groupname");
        String os = body.getReqBodyValue("os");
        if(gname.equals("")|| gname == null
                ||os.equals("")||os == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Object[]> alllist = deviceServer.getClientDeviceFieldAllByGroupAndOs(gname, os);
        if(alllist == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get device error")).flush();
            return;
        }
        final Iterator<Object[]>  it = alllist.iterator();
        JSONArray onlineArray = new JSONArray();
        JSONArray offlineArray = new JSONArray();
        JSONObject online = new JSONObject();
        JSONObject offline = new JSONObject();

        while (it.hasNext()){
            Object[] deviceInfo = it.next();
            if(Boolean.valueOf(deviceInfo[2].toString())){
                online.put("endpoint", deviceInfo[0].toString());
                online.put("devName", deviceInfo[1].toString());
                online.put("os", deviceInfo[3].toString());
                onlineArray.add(online);
            }else{
                offline.put("endpoint", deviceInfo[0].toString());
                offline.put("devName", deviceInfo[1].toString());
                offline.put("os", deviceInfo[3].toString());
                offlineArray.add(offline);
            }
        }

        JSONObject result = new JSONObject();
        result.put("offline",offlineArray);
        result.put("online",onlineArray);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getOnlineDeviceByOsInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String gname = parseRequestBody.getReqBodyValue("gname");
        String os = parseRequestBody.getReqBodyValue("os");
        if(gname.equals("")|| gname == null
        ||os.equals("")||os == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice[] clientDevices = clientDeviceBean.getClientDeviceAliveAllByGroupAndOs(gname, os);
        String json = this.gson.toJson(clientDevices);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_devicesByPageAndOs(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String os = body.getReqBodyValue("os");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
        ||os == null|| os.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        deviceArray = clientDeviceBean.getClientDeviceByPageAndOs(os, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountByOs(os);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }
    private void get_1_devicesByPageAndStatusAndOs(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String os = body.getReqBodyValue("os");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")
                ||os == null|| os.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        deviceArray = clientDeviceBean.getClientDeviceByPageAndOsAndStatus(os, statusList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountByOsAndStatus(os, statusList);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }

    private void get_1_devicesByPageAndOsInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String os = body.getReqBodyValue("os");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||os == null|| os.equals("")
        ||gname == null|| gname.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();
        deviceArray = clientDeviceBean.getClientDeviceByPageAndOsInGroup(gid, os, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountByOsInGroup(gid, os);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }
    private void get_1_devicesByPageAndStatusAndOsInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String os = body.getReqBodyValue("os");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")
                ||os == null|| os.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();
        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        deviceArray = clientDeviceBean.getClientDeviceByPageAndOsAndStatusInGroup(gid, os, statusList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountByOsAndStatusInGroup(gid, os, statusList);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }

    private void get_1_devicesByPageAndBindStatusAndOs(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String os = body.getReqBodyValue("os");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")
                ||os == null|| os.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        deviceArray = clientDeviceBean.getClientDeviceByPageAndOsAndBindStatus(os, statusList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountByOsAndBindStatus(os, statusList);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }
    private void get_1_devicesByPageAndBindStatusAndOsInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String os = body.getReqBodyValue("os");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")
                ||os == null|| os.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();
        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        deviceArray = clientDeviceBean.getClientDeviceByPageAndOsAndBindStatusInGroup(gid, os, statusList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCountByOsAndBindStatusInGroup(gid, os, statusList);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }
    private void get_1_devicesByPageAndBindStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        deviceArray = clientDeviceBean.getClientDeviceByPageAndBindStatus(Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        long count = clientDeviceBean.getClientDeviceCountByBindStatus(statusList);
        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;

    }

    private void get_1_devicesByPageAndBindStatusInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String gname = body.getReqBodyValue("groupname");
        ClientDevice[] deviceArray = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        if(gname == null|| gname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Boolean> statusList = this.gson.fromJson(status, new TypeToken<List<Boolean>>() {
        }.getType());
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupBean.getDeviceGroupByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Group name error")).flush();
            return;
        }
        long gid = deviceGroup.getGid();

        deviceArray = clientDeviceBean.getClientDeviceByPageAndBindStatusInGroup(gid, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        long count = clientDeviceBean.getClientDeviceCountByBindStatusInGroup(gid, statusList);

        if (deviceArray == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }

        String json = this.gson.toJson(deviceArray);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesWithSubDevice(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        List<ClientDevice> deviceList = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        deviceList = clientDeviceBean.getClientDeviceAllByIthingsEnable("true");
        String json = this.gson.toJson(deviceList);
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_devicesWithSubDeviceByGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupName = body.getReqBodyValue("groupName");
        List<ClientDevice> deviceList = null;
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        deviceList = clientDeviceBean.getClientDeviceAllByIthingsEnableAndGroup("true", groupName);
        String json = this.gson.toJson(deviceList);
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_alldevicestatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body)  throws ServletException, IOException {
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        JSONObject result1 = new JSONObject();
        JSONObject result2 = new JSONObject();
        List list = new ArrayList();
        Long onlinecount = clientDeviceBean.getOnlineClientDeviceCount();
        Long totalcount = clientDeviceBean.getClientDeviceCount();
        Long offlinecount = totalcount - onlinecount;
        result1.put("value", onlinecount);
        result1.put("name", "online");
        result2.put("value", offlinecount);
        result2.put("name", "offline");
        list.add(result1);
        list.add(result2);
        resp.setContentType("application/json");
        resp.getOutputStream().write(list.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        //context.stop();
        return;
    }
    private void get_1_alldevicesos(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body)  throws ServletException, IOException {
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        JSONObject result1 = new JSONObject();
        JSONObject result2 = new JSONObject();
        JSONObject result3 = new JSONObject();
        List list = new ArrayList();
        Long androidcount = clientDeviceBean.getClientDevicesOsCount("android");
        Long linuxcount = clientDeviceBean.getClientDevicesOsCount("linux");
        Long windowscount = clientDeviceBean.getClientDevicesOsCount("windows");
        result1.put("value", androidcount);
        result1.put("name", "android");
        result2.put("value", linuxcount);
        result2.put("name", "linux");
        result3.put("value", windowscount);
        result3.put("name", "windows");
        list.add(result1);
        list.add(result2);
        list.add(result3);
        resp.setContentType("application/json");
        resp.getOutputStream().write(list.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        //context.stop();
        return;
    }
    private void get_1_onlinedeviceabnormalstatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body)  throws ServletException, IOException {
        IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        JSONObject result1 = new JSONObject();
        JSONObject result2 = new JSONObject();
        JSONObject result3 = new JSONObject();
        List list = new ArrayList();
        Long warningcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(2);
        Long errorcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(1);
        Long normalcount = clientDeviceBean.getOnlineClientDeviceAbnormalStatusCount(0);
        result1.put("value", normalcount);
        result1.put("name", "normal");
        result2.put("value", warningcount);
        result2.put("name", "warning");
        result3.put("value", errorcount);
        result3.put("name", "error");
        list.add(result1);
        list.add(result2);
        list.add(result3);
        resp.setContentType("application/json");
        resp.getOutputStream().write(list.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        //context.stop();
        return;
    }
    private void get_1_devicesByPageAnCondition(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice[] devices = clientDeviceBean.getClientDeviceByPage(Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = clientDeviceBean.getClientDeviceCount();
        String json = this.gson.toJson(devices);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //Timer.Context context = requests.time();
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 0:
                // / : all registered clients
                get_0_alldevices(req, resp);
                break;
            case 1:
                // get devices by groupname
                if(path[0].equals("byPageAndCondition")){
                    get_1_devicesByPageAnCondition(req, resp, parseRequestBody);
                    break;
                }
                else if(path[0].equals("bygroupname")){
                    get_1_devicesbygroup(req, resp, parseRequestBody);
                }
                else if(path[0].equals("alldevicestatus")){
                    get_1_alldevicestatus(req, resp, parseRequestBody);
                }
                else if(path[0].equals("alldevicesos")){
                    get_1_alldevicesos(req, resp, parseRequestBody);
                }
                else if(path[0].equals("onlinedeviceabnormalstatus")){
                    get_1_onlinedeviceabnormalstatus(req, resp, parseRequestBody);
                }
                // get devices by likename
                else if(path[0].equals("likename")){
                    get_1_devicesbylikename(req, resp, parseRequestBody);
                }
                //get devices by likename in group
                else if(path[0].equals("likenamebygname")){
                    get_1_devicesbylikenameByGname(req, resp, parseRequestBody);
                }
                //get online device count
                else if(path[0].equals("getonlinedevicecount")){
                    get_1_onlinedevicecount(req, resp);

                    //get online device by group
                }else if(path[0].equals("getonlinedevicebygroup")){
                    get_1_onlinedevicebygroup(req, resp, parseRequestBody);
                    //page
                }else if(path[0].equals("bypageingroup")){
                    get_1_devicesbypageingroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandstatusingroup")){
                    get_1_devicesbypageandstatusingroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandhardwarestatusingroup")){
                    get_1_devicesbypageandhardwarestatusingroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandsoftwarestatusingroup")){
                    get_1_devicesbypageandsoftwarestatusingroup(req, resp, parseRequestBody);
                } else if(path[0].equals("bypage")){
                    get_1_devicesbypage(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandstatus")){
                    get_1_devicesbypageandstatus(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandkeywords")){
                    get_1_devicesbypageandkeywords(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandkeywordsingroup")){
                    get_1_devicesbypageandkeywordsingroup(req, resp, parseRequestBody);
                }else if(path[0].equals("classifyDeviceByStatus")){
                    get_1_classifyDeviceByStatus(req, resp, parseRequestBody);
                }else if(path[0].equals("classifydevicebystatusingroup")){
                    get_1_classifyDeviceByStatusInGroup(req, resp, parseRequestBody);
                }
                //get by os
                else if(path[0].equals("classifydevicebystatusandosingroup")){
                    get_1_classifyDeviceByStatusAndOsInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("getonlinedevicebyosingroup")){
                    get_1_getOnlineDeviceByOsInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandos")){
                    get_1_devicesByPageAndOs(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandstatusandos")){
                    get_1_devicesByPageAndStatusAndOs(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandosingroup")){
                    get_1_devicesByPageAndOsInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandstatusandosingroup")){
                    get_1_devicesByPageAndStatusAndOsInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandbindstatusandos")){
                    get_1_devicesByPageAndBindStatusAndOs(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandbindstatusandosingroup")){
                    get_1_devicesByPageAndBindStatusAndOsInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandbindstatus")){
                    get_1_devicesByPageAndBindStatus(req, resp, parseRequestBody);
                }else if(path[0].equals("bypageandbindstatusingroup")){
                    get_1_devicesByPageAndBindStatusInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("withsubdevice")){
                    get_1_devicesWithSubDevice(req, resp, parseRequestBody);
                }else if(path[0].equals("withsubdevicebygroup")){
                    get_1_devicesWithSubDeviceByGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("screenImagePkg")){
                    get_1_screenImagePkg(req, resp, parseRequestBody);
                }else if(path[0].equals("log")){
                    get_1_agent_common_Log(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("logStatus")){
                    get_1_logStatus(req, resp, parseRequestBody);
                    break;
                }
                // get device info by devID
                else {
                    get_1_deviceinfo(req, resp);
                }
                break;
            case 2:
                //get screen shot png
                if(path[0].equals("screenshotimg")){
                    String endpoint = path[1];
                    get_1_screenshotimg(req, resp, endpoint);
                }else if(path[0].equals("agentLog")){
                    String endpoint = path[1];
                    get_1_agentLog(req, resp, endpoint, parseRequestBody);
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
    protected void put_1_batchScreenShot(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String target = parseRequestBody.getReqBodyValue("target");
        final String address = parseRequestBody.getReqBodyValue("address");
        final String actionId = parseRequestBody.getReqBodyValue("actionId");
        if(StringUtils.isEmpty(taskname)|| StringUtils.isEmpty(target)|| StringUtils.isEmpty(address)|| StringUtils.isEmpty(clientIds)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        final List<String> clientIdList = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
        }.getType());
        new Thread(){
            @Override
            public void run() {
                Iterator<String>  it = clientIdList.iterator();
                while (it.hasNext()){
                    final String clientId = it.next();
                    JSONObject body = new JSONObject();
                    body.put("address",address);
                    body.put("taskname", taskname);
                    body.put("actionId", actionId);
                    final String value = body.toString();
                    Client client = server.getClientRegistry().get(clientId);
                    int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
                    LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                            new LwM2mResource(rscId, Value.newStringValue(value)), null, true));
                    if (cResponse == null) {
                        LOG.error("Mqtt request timeout, id="+clientId);
                    }else {
                        if(cResponse.getCode().equals(ResponseCode.CHANGED)){
                            if(!batchStatusTotal.containsKey(actionId)){
                                batchStatusTotal.put(actionId, 1);
                            }else{
                                int count = batchStatusTotal.get(actionId);
                                count++;
                                batchStatusTotal.put(actionId, count);
                            }
                            LOG.error("Send batch screen shot to agent success, id="+clientId);
                        }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                            LOG.error("The current version of the client does not support this function, id="+clientId);
                        }else if(cResponse.getCode().equals(ResponseCode.SERVER_ERROR)){
                            LOG.error("Mqtt request timeout, id="+clientId);
                        }else{
                            LOG.error(cResponse.getErrmsg()+", id="+clientId);
                        }
                    }
                    try{
                        Thread.sleep(200);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }
        }.start();

        try{
            if(clientIdList.size()>500){
                Thread.sleep(5000);
            }else {
                Thread.sleep(2000);
            }

        }catch (Exception e){
            e.printStackTrace();
        }
        Thread thread = new Thread() {
            @Override
            public void run() {
                try {
                    Thread.sleep(1000* 60*3);
                    if(batchStatusTotal.containsKey(actionId)){
                        batchStatusTotal.remove(actionId);
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        thread.start();
        JSONObject res = new JSONObject();
        resp.setContentType("application/json");
        res.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(res);
        return;
    }
    protected void put_2_setdevname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String endpoint = path[0];
        final String name = parseRequestBody.getReqBodyValue("devname");
        final String target = parseRequestBody.getReqBodyValue("target");
        if(endpoint == null || name == null|| target == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        IClientDeviceBean devBean = new ClientDeviceBean();
        ClientDevice clientDevice =  devBean.getClientDeviceByEp(endpoint);
        if(clientDevice == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        try {
            new Thread(){
                @Override
                public void run() {
                    Client client = server.getClientRegistry().get(endpoint);
                    int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
                    LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                            new LwM2mResource(rscId, Value.newStringValue(name)), null, true));
                    if (cResponse == null) {
                        LOG.error("Mqtt request timeout");
                    } else {
                        if(cResponse.getCode().equals(ResponseCode.CHANGED)){
                            LOG.error("Send save device name to agent success");
                        }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                            LOG.error("The current version of the client does not support this function");
                        }else if(cResponse.getCode().equals(ResponseCode.SERVER_ERROR)){
                            LOG.error("Mqtt request timeout");
                        }else{
                            LOG.error(cResponse.getErrmsg());
                        }

                    }
                }
            }.start();
            clientDevice.setDevName(name);
            Boolean isupdate = devBean.updateClientDevice(clientDevice);
            if(isupdate){
                ClientManager.add(clientDevice);
                resp.setContentType("application/json");
                repResult.put("status", ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update device name error")).flush();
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

    protected void put_2_setSignInfo(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String endpoint = path[0];
        final String signInfo = parseRequestBody.getReqBodyValue("signInfo");
        final String target = parseRequestBody.getReqBodyValue("target");
        if(StringUtils.isBlank(endpoint) || StringUtils.isBlank(signInfo)|| StringUtils.isBlank(target)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        IClientDeviceBean devBean = new ClientDeviceBean();
        ClientDevice clientDevice =  devBean.getClientDeviceByEp(endpoint);
        if(clientDevice == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        try {
            new Thread(){
                @Override
                public void run() {
                    Client client = server.getClientRegistry().get(endpoint);
                    int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
                    LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                            new LwM2mResource(rscId, Value.newStringValue(signInfo)), null, true));
                    if (cResponse == null) {
                        LOG.error("Mqtt request timeout");
                    } else {
                        if(cResponse.getCode().equals(ResponseCode.CHANGED)){
                            LOG.error("Send save device name to agent success");
                        }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                            LOG.error("The current version of the client does not support this function");
                        }else if(cResponse.getCode().equals(ResponseCode.SERVER_ERROR)){
                            LOG.error("Mqtt request timeout");
                        }else{
                            LOG.error(cResponse.getErrmsg());
                        }

                    }
                }
            }.start();
            clientDevice.setSignInfo(signInfo);
            Boolean isupdate = devBean.updateClientDevice(clientDevice);
            if(isupdate){
                resp.setContentType("application/json");
                repResult.put("status", ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update device sign info error")).flush();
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

    protected void put_2_deactivateDevice(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String endpoint = path[0];
        JSONObject repResult = new JSONObject();
        if(endpoint == null ){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        try {
            ClientDeviceBean deviceBean = new ClientDeviceBean();
            ClientDevice clientDevice = deviceBean.getClientDeviceByEp(endpoint);
            if(clientDevice.getIsOnline()) {
                final Client client = server.getClientRegistry().get(endpoint);
                if (clientDevice != null) {
                    new Thread(){
                        @Override
                        public void run() {
                            int rscId = Integer.valueOf(StatusType.SLEEP_DEVICE_TARGET.substring(StatusType.SLEEP_DEVICE_TARGET.lastIndexOf("/") + 1));
                            LwM2mResponse cResponse = server.send(client, new WriteRequest(StatusType.SLEEP_DEVICE_TARGET,
                                    new LwM2mResource(rscId, Value.newStringValue("")), ContentFormat.TEXT, true));
                            if(cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED){
                                LOG.info("Send deactive device success");
                            }else{
                                LOG.error("Send deactive device error");
                            }
                        }
                    }.start();
                    clientDevice.setRunningStatus(StatusType.DEVICE_STATUS_SLEEP);
                    if(deviceBean.updateClientDevice(clientDevice)){
                        ClientManager.add(clientDevice);
                        resp.setContentType("application/json");
                        repResult.put("status", ResponseCode.CHANGED);
                        resp.setStatus(HttpServletResponse.SC_OK);
                        resp.getWriter().println(repResult);
                        return;
                    }else{
                        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        resp.getWriter().format(ResponseError.genResponseError("Deactivate device db fail")).flush();
                        return;
                    }
                }else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), endpoint).flush();
                }
            }else{
                clientDevice.setRunningStatus(StatusType.DEVICE_STATUS_SLEEP);
                if(deviceBean.updateClientDevice(clientDevice)){
                    ClientManager.add(clientDevice);
                    resp.setContentType("application/json");
                    repResult.put("status", ResponseCode.CHANGED);
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().println(repResult);
                    return;
                }else{
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Deactivate device db fail")).flush();
                    return;
                }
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

    protected void put_2_activateDevice(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String endpoint = path[0];
        JSONObject repResult = new JSONObject();
        if(endpoint == null ){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        try {
            ClientDeviceBean deviceBean = new ClientDeviceBean();
            ClientDevice clientDevice = deviceBean.getClientDeviceByEp(endpoint);
            if(clientDevice.getIsOnline()){
                final Client client = server.getClientRegistry().get(endpoint);
                if (client != null) {
                    new Thread(){
                        @Override
                        public void run() {
                            int rscId = Integer.valueOf(StatusType.AWAKEN_DEVICE_TARGET.substring(StatusType.AWAKEN_DEVICE_TARGET.lastIndexOf("/") + 1));
                            LwM2mResponse cResponse = server.send(client, new WriteRequest(StatusType.AWAKEN_DEVICE_TARGET,
                                    new LwM2mResource(rscId, Value.newStringValue("")), ContentFormat.TEXT, true));

                            if(cResponse != null&& cResponse.getCode() == ResponseCode.CHANGED){
                                LOG.info("Send active device success");
                            }else{
                                LOG.error("Send active device error");
                            }
                        }
                    }.start();
                    clientDevice.setRunningStatus(StatusType.DEVICE_STATUS_AWAKEN);
                    if(deviceBean.updateClientDevice(clientDevice)){
                        ClientManager.add(clientDevice);
                        resp.setContentType("application/json");
                        repResult.put("status", ResponseCode.CHANGED);
                        resp.setStatus(HttpServletResponse.SC_OK);
                        resp.getWriter().println(repResult);
                        return;
                    }else{
                        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        resp.getWriter().format(ResponseError.genResponseError("Activate device db fail")).flush();
                        return;
                    }

                }else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), endpoint).flush();
                }
            }else{
                clientDevice.setRunningStatus(StatusType.DEVICE_STATUS_AWAKEN);
                if(deviceBean.updateClientDevice(clientDevice)){
                    ClientManager.add(clientDevice);
                    resp.setContentType("application/json");
                    repResult.put("status", ResponseCode.CHANGED);
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().println(repResult);
                    return;
                }else{
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Activate device db fail")).flush();
                    return;
                }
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
    protected void put_1_setdev2group(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String endpoint = parseRequestBody.getReqBodyValue("endpoint");
        String groupnamesJson = parseRequestBody.getReqBodyValue("groupnames");
        if(endpoint == null || groupnamesJson == null|| endpoint.equals("") || groupnamesJson.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<String> groupnamelist = this.gson.fromJson(groupnamesJson, new TypeToken<List<String>>() {
        }.getType());

        ClientDeviceBean clientDeviceServer = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceServer.getClientDeviceByEp(endpoint);
        if(clientDevice == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        Set<DeviceGroup> deviceGroups = new HashSet<DeviceGroup>(0);
        for(String groupname: groupnamelist){
            DeviceGroupBean deviceGroupServer = new DeviceGroupBean();
            DeviceGroup deviceGroup = deviceGroupServer.getDeviceGroupByName(groupname);

            if(deviceGroup == null){
                LOG.error("[put_1_setdev2group]groupname:"+groupname+"get group by groupname null");
                continue;
            }
            deviceGroups.add(deviceGroup);
        }

        clientDevice.setDeviceGroups(deviceGroups);
        Boolean isUpdate = clientDeviceServer.updateClientDevice(clientDevice);
        JSONObject repResult = new JSONObject();
        if(isUpdate){
            repResult.put("status", ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Update group error")).flush();
            return;
        }
    }
    protected void put_1_setdevs2group(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String endpointsJson = parseRequestBody.getReqBodyValue("endpoints");
        String groupnamesJson = parseRequestBody.getReqBodyValue("groupnames");
        if(endpointsJson == null || groupnamesJson == null || endpointsJson.equals("") || groupnamesJson.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        try {
            List<String> endpointlist = this.gson.fromJson(endpointsJson, new TypeToken<List<String>>() {
            }.getType());
            List<String> groupnamelist = this.gson.fromJson(groupnamesJson, new TypeToken<List<String>>() {
            }.getType());
            Boolean isUpdate = false;
            for(String endpoint : endpointlist) {
                Set<DeviceGroup> deviceGroups = new HashSet<DeviceGroup>(0);
                for(String groupname: groupnamelist){
                    DeviceGroupBean deviceGroupServer = new DeviceGroupBean();
                    DeviceGroup deviceGroup = deviceGroupServer.getDeviceGroupByName(groupname);

                    if (deviceGroup == null) {
                        LOG.error("[put_1_setdevs2group]groupname:"+groupname+"get group by groupname null");
                        continue;
                    }
                    deviceGroups.add(deviceGroup);

                }

                ClientDeviceBean clientDeviceServer = new ClientDeviceBean();
                ClientDevice clientDevice = clientDeviceServer.getClientDeviceByEp(endpoint);
                if (clientDevice == null) {
                    LOG.error("[put_1_setdevs2group]endpoint:"+endpoint+"get client device by endpoint null");
                    continue;
                }
                clientDevice.setDeviceGroups(deviceGroups);

                isUpdate = clientDeviceServer.updateClientDevice(clientDevice);
            }
            if(isUpdate) {
                JSONObject repResult = new JSONObject();
                repResult.put("status", ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("update group error")).flush();
                return;
            }
        }catch(JsonSyntaxException e){
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }catch(Exception e){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("server error")).flush();
            return;
        }
    }
    protected void put_1_savecomment(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String comment = parseRequestBody.getReqBodyValue("comment");
        if(comment != null){
            HttpSession session = req.getSession();
            session.setAttribute("advdpcomment", comment);
            LwM2mResponse lwM2mResponse = new LwM2mResponse(ResponseCode.CHANGED);
            processDeviceResponse(resp, lwM2mResponse, "put");
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("parameter error")).flush();
            return;
        }
    }

    protected void put_1_batchExec(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {

        String clientIds = parseRequestBody.getReqBodyValue("clientIds");
        String target = parseRequestBody.getReqBodyValue("target");
        String value = parseRequestBody.getReqBodyValue("value");

        if (StringUtils.isBlank(clientIds)||StringUtils.isBlank(target)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("parameter error")).flush();
            return;
        }
        List<String> clientIdList = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
        }.getType());

        Iterator<String>  it = clientIdList.iterator();
        boolean res = false;
        List<String> clientListRes = new ArrayList<>();
        while (it.hasNext()){
            String clientId = it.next();
            try {
                Client client = server.getClientRegistry().get(clientId);
                if (client != null) {
                    int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
                    LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                            new LwM2mResource(rscId, Value.newStringValue(value)), null, true));
                    if (cResponse == null) {
                        LOG.error("Mqtt request timeout:"+ client.getDevName());
                        clientListRes.add(clientId);
                    } else {
                        if(cResponse.getCode().equals(ResponseCode.CHANGED)
                                ||cResponse.getCode().equals(ResponseCode.CONTENT)
                                ||cResponse.getCode().equals(ResponseCode.CREATED)
                                ||cResponse.getCode().equals(ResponseCode.DELETED)){
                            res = true;
                        }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                            clientListRes.add(clientId);
                            LOG.error("The current version of the client does not support this function:"+ client.getDevName());
                        }else if(cResponse.getCode().equals(ResponseCode.SERVER_ERROR)){
                            clientListRes.add(clientId);
                            LOG.error("Internal server error:"+client.getDevName());
                        }else{
                            clientListRes.add(clientId);
                            LOG.error("Internal server error:"+ cResponse.getErrmsg());
                        }
                    }
                } else {
                    clientListRes.add(clientId);
                    LOG.error("No registered client with id:"+client.getDevName());
                }
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
                clientListRes.add(clientId);
            } catch (ResourceAccessException e) {
                e.printStackTrace();
                clientListRes.add(clientId);
            }
        }
        if(res){
            JSONObject repResult = new JSONObject();
            repResult.put("status", ResponseCode.CHANGED);
            repResult.put("data", clientListRes);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);

        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Send msg to agent error")).flush();
            return;
        }
    }

    protected void put_4_writevalue(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        try {
            String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                LwM2mResponse cResponse = this.writeRequest(client, target, req, resp, parseRequestBody);
                processDeviceResponse(resp, cResponse, "put");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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
    /**
     * {@inheritDoc}
     */


    private void put_1_startNpc(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String uname = "admin";

        IUserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(uname);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
            return;
        }

        String terminalIp = user.getServerIp();
        String endpoint = body.getReqBodyValue("endpoint");
        String target = body.getReqBodyValue("target");
        String protocol = body.getReqBodyValue("protocol");
        String sshIp = body.getReqBodyValue("sshIp");
        String sshPort = body.getReqBodyValue("sshPort");

        if(StringUtils.isBlank(endpoint)|| StringUtils.isBlank(terminalIp)||StringUtils.isBlank(protocol)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String proxyPort = "";
        synchronized (LockObject.class){
            //tcp port: 50500-50550  http port: 50550-50600
            if(protocol.equals("tcp")){
                if(WebSSHServiceImpl.portMap.containsKey(endpoint)){
                    String count =  WebSSHServiceImpl.portCount.get(endpoint);
                    int num = Integer.valueOf(count);
                    num++;
                    WebSSHServiceImpl.portCount.put(endpoint, String.valueOf(num));
                }else{
                    int i = 0;
                    while(i<5){
                        Random random = new Random();
                        int tport = (int) (random.nextDouble() * 40000) + 10000;
//                        int tport = startPort +i;
                        boolean flag = false;
                        for(String key : WebSSHServiceImpl.portMap.keySet()){
                            if(Integer.valueOf(WebSSHServiceImpl.portMap.get(key)) == tport){
                                flag = true;
                            }
                        }
                        if(!SystemUtil.isPortUsing(DefaultType.NOVNC_INNER_SERVER_HOST, tport)&& !flag){
                            WebSSHServiceImpl.portMap.put(endpoint, String.valueOf(tport));
                            WebSSHServiceImpl.portCount.put(endpoint, String.valueOf(0));
                            break;
                        }else{
                            i++;
                        }
                    }
                }

                if(!WebSSHServiceImpl.portMap.containsKey(endpoint)){
                    String response = ResponseError.genResponseError("Not create terminal port");
                    resp.setContentType("application/json");
                    resp.getOutputStream().write(response.getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                proxyPort = WebSSHServiceImpl.portMap.get(endpoint);
            }else{
                if(WebSSHServiceImpl.httpPortMap.containsKey(endpoint)){
                    String count =  WebSSHServiceImpl.httpPortCount.get(endpoint);
                    int num = Integer.valueOf(count);
                    num++;
                    WebSSHServiceImpl.httpPortCount.put(endpoint, String.valueOf(num));
                }else {
                    int i = 0;
                    while (i < 5 ) {
                        Random random = new Random();

                        int tport = (int) (random.nextDouble() * 50) + 50550;
                        boolean flag = false;
                        for (String key : WebSSHServiceImpl.httpPortMap.keySet()) {
                            if (Integer.valueOf(WebSSHServiceImpl.httpPortMap.get(key)) == tport) {
                                flag = true;
                            }
                        }
                        if (!SystemUtil.isPortUsing("127.0.0.1", tport) && !flag) {
                            WebSSHServiceImpl.httpPortMap.put(endpoint, String.valueOf(tport));
                            WebSSHServiceImpl.httpPortCount.put(endpoint, String.valueOf(0));
                            break;
                        } else {
                            i++;
                        }
                    }
                }

                if(!WebSSHServiceImpl.httpPortMap.containsKey(endpoint)){
                    String response = ResponseError.genResponseError("Not create terminal port");
                    resp.setContentType("application/json");
                    resp.getOutputStream().write(response.getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
                proxyPort = WebSSHServiceImpl.httpPortMap.get(endpoint);
            }
        }


        JSONObject tJson = new JSONObject();
        tJson.put("port", proxyPort);
        tJson.put("ip", terminalIp);
        tJson.put("sshIp", sshIp);
        tJson.put("sshPort", sshPort);
        tJson.put("protocol", "tcp");
        try {
            Client client = server.getClientRegistry().get(endpoint);
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(tJson.toString())), null, true));
            String response = null;
            if (cResponse == null) {
                response = ResponseError.genResponseError("Mqtt request timeout");
                resp.setContentType("application/json");
                resp.getOutputStream().write(response.getBytes("UTF-8"));
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }else {
                if(cResponse.getCode().equals(ResponseCode.CHANGED)
                        ||cResponse.getCode().equals(ResponseCode.CONTENT)
                        ||cResponse.getCode().equals(ResponseCode.CREATED)
                        ||cResponse.getCode().equals(ResponseCode.DELETED)){
                    response = this.gson.toJson(cResponse);
                    resp.setContentType("application/json");
                    JSONObject result = new JSONObject();
                    result.put("status", ResponseCode.CHANGED.toString());
                    result.put("proxyPort", proxyPort );
                    result.put("proxyIp", terminalIp);
                    resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_OK);
                    return;
                }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("The current version of the client does not support this function")).flush();
                    return;
                }else{
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Start npc error")).flush();
                    return;
                }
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


    private void put_1_stopNpc(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String endpoint = body.getReqBodyValue("endpoint");
        String target = body.getReqBodyValue("target");
        String protocol = body.getReqBodyValue("protocol");
        if(StringUtils.isBlank(endpoint)||StringUtils.isBlank(target)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String port = "";
        try {
            Client client = server.getClientRegistry().get(endpoint);
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            synchronized (LockObject.class){
                if(protocol.equals("tcp"))
                    port = WebSSHServiceImpl.portMap.get(endpoint);
                else
                    port = WebSSHServiceImpl.httpPortMap.get(endpoint);
                if(StringUtils.isBlank(port)){
                    JSONObject json = new JSONObject();
                    json.put("port", port);
                    json.put("protocol", "tcp");
                    server.send(client, new WriteRequest(target,
                            new LwM2mResource(rscId, Value.newStringValue(json.toString())), null, true));
                    resp.setContentType("application/json");
                    JSONObject result = new JSONObject();
                    result.put("status", ResponseCode.CHANGED.toString());
                    resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_OK);
                    return;
                }

                if(protocol.equals("tcp")){
                    String count = WebSSHServiceImpl.portCount.get(endpoint);
                    int num = Integer.valueOf(count);
                    if(num == 0){
                        WebSSHServiceImpl.portMap.remove(endpoint);
                        WebSSHServiceImpl.portCount.remove(endpoint);
                    }else{
                        num--;
                        WebSSHServiceImpl.portCount.put(endpoint,String.valueOf(num));
                        resp.setContentType("application/json");
                        JSONObject result = new JSONObject();
                        result.put("status", ResponseCode.CHANGED.toString());
                        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
                        resp.setStatus(HttpServletResponse.SC_OK);
                        return;
                    }

                }else{
                    String count = WebSSHServiceImpl.httpPortCount.get(endpoint);
                    int num = Integer.valueOf(count);
                    if(num == 0){
                        WebSSHServiceImpl.httpPortMap.remove(endpoint);
                        WebSSHServiceImpl.httpPortCount.remove(endpoint);
                    }else{
                        num--;
                        WebSSHServiceImpl.httpPortCount.put(endpoint,String.valueOf(num));
                        resp.setContentType("application/json");
                        JSONObject result = new JSONObject();
                        result.put("status", ResponseCode.CHANGED.toString());
                        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
                        resp.setStatus(HttpServletResponse.SC_OK);
                        return;
                    }
                }
            }
            JSONObject json = new JSONObject();
            json.put("port", port);
            json.put("protocol", "tcp");
            LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(json.toString())), null, true));
            String response = null;

            if (cResponse == null) {
                response = ResponseError.genResponseError("Mqtt request timeout");
                resp.setContentType("application/json");
                resp.getOutputStream().write(response.getBytes("UTF-8"));
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            } else {
                if(cResponse.getCode().equals(ResponseCode.CHANGED)
                        ||cResponse.getCode().equals(ResponseCode.CONTENT)
                        ||cResponse.getCode().equals(ResponseCode.CREATED)
                        ||cResponse.getCode().equals(ResponseCode.DELETED)){
                    response = this.gson.toJson(cResponse);
                    resp.setContentType("application/json");
                    resp.getOutputStream().write(response.getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_OK);
                    return;
                }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("The current version of the client does not support this function")).flush();
                    return;
                }else{
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Stop npc error")).flush();
                    return;
                }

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

    /**
     * 启动文件上传专用npc隧道 (与SSH通道隔离, 使用 filePortMap)
     * 通过MQTT下发 {port, ip, protocol:"tcp"} 给agent,
     * agent配置npc连接nps, 将设备端文件上传WS服务映射到nps:port
     */
    private void put_1_startFileNpc(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String uname = "admin";
        IUserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(uname);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("User not exist")).flush();
            return;
        }

        String terminalIp = user.getServerIp();
        String endpoint = body.getReqBodyValue("endpoint");
        String target ="/40005/0/28402";

        if(StringUtils.isBlank(endpoint)|| StringUtils.isBlank(terminalIp)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String proxyPort = "";
        synchronized (LockObject.class){
            //file tunnel always uses tcp, port range 10000-49999
            if(WebSSHServiceImpl.filePortMap.containsKey(endpoint)){
                String count =  WebSSHServiceImpl.filePortCount.get(endpoint);
                int num = Integer.valueOf(count);
                num++;
                WebSSHServiceImpl.filePortCount.put(endpoint, String.valueOf(num));
            }else{
                int i = 0;
                while(i<5){
                    Random random = new Random();
                    int tport = (int) (random.nextDouble() * 30000) + 10000;
                    boolean flag = false;
                    for(String key : WebSSHServiceImpl.filePortMap.keySet()){
                        if(Integer.valueOf(WebSSHServiceImpl.filePortMap.get(key)) == tport){
                            flag = true;
                        }
                    }
                    if(!SystemUtil.isPortUsing(DefaultType.NOVNC_INNER_SERVER_HOST, tport)&& !flag){
                        WebSSHServiceImpl.filePortMap.put(endpoint, String.valueOf(tport));
                        WebSSHServiceImpl.filePortCount.put(endpoint, String.valueOf(0));
                        break;
                    }else{
                        i++;
                    }
                }
            }

            if(!WebSSHServiceImpl.filePortMap.containsKey(endpoint)){
                String response = ResponseError.genResponseError("Not create terminal port");
                resp.setContentType("application/json");
                resp.getOutputStream().write(response.getBytes("UTF-8"));
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            proxyPort = WebSSHServiceImpl.filePortMap.get(endpoint);
        }

        JSONObject tJson = new JSONObject();
        tJson.put("port", proxyPort);
        tJson.put("ip", terminalIp);
        tJson.put("protocol", "tcp");
        try {
            Client client = server.getClientRegistry().get(endpoint);
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(tJson.toString())), null, true));
            String response = null;
            if (cResponse == null) {
                response = ResponseError.genResponseError("Mqtt request timeout");
                resp.setContentType("application/json");
                resp.getOutputStream().write(response.getBytes("UTF-8"));
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }else {
                if(cResponse.getCode().equals(ResponseCode.CHANGED)
                        ||cResponse.getCode().equals(ResponseCode.CONTENT)
                        ||cResponse.getCode().equals(ResponseCode.CREATED)
                        ||cResponse.getCode().equals(ResponseCode.DELETED)){
                    response = this.gson.toJson(cResponse);
                    resp.setContentType("application/json");
                    JSONObject result = new JSONObject();
                    result.put("status", ResponseCode.CHANGED.toString());
                    result.put("proxyPort", proxyPort );
                    result.put("proxyIp", terminalIp);
                    resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_OK);
                    return;
                }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("The current version of the client does not support this function")).flush();
                    return;
                }else{
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Start file npc error")).flush();
                    return;
                }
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

    /**
     * 停止文件上传npc隧道 (引用计数, 归0时移除映射并MQTT通知agent)
     */
    private void put_1_stopFileNpc(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String endpoint = body.getReqBodyValue("endpoint");
        String target = "/40005/0/28403";
        if(StringUtils.isBlank(endpoint)||StringUtils.isBlank(target)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String port = "";
        try {
            Client client = server.getClientRegistry().get(endpoint);
            int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
            synchronized (LockObject.class){
                port = WebSSHServiceImpl.filePortMap.get(endpoint);
                if(!StringUtils.isBlank(port)){
                    String count = WebSSHServiceImpl.filePortCount.get(endpoint);
                    int num = Integer.valueOf(count);
                    if(num == 0){
                        WebSSHServiceImpl.filePortMap.remove(endpoint);
                        WebSSHServiceImpl.filePortCount.remove(endpoint);
                    }else{
                        num--;
                        WebSSHServiceImpl.filePortCount.put(endpoint,String.valueOf(num));
                        resp.setContentType("application/json");
                        JSONObject result = new JSONObject();
                        result.put("status", ResponseCode.CHANGED.toString());
                        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
                        resp.setStatus(HttpServletResponse.SC_OK);
                        return;
                    }
                }
            }
            JSONObject json = new JSONObject();
            json.put("port", port);
            json.put("protocol", "tcp");
            LwM2mResponse cResponse = server.send(client, new WriteRequest(target,
                    new LwM2mResource(rscId, Value.newStringValue(json.toString())), null, true));
            String response = null;

            if (cResponse == null) {
                response = ResponseError.genResponseError("Mqtt request timeout");
                resp.setContentType("application/json");
                resp.getOutputStream().write(response.getBytes("UTF-8"));
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            } else {
                if(cResponse.getCode().equals(ResponseCode.CHANGED)
                        ||cResponse.getCode().equals(ResponseCode.CONTENT)
                        ||cResponse.getCode().equals(ResponseCode.CREATED)
                        ||cResponse.getCode().equals(ResponseCode.DELETED)){
                    response = this.gson.toJson(cResponse);
                    resp.setContentType("application/json");
                    resp.getOutputStream().write(response.toString().getBytes("UTF-8"));
                    resp.setStatus(HttpServletResponse.SC_OK);
                    return;
                }else if(cResponse.getCode().equals(ResponseCode.NOT_FOUND)){
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("The current version of the client does not support this function")).flush();
                    return;
                }else{
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Stop file npc error")).flush();
                    return;
                }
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
                // eg: /bygroupname --  move device to other group
                if(path[0].equals("bygroupname")){
                    put_1_setdev2group(req, resp, parseRequestBody);
                }
                // eg: /batchbygroupname --  move devices to other group
                else if(path[0].equals("batchbygroupname")){
                    put_1_setdevs2group(req, resp, parseRequestBody);
                }
                // eg: /savecomment --  save comment
                else if(path[0].equals("savecomment")){
                    put_1_savecomment(req, resp, parseRequestBody);

                }else if(path[0].equals("startNpc")){
                    put_1_startNpc(req, resp, parseRequestBody);
                }else if(path[0].equals("stopNpc")){
                    put_1_stopNpc(req, resp, parseRequestBody);
                }else if(path[0].equals("startFileNpc")){
                    put_1_startFileNpc(req, resp, parseRequestBody);
                }else if(path[0].equals("stopFileNpc")){
                    put_1_stopFileNpc(req, resp, parseRequestBody);
                }else if(path[0].equals("batchExec")){
                    put_1_batchExec(req, resp, parseRequestBody);
                }else if(path[0].equals("batchScreenShot")){
                    put_1_batchScreenShot(req, resp, parseRequestBody);
                }else {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path or parameter");
                }
                break;
            case 2:
                // eg: /52:54:4a:96:8d:c2/devname -- set device name
                if("devname".equals(path[path.length - 1])){
                    put_2_setdevname(req, resp, parseRequestBody);
                }else if("signInfo".equals(path[path.length - 1])){
                    put_2_setSignInfo(req, resp, parseRequestBody);
                }else if(path[1].equals("deactivate")){
                    put_2_deactivateDevice(req, resp);
                }else if(path[1].equals("activate")){
                    put_2_activateDevice(req, resp);
                }else {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path or parameter");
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

    private void post_5_observe_start(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null;
        String target = null;
        try {
            clientEndpoint = path[0];
            target = StringUtils.substringBetween(req.getPathInfo(), clientEndpoint, "/observe");
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                ObserveRequest request = new ObserveRequest(target);
                LwM2mResponse cResponse = server.send(client, request);
                processDeviceResponse(resp, cResponse, "post");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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

    private void post_4_batchdeploy_app(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String type;
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String filename = parseRequestBody.getReqBodyValue("filename");
        final String pkgName = parseRequestBody.getReqBodyValue("pkgname");
        final String versioncode = parseRequestBody.getReqBodyValue("versioncode");
        final String versionname = parseRequestBody.getReqBodyValue("version");
        final String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        // check Parameter
        if (taskname == null|| taskname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
        if(target.equals(StatusType.APP_INSTALL_TARGET)||
                target.equals(StatusType.APP_UNINSTALL_TARGET)){
            type = StatusType.APP_INSTALL_BATCH;
        }else if(target.equals(StatusType.APP_START_TARGET)||
                target.equals(StatusType.APP_STOP_TARGET)||
                target.equals(StatusType.APP_ENABLE_TARGET)||
                target.equals(StatusType.APP_DISABLE_TARGET)||
                target.equals(StatusType.APP_SETKIOSK_TARGET)||
                target.equals(StatusType.APP_CANCELKIOSK_TARGET)){
            type = StatusType.APP_EXEC_BATCH;
        }else if(target.equals(StatusType.APP_ADD_WL_TARGET)|| target.equals(StatusType.APP_REMOVE_WL_TARGET)){
            type = StatusType.APP_WHITELIST_BATCH;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target error")).flush();
            return;
        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        boolean ret1 = false;
        //check taskname is used
        final IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        ret1 = installbean.isDeployNameAndTypeExist(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        int deviceLength = 0;
        if(StringUtils.isBlank(gname)){
            if (clientIds == null|| clientIds.equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("ClientIds empty")).flush();
                return;
            }
            List<String> clientIdlist = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
            }.getType());
            deviceLength = clientIdlist.size();
            final Iterator<String>  it = clientIdlist.iterator();
            Thread appt = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        String clientEndpoint = it.next();
                        String devname = "";
                        int errorCode = OtaCode.NO_ERROR;
                        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus(clientEndpoint, filename, pkgName, versionname);
                        installStatus.setVersioncode(versioncode);
                        installStatus.setTaskname(taskname);
                        installStatus.setType(type);
                        installStatus.setDevname(devname);
                        installStatus.setTarget(target);
                        installStatus.setStatus(0);
                        installStatus.setErrorCode(errorCode);
                        installStatus.setAddress(downloadPath);

                        if (!installbean.insertStatus(installStatus)) {
                            LOG.error("batchinstallapp error: insert success status to db failed,devId=" + clientEndpoint);
                        }

                        InstallApkContext installApkContext = new InstallApkContext(String.format("%s/%s", downloadPath, filename));
                        installApkContext.setEndpoint(clientEndpoint);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setVersionCode(versioncode);
                        installApkContext.setTarget(target);
                        installApkContext.setPkgName(pkgName);
                        installApkContext.setVersionName(versionname);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        }else {
                            LOG.error("[post_4_batchdeploy_app] thread:server type unknown");
                        }

                    }
                }
            });
            appt.start();
        }else{
            List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
            if (clientDevices == null|| clientDevices.size() == 0) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
                return;
            }
            deviceLength = clientDevices.size();
            final Iterator<ClientDevice>  it = clientDevices.iterator();
            Thread appt = new Thread(new Runnable() {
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
                        ret = installbean.isInstallDevAndTypeExist(clientEndpoint,type);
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
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus(clientEndpoint, filename, pkgName, versionname);
                            installStatus.setVersioncode(versioncode);
                            installStatus.setTaskname(taskname);
                            installStatus.setType(type);
                            installStatus.setDevname(devname);
                            installStatus.setTarget(target);
                            installStatus.setStatus(0);
                            installStatus.setErrorCode(errorCode);
                            installStatus.setAddress(downloadPath);
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("batchinstallapp error: insert success status to db failed,devId=" + clientEndpoint);
                            }
                        } else {
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus(clientEndpoint, filename, pkgName, versionname);
                            installStatus.setTaskname(taskname);
                            installStatus.setVersioncode(versioncode);
                            installStatus.setType(type);
                            installStatus.setTarget(target);
                            installStatus.setDevname(devname);
                            Date dt = new Date();
                            installStatus.setTsEnd(dt.getTime());
                            installStatus.setStatus(1);
                            installStatus.setAddress(downloadPath);
                            installStatus.setErrorCode(errorCode);
                            //IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("batchinstallapp error: insert fail status to db failed, devId=" + clientEndpoint);
                            }
                            continue;
                        }

                        InstallApkContext installApkContext = new InstallApkContext(String.format("%s/%s", downloadPath, filename));
                        installApkContext.setEndpoint(clientEndpoint);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setVersionCode(versioncode);
                        installApkContext.setTarget(target);
                        installApkContext.setPkgName(pkgName);
                        installApkContext.setVersionName(versionname);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_app] thread:server type unknown");
                        }
                    }
                }
            });
            appt.start();
        }


        try{
            if(deviceLength>500){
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

    private void post_4_batchdeploy_winPkg(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String type;
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String projectName = parseRequestBody.getReqBodyValue("projectname");
        final String version = parseRequestBody.getReqBodyValue("version");
        final String tool = parseRequestBody.getReqBodyValue("tool");
        final String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");

        // check Parameter
        if (taskname == null|| taskname.equals("")
                || projectName == null|| projectName.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
        type = StatusType.WIN_PKG_BATCH;


        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        boolean ret1 = false;
        //check taskname is used
        final IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        ret1 = installbean.isDeployNameAndTypeExist(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        int deviceLength = 0;
        if(StringUtils.isBlank(gname)){
            if (clientIds == null|| clientIds.equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("ClientIds empty")).flush();
                return;
            }
            List<String> clientIdlist = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
            }.getType());
            deviceLength = clientIdlist.size();
            final Iterator<String>  it = clientIdlist.iterator();
            Thread appt = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        String clientEndpoint = it.next();
                        String devname = "";
                        boolean ret = false;
                        boolean isChecked = true;
                        int errorCode = OtaCode.NO_ERROR;

                        // save to db
                        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                        installStatus.setDeviceId(clientEndpoint);
                        installStatus.setPkgname(projectName);
                        installStatus.setVersionname(version);
                        installStatus.setTaskname(taskname);
                        installStatus.setVersioncode(tool);
                        installStatus.setType(type);
                        installStatus.setDevname(devname);
                        installStatus.setTarget(target);
                        installStatus.setStatus(0);
                        installStatus.setErrorCode(errorCode);
                        installStatus.setAddress(downloadPath);
                        ret = installbean.insertStatus(installStatus);
                        if (!ret) {
                            LOG.error("batchinstall win pkg error: insert success status to db failed,devId=" + clientEndpoint);
                        }

                        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
                        installApkContext.setEndpoint(clientEndpoint);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setTarget(target);
                        installApkContext.setVersionCode(tool);
                        installApkContext.setPkgName(projectName);
                        installApkContext.setVersionName(version);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_win package] thread:server type unknown");
                        }

                    }
                }
            });
            appt.start();
        }else{
            List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
            if (clientDevices == null|| clientDevices.size() == 0) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
                return;
            }
            deviceLength = clientDevices.size();
            final Iterator<ClientDevice>  it = clientDevices.iterator();
            Thread appt = new Thread(new Runnable() {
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
                        ret = installbean.isInstallDevAndTypeAndPkgnameExist(clientEndpoint, type, projectName);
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
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                            installStatus.setDeviceId(clientEndpoint);
                            installStatus.setPkgname(projectName);
                            installStatus.setVersionname(version);
                            installStatus.setTaskname(taskname);
                            installStatus.setVersioncode(tool);
                            installStatus.setType(type);
                            installStatus.setDevname(devname);
                            installStatus.setTarget(target);
                            installStatus.setStatus(0);
                            installStatus.setErrorCode(errorCode);
                            installStatus.setAddress(downloadPath);
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("batchinstall win pkg error: insert success status to db failed,devId=" + clientEndpoint);
                            }
                        } else {
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                            installStatus.setDeviceId(clientEndpoint);
                            installStatus.setPkgname(projectName);
                            installStatus.setTaskname(taskname);
                            installStatus.setVersionname(version);
                            installStatus.setType(type);
                            installStatus.setVersioncode(tool);
                            installStatus.setTarget(target);
                            installStatus.setDevname(devname);
                            Date dt = new Date();
                            installStatus.setTsEnd(dt.getTime());
                            installStatus.setStatus(1);
                            installStatus.setAddress(downloadPath);
                            installStatus.setErrorCode(errorCode);
                            //IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("batchinstall win pkg error: insert fail status to db failed, devId=" + clientEndpoint);
                            }
                            continue;
                        }

                        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
                        installApkContext.setEndpoint(clientEndpoint);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setTarget(target);
                        installApkContext.setVersionCode(tool);
                        installApkContext.setPkgName(projectName);
                        installApkContext.setVersionName(version);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_win package] thread:server type unknown");
                        }

                    }
                }
            });
            appt.start();
        }


        try{
            if(deviceLength>500){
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

    private void post_4_batchdeploy_docker(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String type;
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String projectName = parseRequestBody.getReqBodyValue("projectname");
        final String version = parseRequestBody.getReqBodyValue("version");
        final String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");

        // check Parameter
        if (gname== null|| gname.equals("")
                || taskname == null|| taskname.equals("")
                || projectName == null|| projectName.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
        if(target.equals(StatusType.DOCKER_INSTALL_TARGET)
                ||target.equals(StatusType.DOCKER_UNINSTALL_TARGET)
        ||target.equals(StatusType.SWARM_INSTALL_TARGET)
        ||target.equals(StatusType.SWARM_UNINSTALL_TARGET)){
            type = StatusType.DOCKER_DEPLOY_BATCH;
        }else if(target.equals(StatusType.COMPOSE_RESTART_TARGET)||
                target.equals(StatusType.COMPOSE_START_TARGET)||
                target.equals(StatusType.COMPOSE_STOP_TARGET)||
                target.equals(StatusType.SWARM_RESTART_TARGET)||
                target.equals(StatusType.SWARM_START_TARGET)||
                target.equals(StatusType.SWARM_STOP_TARGET)){

            type = StatusType.COMPOSE_EXEC_BATCH;
        }else if(target.equals(StatusType.CDS_START_APP)||
                target.equals(StatusType.CDS_STOP_APP)||
                target.equals(StatusType.CDS_WARM_APP)||
                target.equals(StatusType.CDS_COLD_APP)||
                target.equals(StatusType.CDS_ORIGIN_APP)||
                target.equals(StatusType.CDS_DEPLOY_APP)||
                target.equals(StatusType.CDS_RELOAD_APP)){
            type = StatusType.CDS_APP_BATCH;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target not support")).flush();
            return;
        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        boolean ret1 = false;
        //check taskname is used
        final IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        ret1 = installbean.isDeployNameAndTypeExist(taskname, type);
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
        final Iterator<ClientDevice>  it = clientDevices.iterator();
        Thread appt = new Thread(new Runnable() {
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
                    ret = installbean.isInstallDevAndTypeAndPkgnameExist(clientEndpoint,type, projectName);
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
                        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                        installStatus.setDeviceId(clientEndpoint);
                        installStatus.setPkgname(projectName);
                        installStatus.setVersionname(version);
                        installStatus.setTaskname(taskname);
                        installStatus.setType(type);
                        installStatus.setDevname(devname);
                        installStatus.setTarget(target);
                        installStatus.setStatus(0);
                        installStatus.setErrorCode(errorCode);
                        installStatus.setAddress(downloadPath);
                        ret = installbean.insertStatus(installStatus);
                        if (!ret) {
                            LOG.error("batchinstall docker error: insert success status to db failed,devId=" + clientEndpoint);
                        }
                    } else {
                        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                        installStatus.setDeviceId(clientEndpoint);
                        installStatus.setPkgname(projectName);
                        installStatus.setTaskname(taskname);
                        installStatus.setVersionname(version);
                        installStatus.setType(type);
                        installStatus.setTarget(target);
                        installStatus.setDevname(devname);
                        Date dt = new Date();
                        installStatus.setTsEnd(dt.getTime());
                        installStatus.setStatus(1);
                        installStatus.setAddress(downloadPath);
                        installStatus.setErrorCode(errorCode);
                        //IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                        ret = installbean.insertStatus(installStatus);
                        if (!ret) {
                            LOG.error("batchinstall docker error: insert fail status to db failed, devId=" + clientEndpoint);
                        }
                        continue;
                    }

                    InstallApkContext installApkContext = new InstallApkContext(downloadPath);
                    installApkContext.setEndpoint(clientEndpoint);
                    installApkContext.setTaskName(taskname);
                    installApkContext.setTarget(target);
                    installApkContext.setPkgName(projectName);
                    installApkContext.setVersionName(version);
                    if (server instanceof LeshanServer) {
                        boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                        if (installRet == false) {
                            LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[post_4_batchdeploy_docker] thread:server type unknown");
                    }

                }
            }
        });
        appt.start();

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

    private void post_4_batchdeploy_linuxpkg(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String productName = parseRequestBody.getReqBodyValue("productname");
        final String version = parseRequestBody.getReqBodyValue("version");
        final String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        final String type = parseRequestBody.getReqBodyValue("type");
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");
        // check Parameter
        if (taskname == null|| taskname.equals("")
                || productName == null|| productName.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        boolean ret1 = false;
        //check taskname is used
        final IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        ret1 = installbean.isDeployNameAndTypeExist(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        int deviceLength = 0;
        if(StringUtils.isBlank(gname)){
            if (clientIds == null|| clientIds.equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("ClientIds empty")).flush();
                return;
            }
            List<String> clientIdlist = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
            }.getType());
            deviceLength = clientIdlist.size();
            final Iterator<String>  it = clientIdlist.iterator();
            Thread appt = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        String clientEndpoint = it.next();
                        String devname = "";
                        boolean ret = false;
                        boolean isChecked = true;
                        int errorCode = OtaCode.NO_ERROR;

                        // save to db
                        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                        installStatus.setDeviceId(clientEndpoint);
                        installStatus.setPkgname(productName);
                        installStatus.setVersionname(version);
                        installStatus.setTaskname(taskname);
                        installStatus.setType(type);
                        installStatus.setDevname(devname);
                        installStatus.setTarget(target);
                        installStatus.setStatus(0);
                        installStatus.setErrorCode(errorCode);
                        installStatus.setAddress(downloadPath);
                        ret = installbean.insertStatus(installStatus);
                        if (!ret) {
                            LOG.error("batchinstall deb error: insert success status to db failed,devId=" + clientEndpoint);
                        }

                        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
                        installApkContext.setEndpoint(clientEndpoint);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setTarget(target);
                        installApkContext.setPkgName(productName);
                        installApkContext.setVersionName(version);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_linuxpkg] thread:server type unknown");
                        }
                    }
                }
            });
            appt.start();
        }else{
            List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
            if (clientDevices == null|| clientDevices.size() == 0) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
                return;
            }
            deviceLength = clientDevices.size();
            final Iterator<ClientDevice>  it = clientDevices.iterator();
            Thread appt = new Thread(new Runnable() {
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
                        ret = installbean.isInstallDevAndTypeAndPkgnameExist(clientEndpoint, type, productName);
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
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                            installStatus.setDeviceId(clientEndpoint);
                            installStatus.setPkgname(productName);
                            installStatus.setVersionname(version);
                            installStatus.setTaskname(taskname);
                            installStatus.setType(type);
                            installStatus.setDevname(devname);
                            installStatus.setTarget(target);
                            installStatus.setStatus(0);
                            installStatus.setErrorCode(errorCode);
                            installStatus.setAddress(downloadPath);
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("batchinstall deb error: insert success status to db failed,devId=" + clientEndpoint);
                            }
                        }else {
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                            installStatus.setDeviceId(clientEndpoint);
                            installStatus.setPkgname(productName);
                            installStatus.setTaskname(taskname);
                            installStatus.setVersionname(version);
                            installStatus.setType(type);
                            installStatus.setTarget(target);
                            installStatus.setDevname(devname);
                            Date dt = new Date();
                            installStatus.setTsEnd(dt.getTime());
                            installStatus.setStatus(1);
                            installStatus.setAddress(downloadPath);
                            installStatus.setErrorCode(errorCode);
                            //IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("batchinstall deb error: insert fail status to db failed, devId=" + clientEndpoint);
                            }
                            continue;
                        }

                        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
                        installApkContext.setEndpoint(clientEndpoint);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setTarget(target);
                        installApkContext.setPkgName(productName);
                        installApkContext.setVersionName(version);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        }else {
                            LOG.error("[post_4_batchdeploy_linuxpkg] thread:server type unknown");
                        }

                    }
                }
            });
            appt.start();
        }

        try{
            if(deviceLength>500){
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


    private void post_4_batchdeploy_file(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String type;
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String filename = parseRequestBody.getReqBodyValue("filename");
        final String savePath = parseRequestBody.getReqBodyValue("savepath");
        final String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");

        // check Parameter
        if (taskname == null|| taskname.equals("")
                || filename == null|| filename.equals("")
                || savePath == null|| savePath.equals("")
                || downloadPath == null|| downloadPath.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        //set type
        type = StatusType.FILE_DEPLOY_BATCH;

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        boolean ret1 = false;
        //check taskname is used
        final IDeviceDeployFileStatusBean deployFileBean = new DeviceDeployFileStatusBean();
        ret1 = deployFileBean.isDeployNameAndTypeExist(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        int deviceLength = 0;
        if(StringUtils.isBlank(gname)){
            if (clientIds == null|| clientIds.equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("ClientIds empty")).flush();
                return;
            }
            List<String> clientIdlist = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
            }.getType());
            deviceLength = clientIdlist.size();

            final Iterator<String> it = clientIdlist.iterator();
            Thread filet = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        String clientEndpoint = it.next();
                        String devname = "";
                        boolean ret = false;
                        int errorCode = OtaCode.NO_ERROR;
                        DeviceDeployFileStatus deployFileStatus = new DeviceDeployFileStatus(clientEndpoint, filename, taskname);
                        deployFileStatus.setSavepath(savePath);
                        deployFileStatus.setType(type);
                        deployFileStatus.setDevname(devname);
                        deployFileStatus.setTarget(target);
                        deployFileStatus.setStatus(0);
                        deployFileStatus.setErrorCode(errorCode);
                        deployFileStatus.setAddress(downloadPath);
                        ret = deployFileBean.insertStatus(deployFileStatus);
                        if (!ret) {
                            LOG.error("batchdeploy_file error: insert success status to db failed, devId=" + clientEndpoint);
                        }


                        DeployFileContext deployFileContext = new DeployFileContext(clientEndpoint, filename, taskname, downloadPath, target);
                        deployFileContext.setSavepath(savePath);

                        if (server instanceof LeshanServer) {
                            boolean fileRet = ((LeshanServer) server).getDeployFileQueue().offer(deployFileContext);
                            if (fileRet == false) {
                                LOG.error("batchdeploy file error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_file] thread:server type unknown");
                        }

                    }
                }
            });
            filet.start();
        }else{
            List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);

            if (clientDevices == null|| clientDevices.size() == 0) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
                return;
            }
            deviceLength = clientDevices.size();
            final Iterator<ClientDevice> it = clientDevices.iterator();
            Thread filet = new Thread(new Runnable() {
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
                        ret = deployFileBean.isInstallDevAndTypeAndFilenameExist(clientEndpoint, target, filename);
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
                            DeviceDeployFileStatus deployFileStatus = new DeviceDeployFileStatus(clientEndpoint, filename, taskname);
                            deployFileStatus.setSavepath(savePath);
                            deployFileStatus.setType(type);
                            deployFileStatus.setDevname(devname);
                            deployFileStatus.setTarget(target);
                            deployFileStatus.setStatus(0);
                            deployFileStatus.setErrorCode(errorCode);
                            deployFileStatus.setAddress(downloadPath);
                            ret = deployFileBean.insertStatus(deployFileStatus);
                            if (!ret) {
                                LOG.error("batchdeploy_file error: insert success status to db failed, devId=" + clientEndpoint);
                            }
                        } else {
                            DeviceDeployFileStatus deployFileStatus = new DeviceDeployFileStatus(clientEndpoint, filename, taskname);
                            deployFileStatus.setSavepath(savePath);
                            deployFileStatus.setType(type);
                            deployFileStatus.setTarget(target);
                            deployFileStatus.setDevname(devname);
                            Date dt = new Date();
                            deployFileStatus.setTsEnd(dt.getTime());
                            deployFileStatus.setStatus(1);
                            deployFileStatus.setAddress(downloadPath);
                            deployFileStatus.setErrorCode(errorCode);
                            //IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                            ret = deployFileBean.insertStatus(deployFileStatus);
                            if (!ret) {
                                LOG.error("atchdeploy_file error: insert fail status to db failed, devId=" + clientEndpoint);
                            }
                            continue;
                        }

                        DeployFileContext deployFileContext = new DeployFileContext(clientEndpoint, filename, taskname, downloadPath, target);
                        deployFileContext.setSavepath(savePath);

                        if (server instanceof LeshanServer) {
                            boolean fileRet = ((LeshanServer) server).getDeployFileQueue().offer(deployFileContext);
                            if (fileRet == false) {
                                LOG.error("batchdeploy file error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_file] thread:server type unknown");
                        }

                    }
                }
            });
            filet.start();
        }


        try{
            if(deviceLength>500){
                Thread.sleep(5000);
            }else {
                Thread.sleep(3000);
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

    private void post_4_batch_exec(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {

        final String type;
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String value = parseRequestBody.getReqBodyValue("value");
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");
        // check Parameter
        if (taskname == null|| taskname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
         if(target.equals("/40005/0/27404")){
             type = StatusType.APP_WHITELIST_BATCH;
         }else{
             resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
             resp.getWriter().format(ResponseError.genResponseError("Target error")).flush();
             return;
         }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

        boolean ret1 = false;
        //check taskname is used
        final IDeviceExecStatusBean execBean = new DeviceExecStatusBean();
        ret1 = execBean.isDeployNameAndTypeExist(taskname, type);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }
        int deviceLength = 0;
        if(StringUtils.isBlank(gname)){
            if (clientIds == null|| clientIds.equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("ClientIds empty")).flush();
                return;
            }

            List<String> clientIdlist = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
            }.getType());
            deviceLength = clientIdlist.size();

            final Iterator<String> it = clientIdlist.iterator();
            Thread exect = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        String clientEndpoint = it.next();
                        String devname = "";
                        boolean ret = false;
                        int errorCode = OtaCode.NO_ERROR;
                        // save to db
                        DeviceExecStatus execStatus = new DeviceExecStatus(clientEndpoint, value, taskname);
                        execStatus.setValue(value);
                        execStatus.setTaskname(taskname);
                        execStatus.setType(type);
                        execStatus.setDevname(devname);
                        execStatus.setTarget(target);
                        execStatus.setStatus(0);
                        execStatus.setErrorCode(errorCode);
                        ret = execBean.insertStatus(execStatus);
                        if (!ret) {
                            LOG.error("batchexec error: insert exec status to db failed, devId=" + clientEndpoint);
                        }

                        ExecContext execContext = new ExecContext(value);
                        execContext.setEndpoint(clientEndpoint);
                        execContext.setTaskName(taskname);
                        execContext.setValue(value);
                        execContext.setTarget(target);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getExecQueue().offer(execContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batch_exec] thread:server type unknown");
                        }

                    }
                }
            });
            exect.start();
        }else{
            List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
            if (clientDevices == null|| clientDevices.size() == 0) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
                return;
            }
            deviceLength = clientDevices.size();

            final Iterator<ClientDevice> it = clientDevices.iterator();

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
                        ret = execBean.isInstallDevAndTypeAndTargetExist(clientEndpoint, type, target);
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
                            DeviceExecStatus execStatus = new DeviceExecStatus(clientEndpoint, value, taskname);
                            execStatus.setValue(value);
                            execStatus.setTaskname(taskname);
                            execStatus.setType(type);
                            execStatus.setDevname(devname);
                            execStatus.setTarget(target);
                            execStatus.setStatus(0);
                            execStatus.setErrorCode(errorCode);
                            ret = execBean.insertStatus(execStatus);
                            if (!ret) {
                                LOG.error("batchexec error: insert exec status to db failed, devId=" + clientEndpoint);
                            }
                        } else {
                            DeviceExecStatus execStatus = new DeviceExecStatus(clientEndpoint, value, taskname);
                            execStatus.setValue(value);
                            execStatus.setType(type);
                            execStatus.setTarget(target);
                            execStatus.setDevname(devname);
                            Date dt = new Date();
                            execStatus.setTsEnd(dt.getTime());
                            execStatus.setStatus(1);
                            execStatus.setErrorCode(errorCode);
                            //IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                            ret = execBean.insertStatus(execStatus);
                            if (!ret) {
                                LOG.error("batchexec error: insert installapp status to db failed, devId=" + clientEndpoint);
                            }
                            continue;
                        }

                        String fullUrl = null;


                        ExecContext execContext = new ExecContext(value);
                        execContext.setEndpoint(clientEndpoint);
                        execContext.setTaskName(taskname);
                        execContext.setValue(value);
                        execContext.setTarget(target);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getExecQueue().offer(execContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batch_exec] thread:server type unknown");
                        }

                    }
                }
            });
            exect.start();
        }


        try{
            if(deviceLength>500){
                Thread.sleep(5000);
            }else {
                Thread.sleep(3000);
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

    private void post_4_batchdeploy_bsp(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String tpdpname = parseRequestBody.getReqBodyValue("dpname");
        final String tpcomment = parseRequestBody.getReqBodyValue("dpcomment");
        final String tpversion = parseRequestBody.getReqBodyValue("version");
        final String boardname = parseRequestBody.getReqBodyValue("boardName");
        final String tpbspimagepath = parseRequestBody.getReqBodyValue("bspimagepath");
        final String clientIds = parseRequestBody.getReqBodyValue("clientIds");

        // check Parameter
        if (tpdpname == null|| tpdpname.equals("")
                || tpcomment == null|| tpcomment.equals("")
                || tpversion == null|| tpversion.equals("")
                || tpbspimagepath == null|| tpbspimagepath.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        final IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        boolean ret1 = false;
        ret1 = upbean.isDpnameExist(tpdpname);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deployname is used, try another")).flush();
            return;
        }
        int deviceLength = 0;
        if(StringUtils.isBlank(gname)){
            if (clientIds == null|| clientIds.equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("ClientIds empty")).flush();
                return;
            }

            List<String> clientIdlist = this.gson.fromJson(clientIds, new TypeToken<List<String>>() {
            }.getType());
            deviceLength = clientIdlist.size();

            final Iterator<String> it = clientIdlist.iterator();
            Thread bspt = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        String clientEndpoint = it.next();
                        String devname = "";
                        boolean ret = false;
                        int errorcode = OtaCode.NO_ERROR;

                        DeviceUpgradeStatus upgradeStatus = new DeviceUpgradeStatus(clientEndpoint, tpdpname, BSP_DEPLOY_NAME, tpversion);
                        upgradeStatus.setComment(tpcomment);
                        upgradeStatus.setBoardname(boardname);
                        upgradeStatus.setDevname(devname);
                        upgradeStatus.setStatus(0);
                        upgradeStatus.setUpdstatus(0);
                        upgradeStatus.setErrorCode(0);
                        upgradeStatus.setAddress(tpbspimagepath);
                        ret = upbean.insertStatus(upgradeStatus, 0L);
                        if (!ret) {
                            LOG.error("batchdeploy error: insert deoloy status to db failed, devId=" + clientEndpoint);
                        }

                        DeployContext dpContext = new DeployContext(tpdpname, BSP_DEPLOY_NAME, tpcomment, tpversion, tpbspimagepath, boardname);
                        dpContext.setEndpoint(clientEndpoint);
                        dpContext.setTarget(target);
                        if (server instanceof LeshanServer) {
                            ret = ((LeshanServer) server).getQueue().offer(dpContext);
                            if (ret == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_bsp] thread:server type unknown");
                        }
                    }
                }
            });
            bspt.start();
        }else{
            ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
            List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
            if (clientDevices == null|| clientDevices.size() == 0) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
                return;
            }
            deviceLength = clientDevices.size();
            final Iterator<ClientDevice> it = clientDevices.iterator();

            Thread bspt = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (it.hasNext()) {
                        ClientDevice device = it.next();
                        String devname = device.getDevName();
                        String clientEndpoint = device.getEndpoint();
                        boolean ret = false;
                        boolean isChecked = true;
                        int errorcode = OtaCode.NO_ERROR;
                        //prepare check
                        ret = upbean.isTypedDeployExist(clientEndpoint, BSP_DEPLOY_NAME);
                        if (ret == true) {
                            errorcode = OtaCode.ERROR_APPLICATION_RUNNING;
                            isChecked = false;
                        }

                        if (device.getIsOnline() == false) {
                            errorcode = OtaCode.ERROR_DEVICE_OFFLINE;
                            isChecked = false;
                        }

                        // save to db
                        if (isChecked) {
                            DeviceUpgradeStatus upgradeStatus = new DeviceUpgradeStatus(clientEndpoint, tpdpname, BSP_DEPLOY_NAME, tpversion);
                            upgradeStatus.setComment(tpcomment);
                            upgradeStatus.setBoardname(boardname);
                            upgradeStatus.setDevname(devname);
                            upgradeStatus.setStatus(0);
                            upgradeStatus.setUpdstatus(0);
                            upgradeStatus.setErrorCode(0);
                            upgradeStatus.setAddress(tpbspimagepath);
                            ret = upbean.insertStatus(upgradeStatus, 0L);
                            if (!ret) {
                                LOG.error("batchdeploy error: insert deoloy status to db failed, devId=" + clientEndpoint);
                            }
                        } else {
                            DeviceUpgradeStatus upgradeStatus = new DeviceUpgradeStatus(clientEndpoint, tpdpname, BSP_DEPLOY_NAME, tpversion);
                            upgradeStatus.setComment(tpcomment);
                            upgradeStatus.setBoardname(boardname);
                            upgradeStatus.setDevname(devname);
                            upgradeStatus.setStatus(0);
                            upgradeStatus.setUpdstatus(1);
                            upgradeStatus.setErrorCode(errorcode);
                            upgradeStatus.setAddress(tpbspimagepath);
                            Date dt = new Date();
                            upgradeStatus.setTsEnd(dt.getTime());
                            ret = upbean.insertStatus(upgradeStatus, 0L);
                            if (!ret) {
                                LOG.error("batchdeploy error: insert deoloy status to db failed, devId=" + clientEndpoint);
                            }
                            continue;
                        }

                        DeployContext dpContext = new DeployContext(tpdpname, BSP_DEPLOY_NAME, tpcomment, tpversion, tpbspimagepath, boardname);
                        dpContext.setEndpoint(clientEndpoint);
                        dpContext.setTarget(target);
                        if (server instanceof LeshanServer) {
                            ret = ((LeshanServer) server).getQueue().offer(dpContext);
                            if (ret == false) {
                                LOG.error("batchdeploy error: queue offer() fail, clientId=" + clientEndpoint);
                                //isChecked = false;
                            }
                        } else {
                            LOG.error("[post_4_batchdeploy_bsp] thread:server type unknown");
                        }
                    }
                }
            });
            bspt.start();
        }


        try{
            if(deviceLength>500){
                Thread.sleep(5000);
            }else {
                Thread.sleep(3000);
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

    private void post_4_windeploy_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null, type = null;
        String target = null;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }


        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String projectName = parseRequestBody.getReqBodyValue("projectname");
        String tool = parseRequestBody.getReqBodyValue("tool");
        String version = parseRequestBody.getReqBodyValue("version");
        String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || projectName == null|| projectName.equals("")
                || version == null|| version.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type

        type = StatusType.WIN_PKG_SINGLE;

        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        //get devname
        String devname = clientDevice.getDevName();

        ret = installbean.isInstallDevAndTypeAndPkgnameExist(clientEndpoint, type, projectName);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }

        if(isReAction = false){
            ret = installbean.isDeployNameAndTypeExist(taskname, type);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
                return;
            }

        }else{
            ret = installbean.isInstallDevExitAndFail(clientEndpoint, taskname);
            if (ret == true) {
                DeviceInstallAppStatus deviceInstallAppStatus = installbean.getStatus(clientEndpoint, taskname, projectName ,version, target);
                if(deviceInstallAppStatus != null){
                    type = deviceInstallAppStatus.getType();
                }

                installbean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type);
            }
        }

        //insert db building install app
        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
        installStatus.setDeviceId(clientEndpoint);
        installStatus.setPkgname(projectName);
        installStatus.setTaskname(taskname);
        installStatus.setTarget(target);
        installStatus.setVersionname(version);
        installStatus.setType(type);
        installStatus.setDevname(devname);
        installStatus.setAddress(downloadPath);
        installStatus.setStatus(0);
        installStatus.setVersioncode(tool);
        installStatus.setErrorCode(0);
        ret = installbean.insertStatus(installStatus);
        if (!ret) {
            LOG.error("reinstall win pkg error: insert install win pkg status to db failed, devId=" + clientEndpoint);
        }

        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
        installApkContext.setEndpoint(clientEndpoint);
        installApkContext.setTaskName(taskname);
        installApkContext.setTarget(target);
        installApkContext.setPkgName(projectName);
        installApkContext.setVersionName(version);
        installApkContext.setVersionCode(tool);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
            if(installRet == false){
                LOG.error("reinstall win package error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }
    //post docker
    private void post_4_dockerdeploy_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null, type = null;
        String target = null;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }


        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String projectName = parseRequestBody.getReqBodyValue("projectname");
        String version = parseRequestBody.getReqBodyValue("version");
        String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || projectName == null|| projectName.equals("")
                || version == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
        if(target.equals(StatusType.DOCKER_INSTALL_TARGET)
        ||target.equals(StatusType.DOCKER_UNINSTALL_TARGET)
        ||target.equals(StatusType.SWARM_INSTALL_TARGET)
        ||target.equals(StatusType.SWARM_UNINSTALL_TARGET)){
            type = StatusType.DOCKER_DEPLOY_SINGLE;
        }
        else if(target.equals(StatusType.COMPOSE_RESTART_TARGET)||
                target.equals(StatusType.COMPOSE_START_TARGET)||
                target.equals(StatusType.COMPOSE_STOP_TARGET)||
                target.equals(StatusType.SWARM_RESTART_TARGET)||
                target.equals(StatusType.SWARM_START_TARGET)||
                target.equals(StatusType.SWARM_STOP_TARGET)
        ){
            type = StatusType.COMPOSE_EXEC_SINGLE;
        }else if(
                target.equals(StatusType.SWARM_CONTENT_TARGET)
        ){
            type = StatusType.SERVICE_EXEC_SINGLE;
        }else if(target.equals(StatusType.CDS_START_APP)||
                target.equals(StatusType.CDS_STOP_APP)||
                target.equals(StatusType.CDS_WARM_APP)||
                target.equals(StatusType.CDS_COLD_APP)||
                target.equals(StatusType.CDS_ORIGIN_APP)||
                target.equals(StatusType.CDS_DEPLOY_APP)||
                target.equals(StatusType.CDS_RELOAD_APP)){
            type = StatusType.CDS_APP_SINGLE;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target not support")).flush();
            return;
        }

        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        //get devname
        String devname = clientDevice.getDevName();

        ret = installbean.isInstallDevAndTypeAndPkgnameExist(clientEndpoint, type, projectName);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }

        if(isReAction = false){
            ret = installbean.isDeployNameAndTypeExist(taskname, type);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
                return;
            }

        }else{
            ret = installbean.isInstallDevExitAndFail(clientEndpoint, taskname);
            if (ret == true) {
                DeviceInstallAppStatus deviceInstallAppStatus = installbean.getStatus(clientEndpoint, taskname, projectName ,version, target);
                if(deviceInstallAppStatus != null){
                    type = deviceInstallAppStatus.getType();
                }

                installbean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type);
            }
        }

        //insert db building install app
        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
        installStatus.setDeviceId(clientEndpoint);
        installStatus.setPkgname(projectName);
        installStatus.setTaskname(taskname);
        installStatus.setTarget(target);
        installStatus.setVersionname(version);
        installStatus.setType(type);
        installStatus.setDevname(devname);
        installStatus.setAddress(downloadPath);
        installStatus.setStatus(0);
        installStatus.setErrorCode(0);
        ret = installbean.insertStatus(installStatus);
        if (!ret) {
            LOG.error("reinstallapp error: insert installapp status to db failed, devId=" + clientEndpoint);
        }


        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
        installApkContext.setEndpoint(clientEndpoint);
        installApkContext.setTaskName(taskname);
        installApkContext.setTarget(target);
        installApkContext.setPkgName(projectName);
        installApkContext.setVersionName(version);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
            if(installRet == false){
                LOG.error("reinstall docker error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }
    //post install deb package
    private void post_4_linuxpkgdeploy_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String type = parseRequestBody.getReqBodyValue("type");
        String clientEndpoint = null;
        String target = null;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }


        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String productName = parseRequestBody.getReqBodyValue("productname");
        String version = parseRequestBody.getReqBodyValue("version");
        String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || productName == null|| productName.equals("")
                || version == null|| version.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type

        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        //get devname
        String devname = clientDevice.getDevName();

        ret = installbean.isInstallDevAndTypeAndPkgnameExist(clientEndpoint, type, productName);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }

        if(isReAction = false){
            ret = installbean.isDeployNameAndTypeExist(taskname, type);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
                return;
            }

        }else{
            ret = installbean.isInstallDevExitAndFail(clientEndpoint, taskname);
            if (ret == true) {
                DeviceInstallAppStatus deviceInstallAppStatus = installbean.getStatus(clientEndpoint, taskname, productName ,version, target);
                if(deviceInstallAppStatus != null){
                    type = deviceInstallAppStatus.getType();
                }

                installbean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type);
            }
        }

        //insert db building install app
        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
        installStatus.setDeviceId(clientEndpoint);
        installStatus.setPkgname(productName);
        installStatus.setTaskname(taskname);
        installStatus.setTarget(target);
        installStatus.setVersionname(version);
        installStatus.setType(type);
        installStatus.setDevname(devname);
        installStatus.setAddress(downloadPath);
        installStatus.setStatus(0);
        installStatus.setErrorCode(0);
        ret = installbean.insertStatus(installStatus);
        if (!ret) {
            LOG.error("reinstallapp error: insert installapp status to db failed, devId=" + clientEndpoint);
        }

        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
        installApkContext.setEndpoint(clientEndpoint);
        installApkContext.setTaskName(taskname);
        installApkContext.setTarget(target);
        installApkContext.setPkgName(productName);
        installApkContext.setVersionName(version);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
            if(installRet == false){
                LOG.error("reinstall docker error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }
    private void post_4_appdeploy_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null, type = null;
        String target = null;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }
        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String filename = parseRequestBody.getReqBodyValue("filename");
        String pkgName = parseRequestBody.getReqBodyValue("pkgname");
        String versionname = parseRequestBody.getReqBodyValue("version");
        String versioncode = parseRequestBody.getReqBodyValue("versioncode");
        String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || filename == null|| filename.equals("")
                || pkgName == null|| pkgName.equals("")
                || versioncode == null|| versioncode.equals("")
                || versionname == null|| versionname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        //set type
        if(target.equals(StatusType.APP_INSTALL_TARGET)){
            type = StatusType.APP_INSTALL_SINGLE;
        }
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        //get devname
        String devname = clientDevice.getDevName();

        ret = installbean.isInstallDevAndTypeExist(clientEndpoint, type);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }

        if(isReAction = false){
            ret = installbean.isDeployNameAndTypeExist(taskname, type);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
                return;
            }

        }else{
            ret = installbean.isInstallDevExitAndFail(clientEndpoint, taskname);
            if (ret == true) {
                DeviceInstallAppStatus deviceInstallAppStatus = installbean.getStatus(clientEndpoint, taskname, pkgName ,versionname, target);
                if(deviceInstallAppStatus != null){
                    type = deviceInstallAppStatus.getType(); 
                }

                installbean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type);
            }
        }

        //insert db building install app
        DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus(clientEndpoint,filename, pkgName, versionname);
        installStatus.setTaskname(taskname);
        installStatus.setTarget(target);
        installStatus.setVersioncode(versioncode);
        installStatus.setType(type);
        installStatus.setDevname(devname);
        installStatus.setAddress(downloadPath);
        installStatus.setStatus(0);
        installStatus.setErrorCode(0);
        ret = installbean.insertStatus(installStatus);
        if (!ret) {
            LOG.error("reinstallapp error: insert installapp status to db failed, devId=" + clientEndpoint);
        }



        InstallApkContext installApkContext = new InstallApkContext(String.format("%s/%s", downloadPath, filename));
        installApkContext.setEndpoint(clientEndpoint);
        installApkContext.setVersionCode(versioncode);
        installApkContext.setTaskName(taskname);
        installApkContext.setTarget(target);
        installApkContext.setPkgName(pkgName);
        installApkContext.setVersionName(versionname);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
            if(installRet == false){
                LOG.error("reinstallapp error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_4_filedeploy_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null, type = null;
        String target = null;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }


        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String filename = parseRequestBody.getReqBodyValue("filename");
        String savePath = parseRequestBody.getReqBodyValue("savepath");
        String downloadPath = parseRequestBody.getReqBodyValue("downloadpath");
        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || filename == null|| filename.equals("")
                || savePath == null|| savePath.equals("")
                || downloadPath == null|| downloadPath.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type

        type = StatusType.FILE_DEPLOY_SINGLE;

        IDeviceDeployFileStatusBean deployFileBean = new DeviceDeployFileStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        //get devname
        String devname = clientDevice.getDevName();

        ret = deployFileBean.isInstallDevAndTypeAndFilenameExist(clientEndpoint, target, filename);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }

        if(isReAction = false){
            ret = deployFileBean.isDeployNameAndTypeExist(taskname, type);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
                return;
            }

        }else{
            ret = deployFileBean.isInstallDevExitAndFail(clientEndpoint, taskname, filename);
            if (ret == true) {
                DeviceDeployFileStatus deviceDeployFileStatus = deployFileBean.getStatus(clientEndpoint, taskname, target, filename);
                if(deviceDeployFileStatus != null){
                    type = deviceDeployFileStatus.getType();
                }

                deployFileBean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type);
            }
        }

        //insert db building install app
        DeviceDeployFileStatus deviceDeployFileStatus = new DeviceDeployFileStatus(clientEndpoint,filename, taskname);
        deviceDeployFileStatus.setTarget(target);
        deviceDeployFileStatus.setSavepath(savePath);
        deviceDeployFileStatus.setType(type);
        deviceDeployFileStatus.setDevname(devname);
        deviceDeployFileStatus.setAddress(downloadPath);
        deviceDeployFileStatus.setStatus(0);
        deviceDeployFileStatus.setErrorCode(0);
        ret = deployFileBean.insertStatus(deviceDeployFileStatus);
        if (!ret) {
            LOG.error("single filedeploy error: insert installapp status to db failed, devId=" + clientEndpoint);
        }

        DeployFileContext deployFileContext = new DeployFileContext(clientEndpoint, filename, taskname, downloadPath, target);
        deployFileContext.setSavepath(savePath);
        if (server instanceof LeshanServer) {
            boolean fileRet = ((LeshanServer) server).getDeployFileQueue().offer(deployFileContext);
            if (fileRet == false) {
                LOG.error("single deploy file error: queue offer() fail, clientId=" + clientEndpoint);
                //isChecked = false;
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }
    //sync
    private void post_4_exec_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null, type = null;
        String target = null;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }


        boolean ret = false;
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String value = parseRequestBody.getReqBodyValue("value");
        // check Parameter
        if (clientEndpoint== null|| clientEndpoint.equals("")
                || taskname == null|| taskname.equals("")
                || value == null|| value.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
        if(target.equals("/40005/0/27404")){
            type = StatusType.APP_WHITELIST_BATCH;
        }
        IDeviceExecStatusBean execStatusBean = new DeviceExecStatusBean();

        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        String devname = clientDevice.getDevName();
        ret = execStatusBean.isInstallDevAndTypeAndTargetExist(clientEndpoint, type, target);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }

        if(isReAction = false){
            ret = execStatusBean.isDeployNameAndTypeExist(taskname, type);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
                return;
            }

        }else{
            ret = execStatusBean.isInstallDevExitAndFail(clientEndpoint, taskname);
            if (ret == true) {
                DeviceExecStatus deviceExecStatus = execStatusBean.getStatus(clientEndpoint, taskname, target);
                if(deviceExecStatus != null){
                    type = deviceExecStatus.getType();
                }

                execStatusBean.deleteStatusByDevIDAndTaskname(clientEndpoint, taskname, type);
            }
        }

        //insert db building exec
        DeviceExecStatus execStatus = new DeviceExecStatus(clientEndpoint,value, taskname);
        execStatus.setTarget(target);
        execStatus.setType(type);
        execStatus.setDevname(devname);
        execStatus.setStatus(0);
        execStatus.setErrorCode(0);
        ret = execStatusBean.insertStatus(execStatus);
        if (!ret) {
            LOG.error("exec error: insert exec status to db failed, devId=" + clientEndpoint);
        }

        ExecContext execContext = new ExecContext(value);
        execContext.setEndpoint(clientEndpoint);
        execContext.setValue(value);
        execContext.setTaskName(taskname);
        execContext.setTarget(target);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getExecQueue().offer(execContext);
            if(installRet == false){
                LOG.error("exec error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }


    private void post_4_bspdeploy_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null;
        String target = null;
        String dpname = null, version = null, bspimagepath, comment = "", boardname;
        if(isReAction){
            clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
            target = StringUtils.removeStart(req.getPathInfo(),  "/redeploy");
        }else{
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        }


        boolean isBspDeploy = false;
        dpname = parseRequestBody.getReqBodyValue("dpname");
        comment = parseRequestBody.getReqBodyValue("dpcomment");
        version = parseRequestBody.getReqBodyValue("version");
        boardname = parseRequestBody.getReqBodyValue("boardName");
        bspimagepath = parseRequestBody.getReqBodyValue("bspimagepath");
        // check Parameter
        if (dpname== null|| dpname.equals("")
                || comment == null|| comment.equals("")
                || version == null|| version.equals("")
                || bspimagepath == null|| bspimagepath.equals("")
                || clientEndpoint == null || clientEndpoint.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        boolean ret = false;
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        if(isReAction == false){
            ret = upbean.isDpnameExist(dpname);
            if (ret == true) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Deployname is used, try another")).flush();
                return;
            }
        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }


        ret = upbean.isTypedDeployExist(clientEndpoint, BSP_DEPLOY_NAME);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("A deploy of this type is running")).flush();
            MqttMessageTracer.trace(clientEndpoint, ResponseError.genCommlogError(clientEndpoint, "a deploy of this type is running"));
            return;
        }

        isBspDeploy = true;

        try {
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                String devname = client.getDevName();
                String response = null;
                //ExecuteRequest request = new ExecuteRequest(target);
                LwM2mResponse cResponse = this.writeRequest(client, target, req, resp, parseRequestBody);
                // bspdeploy: save to db
                if (cResponse == null) {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("Request timeout")).flush();
                    return;
                } else {
                    if(cResponse.getCode() == ResponseCode.CHANGED) {
                        if (isBspDeploy) {
                            synchronized (LockObject.class) {
                                if(isReAction == true){
                                    ret = upbean.isDpnameExistAndFail(clientEndpoint, dpname);
                                    if (ret == true) {
                                        // delete this exist and fail deploy
                                        upbean.deleteStatus(clientEndpoint, dpname, BSP_DEPLOY_NAME, version);
                                    }
                                }

                                DeviceUpgradeStatus deviceStatus = upbean.getStatus(clientEndpoint, dpname, BSP_DEPLOY_NAME, version);
                                if (deviceStatus == null) {
                                    // insert
                                    //boolean ret = false;
                                    Date dt = new Date();
                                    Long time = dt.getTime();
                                    DeviceUpgradeStatus upgradeStatus = new DeviceUpgradeStatus(clientEndpoint, dpname, BSP_DEPLOY_NAME, version);
                                    upgradeStatus.setComment(comment);
                                    upgradeStatus.setDevname(devname);
                                    upgradeStatus.setBoardname(boardname);
                                    upgradeStatus.setStatus(0);
                                    upgradeStatus.setUpdstatus(0);
                                    upgradeStatus.setErrorCode(0);
                                    upgradeStatus.setAddress(bspimagepath);
                                    ret = upbean.insertStatus(upgradeStatus, time);
                                    if (!ret) {
                                        LOG.error("ClientServlet insert bsp db failed, id=" + clientEndpoint);
                                    }
                                }
                            }
                        }
                        JSONObject repResult = new JSONObject();
                        repResult.put("status", ResponseCode.CHANGED);
                        resp.setStatus(HttpServletResponse.SC_OK);
                        resp.getWriter().println(repResult);
                    }else {
                        response = this.gson.toJson(cResponse);
                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        resp.setContentType("application/json");
                        resp.getOutputStream().write(response.getBytes("UTF-8"));
                        return;
                    }
                }

            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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
        return;
    }

    private void post_4_exec(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null;
        String target = null;
        clientEndpoint = path[0];
        try {
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
                ExecuteRequest request = new ExecuteRequest(target);
                LwM2mResponse cResponse = server.send(client, request);
                processDeviceResponse(resp, cResponse, "post");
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

    private void post_1_batchdelete(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String endpointsJson = parseRequestBody.getReqBodyValue("endpoints");
        if (endpointsJson == null || endpointsJson.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Devices is null")).flush();
            return;
        }
        List<String> endpointlist = this.gson.fromJson(endpointsJson, new TypeToken<List<String>>() {
        }.getType());

        if (endpointlist.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("The deleted device is empty")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            for (String endpoint : endpointlist) {
                ClientDeviceBean deviceBean = new ClientDeviceBean();
                ClientDevice device = deviceBean.getClientDeviceByEp(endpoint);
                if (device.getIsOnline()){
                    Client client = server.getClientRegistry().get(endpoint);
                    if (client != null) {
                        int rscId = Integer.valueOf(StatusType.FORCE_OFFLINE_AGENT.substring(StatusType.FORCE_OFFLINE_AGENT.lastIndexOf("/") + 1));
                        server.send(client, new WriteRequest(StatusType.FORCE_OFFLINE_AGENT,
                                new LwM2mResource(rscId, Value.newStringValue("")), ContentFormat.TEXT, true));
                    }
                }
                if(deviceBean.deleteClientDeviceByEp(endpoint)){
                    if(!isDelete){
                        isDelete = true;
                    }
                    ClientManager.delete(endpoint);
                    IDeviceRecordBean deviceRecordBean = new DeviceRecordBean();
                    DeviceRecord deviceRecord = deviceRecordBean.getRecordByDeviceId(endpoint);
                    if(deviceRecord == null){
                        deviceRecord = new DeviceRecord();
                        deviceRecord.setDeviceId(endpoint);
                        if(deviceRecordBean.insertRecord(deviceRecord)){
                            LOG.info("Insert device delete record successful");
                        }else{
                            LOG.info("Insert device delete record failed");
                        }
                    }
                    //delete maintain map
                    Maintain maintain = Maintain.getInstance(server.getClientRegistry());
                    maintain.deleteMaintainMap(endpoint);
                    if(!StringUtils.isEmpty(device.getIbmcId())){
                        IBMCMaintain ibmcMaintain = IBMCMaintain.getInstance();
                        String ibmcId = device.getIbmcId();
                        ibmcMaintain.deleteMaintainMap(ibmcId);
                        SimpleMqttClient.ibmcStatusMap.remove(ibmcId);
                    }
                }
            }
            JSONObject repResult = new JSONObject();
            if (isDelete) {

                repResult.put("status", ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete client device error")).flush();
                return;
            }
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
            return;
        }
    }

    private void post_2_create(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = null;
        String target = null;
        String dpname = null, version = null, bspimageurl, comment = "";
        clientEndpoint = path[0];
        target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        String endpointsJson = parseRequestBody.getReqBodyValue("endpoints");
        try {
            clientEndpoint = path[0];
            target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                LwM2mResponse cResponse = this.createRequest(client, target, req, resp, parseRequestBody);
                processDeviceResponse(resp, cResponse, "post");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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
        return;
    }
    //wordorder deploy
    private void post_1_deploy_wd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String clientEndpoint = null;
        String target = null;
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
        String stime = parseRequestBody.getReqBodyValue("time");
        if (wdname == null || wdname.equals("") || taskname == null || taskname.equals("") || clientEndpoint == null || clientEndpoint.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
//        System.out.println(stime);

        if(StringUtils.isNotBlank(stime)&&Long.valueOf(stime)< new Date().getTime()){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Schedule time expiration")).flush();
            return;
        }

        WorkorderBean workorderBean = new WorkorderBean();
        WorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        Workorder workorder = workorderBean.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname does not exist")).flush();
            return;
        }



        boolean ret1 = false;
        ret1 = workorderStatusBean.isTasknameExist(taskname);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        String devname = clientDevice.getDevName();

        WorkorderItemBean workorderItemBean = new WorkorderItemBean();
        List<WorkorderItem> workorderItems = workorderItemBean.getStatusByWdname(wdname);
        if(workorderItems == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("This wordorder is empty")).flush();
            return;
        }

        if (clientDevice.getIsOnline() == false){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Client is offline")).flush();
            return;
        }

        WorkorderStatus[] workorderStatuses = workorderStatusBean.getRuningStatus();
        boolean runRes = false;
        if(workorderStatuses != null){
            for(WorkorderStatus workorderStatus: workorderStatuses){
                if(workorderStatus.getTaskname() != taskname && workorderStatus.getDeviceId().equals(clientEndpoint)){
                    runRes = true;
                }
            }
        }
        if(runRes){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A deploy of this type is running")).flush();
            return;
        }

        Iterator<WorkorderItem> it = workorderItems.iterator();
        List<WorkorderContext> wdInstallContextList = new CopyOnWriteArrayList<>();
        List<WorkorderContext> wdKioskContextList = new CopyOnWriteArrayList<>();
        List<WorkorderContext> wdBootanimationContextList = new CopyOnWriteArrayList<>();
        List<WorkorderContext> wdSettingContextList = new CopyOnWriteArrayList<>();
        WorkorderContext workorderContext = null;
        while (it.hasNext()) {
            WorkorderItem workorderItem = it.next();
            boolean isChecked = true, ret=false;
            int errorCode = OtaCode.NO_ERROR;
            String filename = workorderItem.getFilename();
            String pkgName = workorderItem.getPkgname();
            String versionname = workorderItem.getVersionname();
            String address = String.format("%s/%s", workorderItem.getAddress(), filename );
            if(workorderItem.getTarget().equals(StatusType.DOCKERCOMPOSE_WD_TARGET)
            ||workorderItem.getTarget().equals(StatusType.DOCKERSWARM_WD_TARGET)){
                address =  workorderItem.getAddress();
            }

            target = workorderItem.getTarget();
            String versioncode = workorderItem.getVersioncode();

            // save to db
            WorkorderStatus workorderStatus = new WorkorderStatus(taskname, address, pkgName, filename, versionname);
            workorderStatus.setDevname(devname);
            Date dt = new Date();
            workorderStatus.setVersioncode(versioncode);
            workorderStatus.setTsEnd(dt.getTime());
            workorderStatus.setTarget(target);
            workorderStatus.setDeviceId(clientEndpoint);
            workorderStatus.setStatus(0);
            workorderStatus.setStime(stime);
            workorderStatus.setErrorCode(errorCode);
            workorderStatus.setWorkorder(workorder);
            ret = workorderStatusBean.insertStatus(workorderStatus);
            if (!ret) {
                LOG.error("[post_1_deploy_wd]insert error: insert status to db failed, devId=" + clientEndpoint+ ",filename="+filename);
            }
            //save workorderContext

            workorderContext = new WorkorderContext(address);
            workorderContext.setVersionCode(versioncode);
            workorderContext.setEndpoint(clientEndpoint);
            workorderContext.setTaskName(taskname);
            workorderContext.setTarget(target);
            workorderContext.setPkgName(pkgName);
            workorderContext.setVersionName(versionname);
            workorderContext.setScheduleTime(stime);
            if(target.equals(StatusType.INSTALL_WD_TARGET)){
                wdInstallContextList.add(workorderContext);
            }else if(target.equals(StatusType.KIOSK_WD_TARGET)){
                wdKioskContextList.add(workorderContext);
            }else if(target.equals(StatusType.EXTEND_PUT_TARGET)){
                wdSettingContextList.add(workorderContext);
            }else{
                wdBootanimationContextList.add(workorderContext);
            }

        }
        if (server instanceof LeshanServer) {

            if(wdKioskContextList.size() > 0)
                wdInstallContextList.addAll(wdKioskContextList);
            if(wdBootanimationContextList.size() > 0)
                wdInstallContextList.addAll(wdBootanimationContextList);
            if(wdSettingContextList.size()> 0 )
                wdInstallContextList.addAll(wdSettingContextList);
            boolean installRet = ((LeshanServer) server).getWorkorderQueue().offer(wdInstallContextList);
            if (installRet == false) {
                LOG.error("[post_1_deploy_wd]deploy error: queue offer() fail, clientId=" + clientEndpoint);
                //isChecked = false;
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_1_redeploy_wd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody, boolean isReAction) throws ServletException, IOException {
        String clientEndpoint = null;
        String target = null;
        boolean isChecked = true, ret=false;
        int errorCode = OtaCode.NO_ERROR;
        List<WorkorderContext> wdContextList = new CopyOnWriteArrayList<>();
        String wsidString = parseRequestBody.getReqBodyValue("wsid");
//        String baseUrl = parseRequestBody.getReqBodyValue("baseurl");
        if (wsidString == null || wsidString.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        long wsid =Long.valueOf(wsidString);

        WorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        WorkorderStatus workorderStatus = workorderStatusBean.getStatusByWsid(wsid);
        String taskname = workorderStatus.getTaskname();
        clientEndpoint = workorderStatus.getDeviceId();
        String filename =workorderStatus.getFilename();
        String pkgName = workorderStatus.getPkgname();
        String stime = workorderStatus.getStime();
        String versionname = workorderStatus.getVersionname();
        String address = workorderStatus.getAddress();
        String versioncode = workorderStatus.getVersioncode();
        target = workorderStatus.getTarget();
        Workorder workorder = workorderStatus.getWorkorder();

        if(StringUtils.isNotBlank(stime)&& (Long.valueOf(stime)< new Date().getTime())){
            isChecked = false;
            errorCode = OtaCode.ERROR_SCHEDULETIME;
        }
        if(workorderStatusBean.isDeployDevExist(clientEndpoint)){
            isChecked = false;
            errorCode = OtaCode.ERROR_APPLICATION_RUNNING;
        }
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        String devname = clientDevice.getDevName();
        if (clientDevice.getIsOnline() == false){
            isChecked = false;
            errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
        }

        //delete old wdstatus
         workorderStatusBean.deleteStatusByWsid(wsid);

        if (isChecked) {
            //boolean ret = false;
            Date dt = new Date();
            workorderStatus.setVersioncode(versioncode);
            workorderStatus.setTsEnd(dt.getTime());
            workorderStatus.setDevname(devname);
            workorderStatus.setTarget(target);
            workorderStatus.setDeviceId(clientEndpoint);
            workorderStatus.setStatus(0);
            workorderStatus.setErrorCode(errorCode);
            workorderStatus.setWorkorder(workorder);
            ret = workorderStatusBean.insertStatus(workorderStatus);
            if (!ret) {
                LOG.error("insert new workorderstatus error: insert installapp status to db failed, devId=" + clientEndpoint+ ",filename="+filename);
            }
            //        String downloadUrl = String.format("%s/%s", address, filename);
            WorkorderContext workorderContext = new WorkorderContext(address);
            workorderContext.setEndpoint(clientEndpoint);
            workorderContext.setVersionCode(versioncode);
            workorderContext.setTaskName(taskname);
            workorderContext.setTarget(target);
            workorderContext.setScheduleTime(String.valueOf(stime));
            workorderContext.setPkgName(pkgName);
            workorderContext.setVersionName(versionname);
            wdContextList.add(workorderContext);
            if (server instanceof LeshanServer) {
                boolean installRet = ((LeshanServer) server).getWorkorderQueue().offer(wdContextList);
                if (installRet == false ) {
                    LOG.error("wd deploy error: queue offer() fail, clientId=" + clientEndpoint);
                    //isChecked = false;
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
                return;
            }
        } else{
            Date dt = new Date();
            workorderStatus.setVersioncode(versioncode);
            workorderStatus.setDevname(devname);
            workorderStatus.setTsEnd(dt.getTime());
            workorderStatus.setStatus(1);
            workorderStatus.setDeviceId(clientEndpoint);
            workorderStatus.setTarget(target);
            workorderStatus.setErrorCode(errorCode);
            workorderStatus.setWorkorder(workorder);
            workorderStatus.setStime(stime);
            ret = workorderStatusBean.insertStatus(workorderStatus);
            if (!ret) {
                LOG.error("insert new workorderstatus error: insert installapp status to db failed, devId=" + clientEndpoint+ ",filename="+filename);
            }
        }

        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_1_batchdeploy_wd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {

        final String wdname = parseRequestBody.getReqBodyValue("wdname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String stime = parseRequestBody.getReqBodyValue("time");
        final String isSupOffline = parseRequestBody.getReqBodyValue("isSupportOffline");

        if (wdname == null || wdname.equals("")
                || taskname == null || taskname.equals("")
                || gname == null || gname.equals("")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        if(StringUtils.isNotBlank(stime)&&(Long.valueOf(stime)< new Date().getTime())){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Schedule time expiration")).flush();
            return;

        }

        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();

//        get all workorderStatus
        final WorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        boolean ret1 = false;
        ret1 = workorderStatusBean.isTasknameExist(taskname);
        if (ret1 == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }

        WorkorderBean workorderBean = new WorkorderBean();
        final Workorder workorder = workorderBean.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname does not exist")).flush();
            return;
        }

        WorkorderItemBean workorderItemBean = new WorkorderItemBean();
        final List<WorkorderItem> workorderItems = workorderItemBean.getStatusByWdname(wdname);
        if(workorderItems == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("This wordorder is empty")).flush();
            return;
        }

        List<ClientDevice> clientDevices = clientDeviceBean.getClientDeviceAllByGroup(gname);
        if (clientDevices == null|| clientDevices.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("No devices on this group")).flush();
            return;
        }

        final Iterator<ClientDevice> dvit = clientDevices.iterator();

        Thread wdt = new Thread(new Runnable() {
            @Override
            public void run() {
                while (dvit.hasNext()){
                    boolean isChecked = true, ret=false;
                    int errorCode = OtaCode.NO_ERROR;
                    int status = OtaCode.OTA_UPDATE_STATUS_IS_RUNNING;
                    ClientDevice clientDevice1 = dvit.next();
                    String devname = clientDevice1.getDevName();
                    String clientEndpoint = clientDevice1.getEndpoint();

                    if (clientDevice1.getIsOnline() == false){
                        isChecked = false;
                        if(isSupOffline != null && isSupOffline.equals("true")){
                            status = OtaCode.OTA_UPDATE_STATUS_WAITING;
                        }else{
                            status = OtaCode.OTA_UPDATE_STATUS_FAIL;
                        }
                        errorCode = OtaCode.ERROR_DEVICE_OFFLINE;
                    }

                    WorkorderStatus[] workorderStatuses = workorderStatusBean.getRuningStatus();
                    boolean runRes = false;
                    if(workorderStatuses != null){
                        for(WorkorderStatus workorderStatus: workorderStatuses){
                            if(workorderStatus.getTaskname() != taskname && workorderStatus.getDeviceId().equals(clientEndpoint)){
                                isChecked = false;
                                status = OtaCode.OTA_UPDATE_STATUS_FAIL;
                                errorCode = OtaCode.ERROR_APPLICATION_RUNNING;
                            }
                        }
                    }

                    List<WorkorderContext> wdInstallContextList = new CopyOnWriteArrayList<>();
                    List<WorkorderContext> wdKioskContextList = new CopyOnWriteArrayList<>();
                    List<WorkorderContext> wdBootanimationContextList = new CopyOnWriteArrayList<>();
                    List<WorkorderContext> wdSettingContextList = new CopyOnWriteArrayList<>();
                    Iterator<WorkorderItem> wdit = workorderItems.iterator();
                    WorkorderContext workorderContext = null;
                    while (wdit.hasNext()) {
                        WorkorderItem workorderItem = wdit.next();

                        String filename = workorderItem.getFilename();
                        String pkgName = workorderItem.getPkgname();
                        String versionname = workorderItem.getVersionname();
                        String address = String.format("%s/%s", workorderItem.getAddress(), filename);
                        if(workorderItem.getTarget().equals(StatusType.DOCKERCOMPOSE_WD_TARGET)
                                ||workorderItem.getTarget().equals(StatusType.DOCKERSWARM_WD_TARGET)){
                            address =  workorderItem.getAddress();
                        }
                        String versioncode = workorderItem.getVersioncode();
                        String target = workorderItem.getTarget();
                        // save to db and when check fail continue
                        if (isChecked) {
                            WorkorderStatus workorderStatus = new WorkorderStatus(taskname, address, pkgName, filename, versionname);
                            Date dt = new Date();
                            workorderStatus.setVersioncode(versioncode);
                            workorderStatus.setDevname(devname);
                            workorderStatus.setTsEnd(dt.getTime());
                            workorderStatus.setTarget(target);
                            workorderStatus.setDeviceId(clientEndpoint);
                            workorderStatus.setStatus(status);
                            workorderStatus.setErrorCode(errorCode);
                            workorderStatus.setStime(stime);
			                workorderStatus.setDpCount(0);
                            workorderStatus.setWorkorder(workorder);
                            ret = workorderStatusBean.insertStatus(workorderStatus);
                            if (!ret) {
                                LOG.error("batch insert workorderstatus error: insert installapp status to db failed, devId=" + clientEndpoint+ ",filename="+filename);
                            }
                        }else {
                            WorkorderStatus workorderStatus = new WorkorderStatus(taskname, address, pkgName, filename, versionname);
                            Date dt = new Date();
                            workorderStatus.setVersioncode(versioncode);
                            workorderStatus.setDevname(devname);
                            workorderStatus.setTsEnd(dt.getTime());
                            workorderStatus.setStatus(status);
                            workorderStatus.setDeviceId(clientEndpoint);
                            workorderStatus.setTarget(target);
                            workorderStatus.setErrorCode(errorCode);
                            workorderStatus.setStime(stime);
        		            workorderStatus.setDpCount(0);
                            workorderStatus.setWorkorder(workorder);
                            ret = workorderStatusBean.insertStatus(workorderStatus);
                            if (!ret) {
                                LOG.error("batch insert workorderstatus error: insert installapp status to db failed, devId=" + clientEndpoint+ ",filename="+filename);
                            }
                            continue;
                        }

                        workorderContext = new WorkorderContext(address);
                        workorderContext.setEndpoint(clientEndpoint);
                        workorderContext.setVersionCode(versioncode);
                        workorderContext.setTaskName(taskname);
                        workorderContext.setTarget(target);
                        workorderContext.setScheduleTime(stime);
                        workorderContext.setPkgName(pkgName);
                        workorderContext.setVersionName(versionname);
                        if(target.equals(StatusType.INSTALL_WD_TARGET)){
                            wdInstallContextList.add(workorderContext);
                        }else if(target.equals(StatusType.KIOSK_WD_TARGET)){
                            wdKioskContextList.add(workorderContext);
                        }else if(target.equals(StatusType.EXTEND_PUT_TARGET)){
                            wdSettingContextList.add(workorderContext);
                        }else{
                            wdBootanimationContextList.add(workorderContext);
                        }
                    }
                    if (server instanceof LeshanServer) {
                        if(wdKioskContextList.size() > 0)
                            wdInstallContextList.addAll(wdKioskContextList);
                        if(wdBootanimationContextList.size() > 0)
                            wdInstallContextList.addAll(wdBootanimationContextList);
                        if(wdSettingContextList.size() > 0)
                            wdInstallContextList.addAll(wdSettingContextList);
                        boolean installRet = ((LeshanServer) server).getWorkorderQueue().offer(wdInstallContextList);
                        if (installRet == false ) {
                            LOG.error("wd batch deploy error: queue offer() fail, clientId=" + clientEndpoint);
                            //isChecked = false;
                        }
                    } else {
                        LOG.error("[post_1_batchdeploy_wd] thread:server type unknown");
                    }
                }
            }
        });
        wdt.start();

        try{
            if(clientDevices.size()>300){
                Thread.sleep(6000);
            }else {
                Thread.sleep(3000);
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

//deviceon profile
    private void post_1_profile_deploy(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        LOG.info("profile enter");
        final String profileVersion = parseRequestBody.getReqBodyValue("profileVersion");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String deviceOtaList = parseRequestBody.getReqBodyValue("deviceOtaList");

        List<JSONObject> otaList = this.gson.fromJson(deviceOtaList, new TypeToken<List<JSONObject>>() {
        }.getType());


        final Iterator<JSONObject> otaIt = otaList.iterator();

        Thread otaTh = new Thread(new Runnable() {
            @Override
            public void run() {
                while (otaIt.hasNext()){
                    JSONObject otaItem = otaIt.next();
                    String deviceId = otaItem.getString("deviceId");
                    JSONArray softwareJsonArray = otaItem.getJSONArray("softwareList");
                    for(int i=0; i<softwareJsonArray.size(); i++){
                        String versionCode = "", pkgName = "", version = "";
                        String softwareInfo = softwareJsonArray.get(i).toString();
                        JSONObject softwareJson = JSONObject.fromObject(softwareInfo);
                        String target = softwareJson.getString("target");
                        String fileName = softwareJson.getString("fileName");
                        if(softwareInfo.contains("pkgName")){
                            pkgName = softwareJson.getString("pkgName");
                        }
                        if(softwareInfo.contains("version")){
                            version = softwareJson.getString("version");
                        }
                        if(softwareInfo.contains("versionCode")){
                            versionCode = softwareJson.getString("versionCode");
                        }
                        String downloadPath = softwareJson.getString("downloadPath");
                        InstallApkContext installApkContext = new InstallApkContext(downloadPath);
                        installApkContext.setEndpoint(deviceId);
                        installApkContext.setTaskName(taskname);
                        installApkContext.setTarget(target);
                        installApkContext.setPkgName(pkgName);
                        installApkContext.setVersionName(version);
                        installApkContext.setVersionCode(versionCode);
                        installApkContext.setFileName(fileName);
                        installApkContext.setProfileVersion(profileVersion);
                        if (server instanceof LeshanServer) {
                            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                            if (installRet == false) {
                                LOG.error("batchdeploy profilt setting error: queue offer() fail, clientId=" + deviceId);
                                //isChecked = false;
                            }
                        }else {
                            LOG.error("[post_4_batchdeploy profilt setting] thread:server type unknown");
                        }
                    }
                }
            }
        });
        otaTh.start();

        try{
            Thread.sleep(3000);

        }catch (Exception e){
            e.printStackTrace();
        }
        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void post_1_screenshotimg(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws IOException {
        DiskFileItemFactory factoy=new DiskFileItemFactory();
        ServletFileUpload sfu=new ServletFileUpload(factoy);
        OutputStream out = null;
        InputStream filecontent = null;
        //解析request
        try {
            List<FileItem> list=sfu.parseRequest(req);
            FileItem ifile = null;
            String saveDir = "";
            String actionId = null;
            for (FileItem fileItem : list) {
                LOG.info("fileItem:"+fileItem.getFieldName());
                if(fileItem.isFormField()){
                    if(fileItem.getFieldName().equals("actionId")) actionId = fileItem.getString("UTF-8");
                    if(fileItem.getFieldName().equals("taskname")) saveDir = fileItem.getString("UTF-8");
                }else{
                    ifile = fileItem;
                }
            }
            actionId = actionId.trim();
            try {
                String ofilename = ifile.getName().toLowerCase();
                String saveAddress = screenShotDir + "/"+ofilename;
                File sf = new File(screenShotDir);
                if(!StringUtils.isEmpty(saveDir)){
                    saveAddress = screenShotDir +"/"+ saveDir+ "/"+ofilename;
                    sf = new File(screenShotDir+"/"+ saveDir);
                }
                if(!sf.exists()){
                    sf.mkdirs();
                }
                out = new FileOutputStream(new File(saveAddress));
                filecontent = ifile.getInputStream();
                int read = 0;
                final byte[] bytes = new byte[1024];
                while ((read = filecontent.read(bytes)) != -1) {
                    out.write(bytes, 0, read);
                }
                LOG.info("actionId:"+actionId+ ";taskname="+saveDir);
                if(!StringUtils.isEmpty(actionId)){
                    if(batchStatusTotal.containsKey(actionId)){
                        int ct = batchStatusTotal.get(actionId);
                        int count = 1;
                        if(batchStatusCount.containsKey(actionId)){
                            count = batchStatusCount.get(actionId);
                            count++;
                        }
                        LOG.info("batch screen total:"+ ct+ ";count="+count);
                        if(count == ct){
//                            LOG.info("batch screen set success");
                            agentLogStatus.put(actionId, "success");
                        }else{
                            batchStatusCount.put(actionId, count);
                        }
                    }else{
                        agentLogStatus.put(actionId, "success");
                    }
                    final String actId = actionId;
                    Thread thread = new Thread() {
                        @Override
                        public void run() {
                            try {
                                Thread.sleep(1000* 100);
                                agentLogStatus.put(actId.trim(), "success");
                                Thread.sleep(1000* 60);
                                if(agentLogStatus.containsKey(actId)){
                                    agentLogStatus.remove(actId);
                                }
                                if(batchStatusCount.containsKey(actId)){
                                    batchStatusCount.remove(actId);
                                }
                                if(batchStatusTotal.containsKey(actId)){
                                    batchStatusTotal.remove(actId);
                                }
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    };
                    thread.start();
                }
                LOG.info("upload screenshot success: deviceId="+ofilename);
                JSONObject result = new JSONObject();
                result.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(result);
                return;
            } catch (FileNotFoundException fne) {
                fne.printStackTrace();
            } catch (Exception ex){
                ex.printStackTrace();
            }finally {
                if (out != null) {
                    out.close();
                }
                if (filecontent != null) {
                    filecontent.close();
                }
            }
        } catch (FileUploadException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
        return;
    }


    private void post_1_agentLog(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        DiskFileItemFactory factoy=new DiskFileItemFactory();
        ServletFileUpload sfu=new ServletFileUpload(factoy);
        OutputStream out = null;
        InputStream filecontent = null;
        String actionId = null;
        FileItem ifile = null;
        //解析request
        try {
            List<FileItem> list=sfu.parseRequest(req);
            for (FileItem fileItem : list) {
                LOG.info("fileItem:"+fileItem.getFieldName());
                if(fileItem.isFormField()){
                    if(fileItem.getFieldName().equals("actionId")) actionId = fileItem.getString("UTF-8");
                }else{
                    ifile = fileItem;
                }
            }
            String ofilename = ifile.getName().toLowerCase();
            LOG.info("filename:"+ofilename);
            String saveAddress = agentLogDir + "/"+ofilename;

            try {
                File sf = new File(agentLogDir);
                if(!sf.exists()){
                    sf.mkdirs();
                }
                out = new FileOutputStream(new File(saveAddress));
                filecontent = ifile.getInputStream();
                int read = 0;
                final byte[] bytes = new byte[1024];

                while ((read = filecontent.read(bytes)) != -1) {
                    out.write(bytes, 0, read);
                }
                LOG.info("actionId:"+actionId);
                if(!StringUtils.isEmpty(actionId)){
                    agentLogStatus.put(actionId.trim(), "success");
                    final String actId = actionId;
                    Thread thread = new Thread() {
                        @Override
                        public void run() {
                            try {
                                Thread.sleep(1000* 60 *10);
                                if(agentLogStatus.containsKey(actId)){
                                    agentLogStatus.remove(actId);
                                }
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    };
                    thread.start();
                }

                LOG.info("upload agent log success, path:"+ saveAddress);
                JSONObject result = new JSONObject();
                result.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(result);
                return;

            } catch (FileNotFoundException fne) {
                fne.printStackTrace();
            } catch (Exception ex){
                ex.printStackTrace();
            }finally {
                if (out != null) {
                    out.close();
                }
                if (filecontent != null) {
                    filecontent.close();
                }
            }
        } catch (FileUploadException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.getWriter().format(ResponseError.genResponseError("Server error")).flush();
        return;
    }

    /**
     * {@inheritDoc}
     */

    private void post_4_execContainer_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String contentJson = parseRequestBody.getReqBodyValue("content");
        String clientEndpoint = path[0];
        String type;
        String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
        if(StringUtils.isBlank(taskname)|| StringUtils.isBlank(contentJson)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<JSONObject> contentlist = this.gson.fromJson(contentJson, new TypeToken<List<JSONObject>>() {
        }.getType());
        if (contentlist.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Container is empty")).flush();
            return;
        }

        if(target.equals(StatusType.CONTAINER_START_TARGET)||
            target.equals(StatusType.CONTAINER_STOP_TARGET)||
            target.equals(StatusType.CONTAINER_KILL_TARGET)||
            target.equals(StatusType.CONTAINER_PAUSE_TARGET)||
            target.equals(StatusType.CONTAINER_RESTART_TARGET)||
            target.equals(StatusType.CONTAINER_REMOVE_TARGET)||
            target.equals(StatusType.CONTAINER_RESUME_TARGET)){
            type = StatusType.CONTAINER_EXEC_SINGLE;
        }else if(target.equals(StatusType.IMAGE_FREMOVE_TARGET)||
            target.equals(StatusType.IMAGE_REMOVE_TARGET)){
            type = StatusType.IMAGE_EXEC_SINGLE;
        }else if(target.equals(StatusType.SERVICE_REMOVE_TARGET)){
            type = StatusType.SERVICE_EXEC_SINGLE;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target not support")).flush();
            return;
        }
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        //get devname
        String devname = clientDevice.getDevName();

        boolean ret = installbean.isInstallDevAndTypeExist(clientEndpoint, type);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }


        ret = installbean.isDeployNameAndTypeExist(taskname, type);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Taskname is used, try another")).flush();
            return;
        }

        for(JSONObject content: contentlist){
//            JSONObject content = JSONObject.fromObject(contentString);
            String containerId = "", containerName = "";
            if(content.has("containerId")){
                containerId = content.getString("containerId");
            }

            if(content.has("name")){
                containerName = content.getString("name");
            }

            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
            installStatus.setDeviceId(clientEndpoint);
            installStatus.setPkgname(containerName);
            installStatus.setTaskname(taskname);
            installStatus.setTarget(target);
            installStatus.setVersionname(containerId);
            installStatus.setType(type);
            installStatus.setDevname(devname);
            installStatus.setStatus(0);
            installStatus.setErrorCode(0);
            ret = installbean.insertStatus(installStatus);
            if (!ret) {
                LOG.error("reexec error: insert installapp status to db failed, devId=" + clientEndpoint);
            }
            String fullUrl = null;


            InstallApkContext installApkContext = new InstallApkContext(fullUrl);
            installApkContext.setEndpoint(clientEndpoint);
            installApkContext.setTaskName(taskname);
            installApkContext.setTarget(target);
            installApkContext.setPkgName(containerName);
            installApkContext.setVersionName(containerId);
            if (server instanceof LeshanServer) {
                boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                if(installRet == false){
                    LOG.error("reexec  error: queue offer() fail, clientId="+clientEndpoint);
                    //isChecked = false;
                }
            }else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
                return;
            }
        }

        //insert db building install app

        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;


    }
    private void post_4_reExecContainer_one(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String containerId = parseRequestBody.getReqBodyValue("containerId");
        String containerName = parseRequestBody.getReqBodyValue("name");
        String clientEndpoint = parseRequestBody.getReqBodyValue("endpoint");
        String target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
        String type;
        if(StringUtils.isBlank(taskname)|| StringUtils.isBlank(containerName)||StringUtils.isBlank(containerId)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //prepare check
        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        ClientDevice clientDevice = clientDeviceBean.getClientDeviceByEp(clientEndpoint);
        if (clientDevice.getIsOnline() == false) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Device is offline")).flush();
            return;
        }
        if(target.equals(StatusType.CONTAINER_START_TARGET)||
                target.equals(StatusType.CONTAINER_STOP_TARGET)||
                target.equals(StatusType.CONTAINER_KILL_TARGET)||
                target.equals(StatusType.CONTAINER_PAUSE_TARGET)||
                target.equals(StatusType.CONTAINER_RESTART_TARGET)||
                target.equals(StatusType.CONTAINER_REMOVE_TARGET)||
                target.equals(StatusType.CONTAINER_RESUME_TARGET)){
            type = StatusType.CONTAINER_EXEC_SINGLE;
        }else if(target.equals(StatusType.IMAGE_FREMOVE_TARGET)||
                target.equals(StatusType.IMAGE_REMOVE_TARGET)){
            type = StatusType.IMAGE_EXEC_SINGLE;
        }else if(target.equals(StatusType.SERVICE_REMOVE_TARGET)){
            type = StatusType.SERVICE_EXEC_SINGLE;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target not support")).flush();
            return;
        }



        boolean ret = installbean.isInstallDevAndTypeExist(clientEndpoint, type);
        if (ret == true) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("A task is running")).flush();
            return;
        }
        DeviceInstallAppStatus deviceInstallAppStatus = installbean.getStatus(clientEndpoint, taskname, containerName, containerId, target);
        deviceInstallAppStatus.setStatus(0);
        deviceInstallAppStatus.setErrorCode(0);
        Date dt = new Date();
        deviceInstallAppStatus.setTs(dt.getTime());
        ret = installbean.updateStatus(deviceInstallAppStatus);
        if (!ret) {
            LOG.error("reexec error: insert installapp status to db failed, devId=" + clientEndpoint);
        }
        String fullUrl = null;


        InstallApkContext installApkContext = new InstallApkContext(fullUrl);
        installApkContext.setEndpoint(clientEndpoint);
        installApkContext.setTaskName(taskname);
        installApkContext.setTarget(target);
        installApkContext.setPkgName(containerName);
        installApkContext.setVersionName(containerId);
        if (server instanceof LeshanServer) {
            boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
            if(installRet == false){
                LOG.error("reexec error: queue offer() fail, clientId="+clientEndpoint);
                //isChecked = false;
            }
        }else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Server type unknown")).flush();
            return;
        }


        //insert db building install app

        JSONObject repResult = new JSONObject();
        repResult.put("status", ResponseCode.CHANGED);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;

    }

    private void post_4_batchexec_container(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        final String type;
        final String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
        final String gname = parseRequestBody.getReqBodyValue("groupname");
        final String taskname = parseRequestBody.getReqBodyValue("taskname");
        final String contentJson = parseRequestBody.getReqBodyValue("content");

        // check Parameter
        if (StringUtils.isBlank(gname)
                || StringUtils.isBlank(taskname)
                || StringUtils.isBlank(contentJson)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }


        //set type
        if(target.equals(StatusType.CONTAINER_START_TARGET)||
                target.equals(StatusType.CONTAINER_STOP_TARGET)||
                target.equals(StatusType.CONTAINER_KILL_TARGET)||
                target.equals(StatusType.CONTAINER_PAUSE_TARGET)||
                target.equals(StatusType.CONTAINER_RESTART_TARGET)||
                target.equals(StatusType.CONTAINER_REMOVE_TARGET)||
                target.equals(StatusType.CONTAINER_RESUME_TARGET)){
            type = StatusType.CONTAINER_EXEC_BATCH;
        }else if(target.equals(StatusType.IMAGE_FREMOVE_TARGET)||
                target.equals(StatusType.IMAGE_REMOVE_TARGET)){
            type = StatusType.IMAGE_EXEC_BATCH;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target not support")).flush();
            return;
        }

        final List<JSONObject> contentlist = this.gson.fromJson(contentJson, new TypeToken<List<JSONObject>>() {
        }.getType());
        if (contentlist.size() == 0) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Container is empty")).flush();
            return;
        }


        ClientDeviceBean clientDeviceBean = new ClientDeviceBean();
        boolean ret1 = false;
        //check taskname is used
        final IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        ret1 = installbean.isDeployNameAndTypeExist(taskname, type);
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
        final Iterator<ClientDevice>  it = clientDevices.iterator();
        Thread appt = new Thread(new Runnable() {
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
                    ret = installbean.isInstallDevAndTypeExist(clientEndpoint,type);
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
                        for(JSONObject content: contentlist){
//            JSONObject content = JSONObject.fromObject(contentString);
                            String containerId = "", containerName = "";
                            if(content.has("containerId")){
                                containerId = content.getString("containerId");
                            }

                            if(content.has("name")){
                                containerName = content.getString("name");
                            }
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                            installStatus.setDeviceId(clientEndpoint);
                            installStatus.setPkgname(containerName);
                            installStatus.setTaskname(taskname);
                            installStatus.setTarget(target);
                            installStatus.setVersionname(containerId);
                            installStatus.setType(type);
                            installStatus.setDevname(devname);
                            installStatus.setStatus(0);
                            installStatus.setErrorCode(0);
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("reexec container error: insert container status to db failed, devId=" + clientEndpoint);
                            }
                            String fullUrl = null;


                            InstallApkContext installApkContext = new InstallApkContext(fullUrl);
                            installApkContext.setEndpoint(clientEndpoint);
                            installApkContext.setTaskName(taskname);
                            installApkContext.setTarget(target);
                            installApkContext.setPkgName(containerName);
                            installApkContext.setVersionName(containerId);
                            if (server instanceof LeshanServer) {
                                boolean installRet = ((LeshanServer) server).getInstallApkQueue().offer(installApkContext);
                                if(installRet == false){
                                    LOG.error("reexec container error: queue offer() fail, clientId="+clientEndpoint);
                                    //isChecked = false;
                                }
                            }
                        }
                    }else{
                        for(JSONObject content: contentlist){
//            JSONObject content = JSONObject.fromObject(contentString);
                            String containerId = content.getString("containerId");
                            String containerName = content.getString("name");
                            DeviceInstallAppStatus installStatus = new DeviceInstallAppStatus();
                            installStatus.setDeviceId(clientEndpoint);
                            installStatus.setPkgname(containerName);
                            installStatus.setTaskname(taskname);
                            installStatus.setTarget(target);
                            installStatus.setVersionname(containerId);
                            installStatus.setType(type);
                            installStatus.setDevname(devname);
                            installStatus.setStatus(1);
                            installStatus.setErrorCode(errorCode);
                            ret = installbean.insertStatus(installStatus);
                            if (!ret) {
                                LOG.error("reexec container error: insert container status to db failed, devId=" + clientEndpoint);
                            }
                        }
                        continue;
                    }
                }
            }
        });
        appt.start();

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
                // eg: /batchdelete -- batch delete
                if(path[0].equals("batchdelete")) {
                    post_1_batchdelete(req, resp, parseRequestBody);
                }else if(path[0].equals("dpwd")){
                    post_1_deploy_wd(req, resp, parseRequestBody, false);
                }else if (path[0].equals("batchdpwd")) {
                    post_1_batchdeploy_wd(req, resp, parseRequestBody);
                }else if(path[0].equals("redpwd")){
                    post_1_redeploy_wd(req, resp, parseRequestBody, true);
                }else if(path[0].equals("screenshotimg")){
                    post_1_screenshotimg(req, resp, parseRequestBody);
                }else if(path[0].equals("agentLog")){
                    post_1_agentLog(req, resp);
                }else if(path[0].equals("profileDeploy")){
                    post_1_profile_deploy(req, resp, parseRequestBody);
                }else {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path or parameter");
                }
                break;
            // /clients/endPoint/LWRequest : do LightWeight M2M create request on a given client.
            case 2:
            case 3:
                post_2_create(req, resp, parseRequestBody);
                break;
            case 4:
                String objectId = path[1];
                String instanceId = path[2];
                String resourceId = path[3];
                if (path[0].equals("batchdeploy")) {
                    String target = StringUtils.removeStart(req.getPathInfo(), "/batchdeploy");
                    // eg: /batchdeploy/40004/0/27308 -- do batch install app
                    if (target.equals(StatusType.APP_INSTALL_TARGET)||
                        target.equals(StatusType.APP_ADD_WL_TARGET)||
                        target.equals(StatusType.APP_REMOVE_WL_TARGET)||
                        target.equals(StatusType.APP_UNINSTALL_TARGET)||
                        target.equals(StatusType.APP_START_TARGET)||
                        target.equals(StatusType.APP_STOP_TARGET)||
                        target.equals(StatusType.APP_ENABLE_TARGET)||
                        target.equals(StatusType.APP_DISABLE_TARGET)||
                        target.equals(StatusType.APP_SETKIOSK_TARGET)||
                        target.equals(StatusType.APP_CANCELKIOSK_TARGET)) {
                        post_4_batchdeploy_app(req, resp, parseRequestBody);
                    }
                    // eg: /batchdeploy/5/1/2 -- do batch bsp deploy
                    else if (target.equals("/5/1/2")) {
                        post_4_batchdeploy_bsp(req, resp, parseRequestBody);
                    }
                    else if(target.equals("/40005/0/27404")){
                        post_4_batch_exec(req, resp, parseRequestBody);
                    }else if(target.equals(StatusType.FILE_DEPLOY_TARGET)){
                        post_4_batchdeploy_file(req, resp, parseRequestBody);
                    }else if(target.equals(StatusType.WIN_INSTALL_TARGET)||
                        target.equals(StatusType.WIN_UPGRADE_TARGET)||
                        target.equals(StatusType.WIN_UNINSTALL_TARGET)||
                        target.equals(StatusType.WZIP_INSTALL_TARGET)||
                        target.equals(StatusType.WZIP_UNINSTALL_TARGET)||
                        target.equals(StatusType.WZIP_UPGRADE_TARGET)){
                        post_4_batchdeploy_winPkg(req, resp, parseRequestBody);
                    }else if(target.equals(StatusType.DOCKER_INSTALL_TARGET)||
                        target.equals(StatusType.DOCKER_UNINSTALL_TARGET)
                        ||target.equals(StatusType.SWARM_INSTALL_TARGET)
                        ||target.equals(StatusType.SWARM_UNINSTALL_TARGET)||
                        target.equals(StatusType.COMPOSE_STOP_TARGET)||
                        target.equals(StatusType.COMPOSE_START_TARGET)||
                        target.equals(StatusType.COMPOSE_RESTART_TARGET)||
                            target.equals(StatusType.SWARM_RESTART_TARGET)||
                            target.equals(StatusType.SWARM_START_TARGET)||
                            target.equals(StatusType.SWARM_STOP_TARGET)||

                            target.equals(StatusType.CDS_START_APP)||
                            target.equals(StatusType.CDS_STOP_APP)||
                            target.equals(StatusType.CDS_WARM_APP)||
                            target.equals(StatusType.CDS_COLD_APP)||
                            target.equals(StatusType.CDS_ORIGIN_APP)||
                            target.equals(StatusType.CDS_DEPLOY_APP)||
                            target.equals(StatusType.CDS_RELOAD_APP)){
                        post_4_batchdeploy_docker(req, resp, parseRequestBody);
                    }else if(target.equals(StatusType.DEB_PKG_INSTALL_TARGET)||
                            target.equals(StatusType.DEB_PKG_UNINSTALL_TARGET)||
                            target.equals(StatusType.DEB_PKG_UPGRADE_TARGET)){
                        post_4_batchdeploy_linuxpkg(req, resp, parseRequestBody);
                    }else if(target.equals(StatusType.CONTAINER_START_TARGET)||
                            target.equals(StatusType.CONTAINER_STOP_TARGET)||
                            target.equals(StatusType.CONTAINER_KILL_TARGET)||
                            target.equals(StatusType.CONTAINER_PAUSE_TARGET)||
                            target.equals(StatusType.CONTAINER_RESTART_TARGET)||
                            target.equals(StatusType.CONTAINER_REMOVE_TARGET)||
                            target.equals(StatusType.CONTAINER_RESUME_TARGET)||
                            target.equals(StatusType.IMAGE_REMOVE_TARGET)||
                            target.equals(StatusType.IMAGE_FREMOVE_TARGET)){
                        post_4_batchexec_container(req, resp, parseRequestBody);
                    }
                    else {
                        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path or parameter");
                    }
                }else if(path[0].equals("redeploy")){
                    String target = StringUtils.removeStart(req.getPathInfo(), "/" + "redeploy");
                    // eg: /redeploy/40004/0/27308 -- do reinstall app
                    if (target.equals(StatusType.APP_INSTALL_TARGET)||
                        target.equals(StatusType.APP_ADD_WL_TARGET)||
                        target.equals(StatusType.APP_REMOVE_WL_TARGET)||
                        target.equals(StatusType.APP_UNINSTALL_TARGET)||
                        target.equals(StatusType.APP_START_TARGET)||
                        target.equals(StatusType.APP_STOP_TARGET)||
                        target.equals(StatusType.APP_ENABLE_TARGET)||
                        target.equals(StatusType.APP_DISABLE_TARGET)||
                        target.equals(StatusType.APP_SETKIOSK_TARGET)||
                        target.equals(StatusType.APP_CANCELKIOSK_TARGET)) {
                        post_4_appdeploy_one(req, resp, parseRequestBody, true);
                    }
                    // eg: /redeploy/5/1/2 -- do a bsp redeploy
                    else if (target.equals("/5/1/2")) {
                        post_4_bspdeploy_one(req, resp, parseRequestBody, true);
                    }
                    else if(target.equals("/40005/0/27404")){
                        post_4_exec_one(req, resp, parseRequestBody, true);
                    }else if(target.equals(StatusType.FILE_DEPLOY_TARGET)){
                        post_4_filedeploy_one(req, resp, parseRequestBody, true);
                    }else if(target.equals(StatusType.WIN_INSTALL_TARGET)
                    || target.equals(StatusType.WIN_UPGRADE_TARGET)
                    ||target.equals(StatusType.WIN_UNINSTALL_TARGET)
                    ||target.equals(StatusType.WZIP_INSTALL_TARGET)||
                            target.equals(StatusType.WZIP_UNINSTALL_TARGET)||
                            target.equals(StatusType.WZIP_UPGRADE_TARGET)){
                        post_4_windeploy_one(req, resp, parseRequestBody, true);
                    }else if(target.equals(StatusType.DOCKER_INSTALL_TARGET)
                            ||target.equals(StatusType.DOCKER_UNINSTALL_TARGET)
                            ||target.equals(StatusType.SWARM_INSTALL_TARGET)
                            ||target.equals(StatusType.SWARM_UNINSTALL_TARGET)||
                            target.equals(StatusType.SWARM_RESTART_TARGET)||
                            target.equals(StatusType.SWARM_START_TARGET)||
                            target.equals(StatusType.SWARM_STOP_TARGET)
                            || target.equals(StatusType.COMPOSE_STOP_TARGET)||
                            target.equals(StatusType.COMPOSE_START_TARGET)||
                            target.equals(StatusType.COMPOSE_RESTART_TARGET)||
                            target.equals(StatusType.SWARM_CONTENT_TARGET)||

                            target.equals(StatusType.CDS_START_APP)||
                            target.equals(StatusType.CDS_STOP_APP)||
                            target.equals(StatusType.CDS_WARM_APP)||
                            target.equals(StatusType.CDS_COLD_APP)||
                            target.equals(StatusType.CDS_ORIGIN_APP)||
                            target.equals(StatusType.CDS_DEPLOY_APP)||
                            target.equals(StatusType.CDS_RELOAD_APP)){
                        post_4_dockerdeploy_one(req, resp, parseRequestBody, true);
                    }else if(target.equals(StatusType.DEB_PKG_INSTALL_TARGET)
                    ||target.equals(StatusType.DEB_PKG_UNINSTALL_TARGET)
                    ||target.equals(StatusType.DEB_PKG_UPGRADE_TARGET)){
                        post_4_linuxpkgdeploy_one(req, resp, parseRequestBody, true);
                    }else if(target.equals(StatusType.CONTAINER_START_TARGET)||
                            target.equals(StatusType.CONTAINER_STOP_TARGET)||
                            target.equals(StatusType.CONTAINER_KILL_TARGET)||
                            target.equals(StatusType.CONTAINER_PAUSE_TARGET)||
                            target.equals(StatusType.CONTAINER_RESTART_TARGET)||
                            target.equals(StatusType.CONTAINER_REMOVE_TARGET)||
                            target.equals(StatusType.CONTAINER_RESUME_TARGET)||
                            target.equals(StatusType.IMAGE_REMOVE_TARGET)||
                            target.equals(StatusType.IMAGE_FREMOVE_TARGET)||
                            target.equals(StatusType.SERVICE_REMOVE_TARGET)){
                        post_4_reExecContainer_one(req, resp, parseRequestBody);
                    }
                    //
                    else {
                        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path or parameter");
                    }
                } else {

                    /*
                    eg: /52:54:4a:96:8d:c2/40004/0/27308 -- do simple app deploy
                    Note: for app simple deploy, it is PUT operation
                    if (objectId.equals("40004") && instanceId.equals("0") && resourceId.equals("27308")) {
                        post_4_appdeploy_one(req, resp, parseRequestBody, false);
                    }
                    */
                    String target = "/"+objectId+"/"+instanceId+"/"+ resourceId;
                    // eg: /52:54:4a:96:8d:c2/5/1/2 -- do a bsp deploy
                    if (objectId.equals("5") && instanceId.equals("1") && resourceId.equals("2")) {
                        post_4_bspdeploy_one(req, resp, parseRequestBody, false);
                        // do single install app
                    }else if(objectId.equals("40004") && instanceId.equals("0") && resourceId.equals("27308")){
                        post_4_appdeploy_one(req, resp, parseRequestBody, false);
                        //do single deploy file
                    }else if(objectId.equals("40003") && instanceId.equals("0") && resourceId.equals("27206")){
                        post_4_filedeploy_one(req, resp, parseRequestBody, false);
                    }else if(objectId.equals("50001") && instanceId.equals("0") &&
                            (resourceId.equals("27301")||resourceId.equals("27303")||resourceId.equals("27302")||
                                    resourceId.equals("28301")|| resourceId.equals("28302")|| resourceId.equals("28303"))){
                        post_4_windeploy_one(req, resp, parseRequestBody, false);
                    }else if(objectId.equals("60001") && instanceId.equals("0") &&
                            (resourceId.equals("27301")||resourceId.equals("27302")||resourceId.equals("27401")||resourceId.equals("27402"))){
                        post_4_dockerdeploy_one(req, resp, parseRequestBody, false);
                    }else if(objectId.equals("60001") && instanceId.equals("0") &&
                            (resourceId.equals("28301")||resourceId.equals("28303")||resourceId.equals("28302"))){
                        post_4_linuxpkgdeploy_one(req, resp, parseRequestBody, false);
                    }else if(objectId.equals("60002")&& instanceId.equals("0")&&
                            (resourceId.equals("1017")|| resourceId.equals("1018")|| resourceId.equals("1019")||
                                    //swarm action
                                    resourceId.equals("1035")||resourceId.equals("1036")||resourceId.equals("1037")||resourceId.equals("1038"))){
                        post_4_dockerdeploy_one(req, resp, parseRequestBody, false);
                    }else if(objectId.equals("60002")&& instanceId.equals("0")&&
                            (resourceId.equals("1009")|| resourceId.equals("1010")|| resourceId.equals("1011")||
                                    resourceId.equals("1012")|| resourceId.equals("1013")|| resourceId.equals("1014")
                                    || resourceId.equals("1015")|| resourceId.equals("1016")|| resourceId.equals("1021")
                                    //service action
                                    ||resourceId.equals("1032"))){
                        post_4_execContainer_one(req, resp, parseRequestBody);
                    }else if( target.equals(StatusType.CDS_START_APP)||
                            target.equals(StatusType.CDS_STOP_APP)||
                            target.equals(StatusType.CDS_WARM_APP)||
                            target.equals(StatusType.CDS_COLD_APP)||
                            target.equals(StatusType.CDS_ORIGIN_APP)||
                            target.equals(StatusType.CDS_DEPLOY_APP)||
                            target.equals(StatusType.CDS_RELOAD_APP)){
                        post_4_dockerdeploy_one(req, resp, parseRequestBody, false);
                    }
                    ///40003/0/27206
                    else {
                        post_4_exec(req, resp);
                    }
                }
                break;
            case 5: {
                // eg: /52:54:4a:96:8d:c2/3/0/10/observe --  do LightWeight M2M observe request on a given client.
                if ("observe".equals(path[path.length - 1])) {
                    post_5_observe_start(req, resp);
                }
                break;
            }
            default: {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
            }
        }
    }

    private void delete_1_deletedevice(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        JSONObject repResult = new JSONObject();
        ClientDeviceBean deviceBean = new ClientDeviceBean();
        ClientDevice device = deviceBean.getClientDeviceByEp(clientEndpoint);
        if (device.getIsOnline()){
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                int rscId = Integer.valueOf(StatusType.FORCE_OFFLINE_AGENT.substring(StatusType.FORCE_OFFLINE_AGENT.lastIndexOf("/") + 1));
                server.send(client, new WriteRequest(StatusType.FORCE_OFFLINE_AGENT,
                        new LwM2mResource(rscId, Value.newStringValue("")), ContentFormat.TEXT, true));
            }
        }
        Boolean isDelete = deviceBean.deleteClientDeviceByEp(clientEndpoint);
        if(isDelete){
            ClientManager.delete(clientEndpoint);
            IDeviceRecordBean deviceRecordBean = new DeviceRecordBean();
            DeviceRecord deviceRecord = deviceRecordBean.getRecordByDeviceId(clientEndpoint);
            if(deviceRecord == null){
                deviceRecord = new DeviceRecord();
                deviceRecord.setDeviceId(clientEndpoint);
                if(deviceRecordBean.insertRecord(deviceRecord)){
                    LOG.info("Insert device delete record successful");
                }else{
                    LOG.info("Insert device delete record failed");
                }
            }
            //delete maintain map
            Maintain maintain = Maintain.getInstance(server.getClientRegistry());
            maintain.deleteMaintainMap(clientEndpoint);
            if(!StringUtils.isEmpty(device.getIbmcId())){
                IBMCMaintain ibmcMaintain = IBMCMaintain.getInstance();
                String ibmcId = device.getIbmcId();
                ibmcMaintain.deleteMaintainMap(ibmcId);
                SimpleMqttClient.ibmcStatusMap.remove(ibmcId);
            }

            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
        }else{
            repResult.put("status", ResponseCode.NOT_FOUND.toString());
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
        PrintWriter toClient = resp.getWriter();
        toClient.println(repResult);
        return;
    }
    private void delete_5_observe(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        try {
            String target = StringUtils.substringsBetween(req.getPathInfo(), clientEndpoint, "/observe")[0];
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                server.getObservationRegistry().cancelObservation(client, target);
                resp.setStatus(HttpServletResponse.SC_OK);
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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
        return;
    }
    private void delete_2_instance(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String clientEndpoint = path[0];
        try {
            String target = StringUtils.removeStart(req.getPathInfo(), "/" + clientEndpoint);
            Client client = server.getClientRegistry().get(clientEndpoint);
            if (client != null) {
                DeleteRequest request = new DeleteRequest(target);
                LwM2mResponse cResponse = server.send(client, request);
                processDeviceResponse(resp, cResponse, "delete");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("No registered client with id '%s'"), clientEndpoint).flush();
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
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 1:
                // delete device by devID
                delete_1_deletedevice(req, resp);
                break;
            case 2:
            case 3:
                // delete resource instance
                delete_2_instance(req, resp);
                break;
            case 5:
                // eg : /00:19:0f:2a:51:f5/3/0/10/observe --  cancel observation for the given resource.
                if ("observe".equals(path[path.length - 1])) {
                    delete_5_observe(req, resp);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void processDeviceResponse(HttpServletResponse resp, LwM2mResponse cResponse, String type) throws IOException {
//        LOG.info("code:"+cResponse.getCode()+", msg:"+cResponse.getErrmsg());
        String response = null;
        int code = -10000;
//        LOG.info(cResponse.getCode().toString());
        if (cResponse == null) {
            JSONObject repResult = new JSONObject();
            repResult.put("status", ResponseCode.BAD_REQUEST);
            repResult.put("code",code);
            repResult.put("msg", "Mqtt request timeout");
            resp.setContentType("application/json");
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        } else {
            response = this.gson.toJson(cResponse);
            if(cResponse.getCode().equals(ResponseCode.CHANGED)
            ||cResponse.getCode().equals(ResponseCode.CONTENT)
            ||cResponse.getCode().equals(ResponseCode.CREATED)
            ||cResponse.getCode().equals(ResponseCode.DELETED)){
                if(type.equals("put")|| type.equals("post") ||type.equals("delete")){
                    JSONObject repResult = new JSONObject();
                    repResult.put("status", ResponseCode.CHANGED);
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().println(repResult);
                    return;
                }else{
                    resp.setContentType("application/json");
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getOutputStream().write(response.getBytes("UTF-8"));
                    return;
                }
            }else if(cResponse.getCode().equals(ResponseCode.BADOPTION)){
                JSONObject repResult = new JSONObject();
                repResult.put("status", ResponseCode.BAD_REQUEST);
                repResult.put("code", VNC_PWD_ERROR_CODE);
                repResult.put("msg", "Password verification failed");
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                //for device return error code, agent return 5.0 "errorCode"
                try{
                    code = Integer.valueOf(cResponse.getErrmsg());
                }catch(Exception e){
                    LOG.error(String.format("%s is not code, skip...", cResponse.getErrmsg()));
                }
                JSONObject repResult = new JSONObject();
                repResult.put("status", ResponseCode.BAD_REQUEST);
                repResult.put("code",code);
                repResult.put("msg", cResponse.getErrmsg());
                resp.setContentType("application/json");
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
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
            String content ="";
            //deviceon
            if(target.equals(DEVICEON_SET_DETECT_PORT)){
                content = parseRequestBody.getReqJsonContentWithoutDecode();
            }else{
                content = parseRequestBody.getReqJsonContent();
            }
            HttpSession session = req.getSession();
            if(target.equals("/5/1/2")){
                String dpname = parseRequestBody.getReqBodyValue("dpname");
                String comment = parseRequestBody.getReqBodyValue("dpcomment");
                String version = parseRequestBody.getReqBodyValue("version");
                String bspimageurl = parseRequestBody.getReqBodyValue("bspimageurl");
                String bspimagepath = parseRequestBody.getReqBodyValue("bspimagepath");
                String boardname = parseRequestBody.getReqBodyValue("boardName");


                JSONObject jsonObj = new JSONObject();
                jsonObj.put("dpname", dpname);
                jsonObj.put("dpcomment", comment);
                jsonObj.put("version", version);
                jsonObj.put("bspimageurl", bspimagepath);
                jsonObj.put("productname", boardname);
                if(bspimagepath.startsWith("s3")){
                    jsonObj.put(LeshanServer.MSGBODYITEM, getBlobInfo());
                }
                content = jsonObj.toString();
                int rscId = Integer.valueOf(target.substring(target.lastIndexOf("/") + 1));
                return server.send(client, new WriteRequest(target,
                        new LwM2mResource(rscId, Value.newStringValue(content)), ContentFormat.TEXT, true));

            }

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

    // TODO refactor the code to remove this method.
    private LwM2mResponse createRequest(
            Client client, String target,
            HttpServletRequest req, HttpServletResponse resp,
            ParseRequestBody parseRequestBody)
            throws IOException {
        Map<String, String> parameters = new HashMap<String, String>();
        String contentType = HttpFields.valueParameters(req.getContentType(), parameters);
        if ("application/json".equals(contentType)) {
//            String content = IOUtils.toString(req.getInputStream(), parameters.get("charset"));
            String content = parseRequestBody.getReqJsonContent();
            LwM2mNode node;
            try {
                node = gson.fromJson(content, LwM2mNode.class);
            } catch (JsonSyntaxException e) {
                throw new IllegalArgumentException("unable to parse json to tlv:" + e.getMessage(), e);
            }
            if (!(node instanceof LwM2mObjectInstance)) {
                throw new IllegalArgumentException("payload must contain an object instance");
            }

            return server.send(client, new CreateRequest(target, (LwM2mObjectInstance) node, ContentFormat.TLV));
        } else {
            throw new IllegalArgumentException("content type " + req.getContentType()
                    + " not supported for write requests");
        }
    }


}
