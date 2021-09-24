package org.eclipse.leshan.standalone.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.bean.DeviceInstallAppStatusBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.entity.DeviceUpgradeStatus;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;
import com.advantech.mdm.dbmger.intf.IDeviceInstallAppStatusBean;
import com.advantech.mdm.dbmger.intf.IDeviceUpgradeStatusBean;
import com.advantech.mdm.dbmger.bean.DeviceUpgradeStatusBean;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseCode;
import com.ibm.mqttv3.binding.ResponseError;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.standalone.servlet.json.UpgradeStatusSerializer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.ParseOtaxml;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.sf.json.JSONObject;

public class DeployServlet extends CommonServlet {

    private static final Logger LOG = LoggerFactory.getLogger(DeployServlet.class);
    public static final int DEPLOY_TIMEOUT = 300*60*1000;//1 hours = 3600*1000 ms
	private final String BSP_DEPLOY_NAME = "sysbsp";
	final int ERROR_NO_ERROR = 0;
	final int ERROR_TIMEOUT = 7;
	final int UPDATE_STAUTS_IDLE = 0;
	final int UPDATE_STAUTS_FAIL = 1;
    final int UPDATE_STAUTS_SUCESS = 2;

    private static final long serialVersionUID = 1L;
    private final Gson gson;

    public DeployServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(DeviceUpgradeStatus.class, new UpgradeStatusSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_1_getstatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String type = body.getReqBodyValue("type");
        if(type == null || type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<DeviceUpgradeStatus> lists;
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        lists = upbean.getStatusByType(type);
        if(lists == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy is not found")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus upgrade : lists) {
            if (upgrade.getUpdstatus() == UPDATE_STAUTS_IDLE && upgrade.getTsBegin() != 0L && timeStamp - upgrade.getTsBegin() > DEPLOY_TIMEOUT) {
                upgrade.setErrorCode(OtaCode.ERROR_DISCARD);
                upgrade.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(upgrade);
            }
        }
        String json = this.gson.toJson(lists.toArray(new  DeviceUpgradeStatus[] {}));
        //String json = "jinxin";
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getstatusbydevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        if(devID == null|| devID.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        List<DeviceUpgradeStatus> deviceUpgradeStatuses = upbean.getStatusByDevid(devID);
        if (deviceUpgradeStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus status: deviceUpgradeStatuses) {
            if (status.getUpdstatus() == UPDATE_STAUTS_IDLE && status.getTsBegin() != 0L && timeStamp - status.getTsBegin() > DEPLOY_TIMEOUT) {
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                status.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceUpgradeStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getstatusbydevidandpage(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        if(devID == null|| devID.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        List<DeviceUpgradeStatus> deviceUpgradeStatuses = upbean.getStatusByDevidAndPage(devID, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (deviceUpgradeStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus status: deviceUpgradeStatuses) {
            if (status.getUpdstatus() == UPDATE_STAUTS_IDLE && status.getTsBegin() != 0L && timeStamp - status.getTsBegin() > DEPLOY_TIMEOUT) {
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                status.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceUpgradeStatuses);
        long count = upbean.getStatusCountByDevid(devID);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getstatusbydevidandpageandstatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        if(devID == null|| devID.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        List<DeviceUpgradeStatus> deviceUpgradeStatuses = upbean.getStatusByDevidAndPage(devID, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (deviceUpgradeStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus upstatus: deviceUpgradeStatuses) {
            if (upstatus.getUpdstatus() == UPDATE_STAUTS_IDLE && upstatus.getTsBegin() != 0L && timeStamp - upstatus.getTsBegin() > DEPLOY_TIMEOUT) {
                upstatus.setErrorCode(OtaCode.ERROR_DISCARD);
                upstatus.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(upstatus);
            }
        }

        String json = this.gson.toJson(deviceUpgradeStatuses);
        long count = upbean.getStatusCountByDevidAndStatus(devID, statusList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getstatusbygroupname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        if(groupname == null|| groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        List<DeviceUpgradeStatus> deviceUpgradeStatuses = upbean.getStatusInGroup(groupname);
        if (deviceUpgradeStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus upstatus: deviceUpgradeStatuses) {
            if (upstatus.getUpdstatus() == UPDATE_STAUTS_IDLE && upstatus.getTsBegin() != 0L && timeStamp - upstatus.getTsBegin() > DEPLOY_TIMEOUT) {
                upstatus.setErrorCode(OtaCode.ERROR_DISCARD);
                upstatus.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(upstatus);
            }
        }

        String json = this.gson.toJson(deviceUpgradeStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getstatusbypageingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        if(groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        List<DeviceUpgradeStatus> deviceUpgradeStatuses = upbean.getStatusInGroupByPage(groupname,Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (deviceUpgradeStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus upstatus: deviceUpgradeStatuses) {
            if (upstatus.getUpdstatus() == UPDATE_STAUTS_IDLE && upstatus.getTsBegin() != 0L && timeStamp - upstatus.getTsBegin() > DEPLOY_TIMEOUT) {
                upstatus.setErrorCode(OtaCode.ERROR_DISCARD);
                upstatus.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(upstatus);
            }
        }

        String json = this.gson.toJson(deviceUpgradeStatuses);
        long count = upbean.getStatusCountInGroup(groupname);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getstatusbypageandstatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        if(groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());

        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        List<DeviceUpgradeStatus> deviceUpgradeStatuses = upbean.getStatusInGroupByPage(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (deviceUpgradeStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(DeviceUpgradeStatus upstatus: deviceUpgradeStatuses) {
            if (upstatus.getUpdstatus() == UPDATE_STAUTS_IDLE && upstatus.getTsBegin() != 0L && timeStamp - upstatus.getTsBegin() > DEPLOY_TIMEOUT) {
                upstatus.setErrorCode(OtaCode.ERROR_DISCARD);
                upstatus.setUpdstatus(UPDATE_STAUTS_FAIL);
                upbean.updateStatus(upstatus);
            }
        }

        String json = this.gson.toJson(deviceUpgradeStatuses);
        long count = upbean.getStatusCountByStatusInGroup(groupname, statusList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_2_getoverviewofdpname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String deployname = body.getReqBodyValue("dpname");
        if(deployname == null|| deployname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject overviewData = new JSONObject();
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        long total = upbean.getStatusCountByDeployName(deployname);
        long deploying = upbean.getStatusCountByDeployName(deployname, UPDATE_STAUTS_IDLE);
        long success = upbean.getStatusCountByDeployName(deployname, UPDATE_STAUTS_SUCESS);
        long fail = upbean.getStatusCountByDeployName(deployname, UPDATE_STAUTS_FAIL);
//            LOG.info("total:"+total+"deploying:"+deploying+"success:"+success+"fail:"+fail);
        if(total>0&& deploying>= 0&& success>= 0&& fail>= 0 ){
            overviewData.put("total", total);
            overviewData.put("deploying",deploying);
            overviewData.put("fail", fail);
            overviewData.put("success", success);
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy name is not found")).flush();
            return;
        }

        resp.setContentType("application/json");
        resp.getOutputStream().write(overviewData.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_getpacks(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String type = body.getReqBodyValue("type");
        String boardname = body.getReqBodyValue("boardname");
        String bdefaultPackageUri = body.getReqBodyValue("bsprooturl");
        if(type == null || type.equals("") || boardname == null || boardname.equals("") || bdefaultPackageUri == null || bdefaultPackageUri.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        if(!type.equals("sysbsp")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("This type is not support")).flush();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(bdefaultPackageUri);
        sb.append("/");
        sb.append(boardname.toLowerCase());
        sb.append("/images.xml");
        String configUrl = sb.toString();
//        LOG.info("config url : " + configUrl);
        JSONObject configJson = new JSONObject();
        JSONObject xmlData = ParseOtaxml.parseUrl(configUrl);
        resp.setContentType("application/json");
        if(xmlData != null){
            configJson.put("status", ResponseCode.CONTENT.toString());
            configJson.put("content", xmlData);
            resp.setStatus(HttpServletResponse.SC_OK);
        }else{
            configJson.put("status", ResponseCode.NOT_FOUND.toString());
            configJson.put("content", "read xml error");
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
        PrintWriter toClient = resp.getWriter();
        toClient.println(configJson);
        return;
    }
        @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;

        if (length < 1) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Invalid path")).flush();
            return;
        }
        String func = null;
        switch (length) {
            case 1:
                func = path[0];
                if(func.equals("status")){
                    get_1_getstatus(req, resp, parseRequestBody);
                }else if(func.equals("bydevid")){
                    get_1_getstatusbydevid(req, resp, parseRequestBody);
                }
                else if(func.equals("bydevidandpage")){
                    get_1_getstatusbydevidandpage(req, resp, parseRequestBody);
                }
                else if(func.equals("bydevidandpageandstatus")){
                    get_1_getstatusbydevidandpageandstatus(req, resp, parseRequestBody);
                }else if(func.equals("bygroupname")){
                    get_1_getstatusbygroupname(req, resp, parseRequestBody);
                }
                else if(func.equals("bypageingroup")){
                    get_1_getstatusbypageingroup(req, resp, parseRequestBody);
                }
                else if(func.equals("bypageandstatusingroup")){
                    get_1_getstatusbypageandstatusingroup(req, resp, parseRequestBody);
                }
                else if(func.equals("package")){
                    get_1_getpacks(req, resp, parseRequestBody);
                }else if(func.equals("overview")) {
                    get_2_getoverviewofdpname(req, resp, parseRequestBody);
                }
                break;

            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void post_1_batchdelete(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String dusids = body.getReqBodyValue("dusids");
        if(dusids == null || dusids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("dusids is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> dusidlist = this.gson.fromJson(dusids, new TypeToken<List<String>>() {
            }.getType());
            for(String dusidString: dusidlist){
                IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
                long dusid = Long.valueOf(dusidString);
                isDelete = upbean.deleteStatusByDusid(dusid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete system update history error")).flush();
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

    private void post_1_deleteStatusByDevId(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devid = body.getReqBodyValue("endpoint");

        if(devid == null|| devid.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevId(devid);

        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete bsp status history by deviceId fail")).flush();
            return;
        }
    }

    private void post_1_deleteStatusByGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");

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

        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevIdArray(devIdArray);

        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete bsp status history by group fail")).flush();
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
                func = path[0];
                if(func.equals("batchdelete")){
                    post_1_batchdelete(req, resp, parseRequestBody);
                }else if(func.equals("deleteByDevId")){
                    post_1_deleteStatusByDevId(req, resp, parseRequestBody);
                }else if(func.equals("deleteByGroup")){
                    post_1_deleteStatusByGroup(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_0_allupgradest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusAll();
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete bsp status history fail")).flush();
            return;
        }
    }
    private void delete_1_byid(HttpServletRequest req, HttpServletResponse resp, long dusid) throws ServletException, IOException {
        IDeviceUpgradeStatusBean upbean = new DeviceUpgradeStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDusid(dusid);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete system update history fail")).flush();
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
            case 0:
                delete_0_allupgradest(req, resp);
                break;
            case 1:
                long dusid = Long.valueOf(path[0]);
                delete_1_byid(req, resp, dusid);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
}
