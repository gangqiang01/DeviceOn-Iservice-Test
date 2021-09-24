package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.bean.DeviceInstallAppStatusBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;
import com.advantech.mdm.dbmger.intf.IDeviceInstallAppStatusBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseCode;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.standalone.servlet.json.*;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @date ：Created in 5/28/19 4:29 PM
 * @description：restful api to get install app status in db
 */
public class AppStatusServlet extends CommonServlet{
    private static final Logger LOG = LoggerFactory.getLogger(AppStatusServlet.class);
    public static final int INSTALL_TIMEOUT = 180*60*1000;//1 hours = 3600*1000 ms

    final int UPDATE_STATUS_INSTALL = 0;
    final int UPDATE_STATUS_FAIL = 1;
    final int UPDATE_STATUS_SUCCESS = 2;

    private final Gson gson;
    public AppStatusServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(DeviceInstallAppStatus.class, new AppStatusSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_1_allappst(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<DeviceInstallAppStatus> lists;
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        DeviceInstallAppStatus[] deviceInstallAppStatuses = installbean.getStatus();
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < deviceInstallAppStatuses.length; i++) {
            if (deviceInstallAppStatuses[i].getStatus() == UPDATE_STATUS_INSTALL&&
                    deviceInstallAppStatuses[i].getTsBegin() != null &&
                    timeStamp - deviceInstallAppStatuses[i].getTsBegin() > INSTALL_TIMEOUT) {
                deviceInstallAppStatuses[i].setStatus(UPDATE_STATUS_FAIL);
                deviceInstallAppStatuses[i].setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(deviceInstallAppStatuses[i]);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getappstbydevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("") || devID == null|| devID.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceInstallAppStatus> deviceInstallAppStatuses = installbean.getStatusByDevid(devID, type);
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceInstallAppStatus status: deviceInstallAppStatuses) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTsBegin() != null &&
                    timeStamp - status.getTsBegin() > INSTALL_TIMEOUT) {
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_getappstbypageindevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        if(type == null|| type.equals("")
                || devID == null|| devID.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceInstallAppStatus> deviceInstallAppStatuses = installbean.getStatusByDevidAndPage(devID, type, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceInstallAppStatus appStatus: deviceInstallAppStatuses) {
            if (appStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    appStatus.getTsBegin() != null &&
                    timeStamp - appStatus.getTsBegin() > INSTALL_TIMEOUT){
                appStatus.setStatus(UPDATE_STATUS_FAIL);
                appStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(appStatus);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        long count = installbean.getStatusCountByDevid(devID, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_getappstbypageandstatusindevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        if(type == null|| type.equals("")
                || devID == null|| devID.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceInstallAppStatus> deviceInstallAppStatuses = installbean.getStatusByDevidAndPage(devID, type, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceInstallAppStatus appStatus: deviceInstallAppStatuses) {
            if (appStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    appStatus.getTsBegin() != null &&
                    timeStamp - appStatus.getTsBegin() > INSTALL_TIMEOUT){
                appStatus.setStatus(UPDATE_STATUS_FAIL);
                appStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(appStatus);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        long count = installbean.getStatusCountByDevidAndStatus(devID, statusList, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getappstbygroupname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("") || groupname == null|| groupname.equals("")){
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
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        List<DeviceInstallAppStatus> deviceInstallAppStatuses = installbean.getStatusInDevIDArray(devIdArray, type);
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceInstallAppStatus status: deviceInstallAppStatuses) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTsBegin() != null &&
                    timeStamp - status.getTsBegin() > INSTALL_TIMEOUT){
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getappstbytype(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        List<DeviceInstallAppStatus> lists;
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        DeviceInstallAppStatus[] deviceInstallAppStatuses = installbean.getStatus(type);
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Status of type is not found")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < deviceInstallAppStatuses.length; i++) {
            if (deviceInstallAppStatuses[i].getStatus() == UPDATE_STATUS_INSTALL && timeStamp - deviceInstallAppStatuses[i].getTs() > INSTALL_TIMEOUT) {
                deviceInstallAppStatuses[i].setStatus(UPDATE_STATUS_FAIL);
                deviceInstallAppStatuses[i].setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(deviceInstallAppStatuses[i]);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_2_getoverviewofdpname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String taskname = body.getReqBodyValue("taskname");
        String type = body.getReqBodyValue("type");
        if(taskname == null|| taskname.equals("")||
                type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject overviewData = new JSONObject();
        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        long total = installbean.getStatusCountByTasknameAndType(taskname, type);
        long installing = installbean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_INSTALL, type);
        long success = installbean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_SUCCESS, type);
        long fail = installbean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_FAIL, type);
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

    private void get_1_getappstbypageingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        if(type == null|| type.equals("")
                || groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        List<DeviceInstallAppStatus> deviceInstallAppStatuses = installbean.getStatusInGroupByPage(groupname, type, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceInstallAppStatus appStatus: deviceInstallAppStatuses) {
            if (appStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    appStatus.getTsBegin() != null &&
                    timeStamp - appStatus.getTsBegin() > INSTALL_TIMEOUT){
                appStatus.setStatus(UPDATE_STATUS_FAIL);
                appStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(appStatus);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        long count = installbean.getStatusCountInGroup(groupname, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getappstbypageandstatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        if(type == null|| type.equals("")
                || groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());

        IDeviceInstallAppStatusBean installbean = new DeviceInstallAppStatusBean();
        List<DeviceInstallAppStatus> deviceInstallAppStatuses = installbean.getStatusInGroupByPage(groupname, type, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (deviceInstallAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceInstallAppStatus appStatus: deviceInstallAppStatuses) {
            if (appStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    appStatus.getTsBegin() != null &&
                    timeStamp - appStatus.getTsBegin() > INSTALL_TIMEOUT){
                appStatus.setStatus(UPDATE_STATUS_FAIL);
                appStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                installbean.updateStatus(appStatus);
            }
        }

        String json = this.gson.toJson(deviceInstallAppStatuses);
        long count = installbean.getStatusCountByStatusInGroup(groupname,statusList, type);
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
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;

        if (path.length < 1) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Invalid path")).flush();
            return;
        }
        String func = null;
        switch(length){
            case 1:
                func = path[0];
                if(func.equals("status")){
                    get_1_allappst(req, resp);
                }else if(func.equals("bytype")){
                    get_1_getappstbytype(req, resp, parseRequestBody);
                }else if(func.equals("bydevid")) {
                    get_1_getappstbydevid(req, resp, parseRequestBody);
                }else if(func.equals("bypageindevid")){
                    get_1_getappstbypageindevid(req, resp, parseRequestBody);
                }else if(func.equals("bypageandstatusindevid")){
                    get_1_getappstbypageandstatusindevid(req, resp, parseRequestBody);
                }else if(func.equals("bygroupname")){
                    get_1_getappstbygroupname(req, resp, parseRequestBody);
                }else if(func.equals("bypageingroup")){
                    get_1_getappstbypageingroup(req, resp, parseRequestBody);
                }else if(func.equals("bypageandstatusingroup")){
                    get_1_getappstbypageandstatusingroup(req, resp, parseRequestBody);
                }else if(func.equals("overview")) {
                    get_2_getoverviewofdpname(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_batchdeleteappinst(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String aisids = body.getReqBodyValue("aisids");

        if(aisids == null || aisids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("aisids is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> aisidlist = this.gson.fromJson(aisids, new TypeToken<List<String>>() {
            }.getType());
            for(String aisidString: aisidlist){
                IDeviceInstallAppStatusBean upbean = new DeviceInstallAppStatusBean();
                long aisid = Long.valueOf(aisidString);
                isDelete = upbean.deleteStatusByAisid(aisid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete install app status error")).flush();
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
        String type = body.getReqBodyValue("type");
        if(devid == null|| devid.equals("")||
                type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IDeviceInstallAppStatusBean upbean = new DeviceInstallAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevId(devid, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete app status history by devid fail")).flush();
            return;
        }
    }

    private void post_1_deleteStatusByGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        if(groupname == null|| groupname.equals("")||
                type == null|| type.equals("")){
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

        IDeviceInstallAppStatusBean upbean = new DeviceInstallAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevIdArray(devIdArray, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete app status history by group fail")).flush();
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
        String func = null;
        switch (length){
            case 1:
                func = path[0];
                if(func.equals("batchdelete")) {
                    post_1_batchdeleteappinst(req, resp, parseRequestBody);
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

    private void delete_0_allappupgradest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IDeviceInstallAppStatusBean upbean = new DeviceInstallAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusAll();
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete all app status history fail")).flush();
            return;
        }
    }
    private void delete_1_upgradestbyid(HttpServletRequest req, HttpServletResponse resp, long dusid) throws ServletException, IOException {
        long aisid = dusid;
        IDeviceInstallAppStatusBean upbean = new DeviceInstallAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByAisid(aisid);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete app status history by id fail")).flush();
            return;
        }
    }
    private void  delete_2_allappupgradestbytype(HttpServletRequest req, HttpServletResponse resp, String type) throws ServletException, IOException {
        IDeviceInstallAppStatusBean upbean = new DeviceInstallAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusAllByType(type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete all app status history fail")).flush();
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
                delete_0_allappupgradest(req, resp);
                break;
            case 1:
                long dusid = Long.valueOf(path[0]);
                delete_1_upgradestbyid(req, resp, dusid);
                break;
            case 2:
                func = path[0];
                String type = path[1];
                if(func.equals("bytype")) {
                    delete_2_allappupgradestbytype(req, resp, type);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

}
