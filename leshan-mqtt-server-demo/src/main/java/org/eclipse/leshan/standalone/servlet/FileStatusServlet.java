package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceDeployFileStatusBean;
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceDeployFileStatus;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.intf.IDeviceDeployFileStatusBean;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseCode;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.standalone.servlet.json.DeployFileStatusSerializer;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @date ：Created in 11/27/19 5:22 PM
 * @description：Deploy File Status
 */
public class FileStatusServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(FileStatusServlet.class);
    public static final int INSTALL_TIMEOUT = 120*60*1000;//1 hours = 3600*1000 ms

    final int UPDATE_STATUS_INSTALL = 0;
    final int UPDATE_STATUS_FAIL = 1;
    final int UPDATE_STATUS_SUCCESS = 2;

    private final Gson gson;
    public FileStatusServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(DeviceDeployFileStatus.class, new DeployFileStatusSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_1_alldeployst(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<DeviceDeployFileStatus> lists;
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        DeviceDeployFileStatus[] deviceDeployFileStatus = deploybean.getStatus();
        if (deviceDeployFileStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < deviceDeployFileStatus.length; i++) {
            if (deviceDeployFileStatus[i].getStatus() == UPDATE_STATUS_INSTALL&&
                    deviceDeployFileStatus[i].getTs() != null &&
                    timeStamp - deviceDeployFileStatus[i].getTs() > INSTALL_TIMEOUT) {
                deviceDeployFileStatus[i].setStatus(UPDATE_STATUS_FAIL);
                deviceDeployFileStatus[i].setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(deviceDeployFileStatus[i]);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatus);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getdeploystbydevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("") || devID == null|| devID.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceDeployFileStatus> deviceDeployFileStatus = deploybean.getStatusByDevid(devID, type);
        if (deviceDeployFileStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceDeployFileStatus status: deviceDeployFileStatus) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTs() != null &&
                    timeStamp - status.getTs() > INSTALL_TIMEOUT) {
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatus);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getdeploystbygroupname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("") || groupname == null|| groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        List<DeviceDeployFileStatus> deviceDeployFileStatus = deploybean.getStatusInGroup(groupname, type);
        if (deviceDeployFileStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceDeployFileStatus status: deviceDeployFileStatus) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTs() != null &&
                    timeStamp - status.getTs() > INSTALL_TIMEOUT){
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatus);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getdeploystbypageingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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

        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        List<DeviceDeployFileStatus> deviceDeployFileStatus = deploybean.getStatusByPageInGroup(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), type);
        if (deviceDeployFileStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy status is empty")).flush();
            return;
        }
        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceDeployFileStatus deployStatus: deviceDeployFileStatus) {
            if (deployStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    deployStatus.getTs() != null &&
                    timeStamp - deployStatus.getTs() > INSTALL_TIMEOUT){
                deployStatus.setStatus(UPDATE_STATUS_FAIL);
                deployStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(deployStatus);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatus);
        long count = deploybean.getStatusCountInGroup(groupname,type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getdeploystbypageandstatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String type = body.getReqBodyValue("type");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        if(type == null|| type.equals("") ||
                groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());

        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        List<DeviceDeployFileStatus> deviceDeployFileStatus = deploybean.getStatusByPageInGroup(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList,type);
        if (deviceDeployFileStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Deploy status is empty")).flush();
            return;
        }
        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceDeployFileStatus deployStatus: deviceDeployFileStatus) {
            if (deployStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    deployStatus.getTs() != null &&
                    timeStamp - deployStatus.getTs() > INSTALL_TIMEOUT){
                deployStatus.setStatus(UPDATE_STATUS_FAIL);
                deployStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(deployStatus);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatus);
        long count = deploybean.getStatusCountByStatusInGroup(groupname, statusList, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getdeploystbytype(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        List<DeviceDeployFileStatus> lists;
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();

        DeviceDeployFileStatus[] deviceDeployFileStatus = deploybean.getStatus(type);
        if (deviceDeployFileStatus == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Status of type is not found")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < deviceDeployFileStatus.length; i++) {
            if (deviceDeployFileStatus[i].getStatus() == UPDATE_STATUS_INSTALL && timeStamp - deviceDeployFileStatus[i].getTs() > INSTALL_TIMEOUT) {
                deviceDeployFileStatus[i].setStatus(UPDATE_STATUS_FAIL);
                deviceDeployFileStatus[i].setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(deviceDeployFileStatus[i]);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatus);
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
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        long total = deploybean.getStatusCountByTaskname(taskname);
        long deploying = deploybean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_INSTALL, type);
        long success = deploybean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_SUCCESS, type);
        long fail = deploybean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_FAIL, type);
//            LOG.info("total:"+total+"deploying:"+deploying+"success:"+success+"fail:"+fail);
        if(total>0&& deploying>= 0&& success>= 0&& fail>= 0 ){
            overviewData.put("total", total);
            overviewData.put("deploying",deploying);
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

    private void get_1_getdeploystbypageindevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceDeployFileStatus> deviceDeployFileStatuses = deploybean.getStatusByDevidAndPage(devID, type, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (deviceDeployFileStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceDeployFileStatus deployFileStatus: deviceDeployFileStatuses) {
            if (deployFileStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    deployFileStatus.getTsBegin() != null &&
                    timeStamp - deployFileStatus.getTsBegin() > INSTALL_TIMEOUT){
                deployFileStatus.setStatus(UPDATE_STATUS_FAIL);
                deployFileStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(deployFileStatus);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatuses);
        long count = deploybean.getStatusCountByDevid(devID, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_getdeploystbypageandstatusindevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
        IDeviceDeployFileStatusBean deploybean = new DeviceDeployFileStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceDeployFileStatus> deviceDeployFileStatuses = deploybean.getStatusByDevidAndPage(devID, type, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (deviceDeployFileStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Install status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceDeployFileStatus deployFileStatus: deviceDeployFileStatuses) {
            if (deployFileStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    deployFileStatus.getTsBegin() != null &&
                    timeStamp - deployFileStatus.getTsBegin() > INSTALL_TIMEOUT){
                deployFileStatus.setStatus(UPDATE_STATUS_FAIL);
                deployFileStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                deploybean.updateStatus(deployFileStatus);
            }
        }

        String json = this.gson.toJson(deviceDeployFileStatuses);
        long count = deploybean.getStatusCountByDevidAndStatus(devID, statusList, type);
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
                    get_1_alldeployst(req, resp);
                }else if(func.equals("bytype")){
                    get_1_getdeploystbytype(req, resp, parseRequestBody);
                }else if(func.equals("bydevid")){
                    get_1_getdeploystbydevid(req, resp, parseRequestBody);
                }else if(func.equals("bygroupname")){
                    get_1_getdeploystbygroupname(req, resp, parseRequestBody);
                }else if(func.equals("bypageingroup")){
                    get_1_getdeploystbypageingroup(req, resp, parseRequestBody);
                }else if(func.equals("bypageandstatusingroup")){
                    get_1_getdeploystbypageandstatusingroup(req, resp, parseRequestBody);
                }else if(func.equals("bypageindevid")){
                    get_1_getdeploystbypageindevid(req, resp, parseRequestBody);
                }else if(func.equals("bypageandstatusindevid")) {
                    get_1_getdeploystbypageandstatusindevid(req, resp, parseRequestBody);
                }else if(func.equals("overview")) {
                    get_2_getoverviewofdpname(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_batchdeletedeployinst(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String aeids = body.getReqBodyValue("aeids");

        if(aeids == null || aeids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("aeids is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> aisidlist = this.gson.fromJson(aeids, new TypeToken<List<String>>() {
            }.getType());
            for(String aisidString: aisidlist){
                IDeviceDeployFileStatusBean upbean = new DeviceDeployFileStatusBean();
                long aisid = Long.valueOf(aisidString);
                isDelete = upbean.deleteStatusByDfid(aisid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete deploy status error")).flush();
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

    private void post_1_deleteDeployStatusByDevId(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devid = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(devid == null|| devid.equals("")||
                type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceDeployFileStatusBean upbean = new DeviceDeployFileStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevId(devid, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete deploy status history by deviceId fail")).flush();
            return;
        }
    }

    private void post_1_deleteDeployStatusByGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
        IDeviceDeployFileStatusBean upbean = new DeviceDeployFileStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevIdArray(devIdArray, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("delete all deploy status history by group fail")).flush();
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
                    post_1_batchdeletedeployinst(req, resp, parseRequestBody);
                }else if(func.equals("deleteByDevId")){
                    post_1_deleteDeployStatusByDevId(req, resp, parseRequestBody);
                }else if(func.equals("deleteByGroup")){
                    post_1_deleteDeployStatusByGroup(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_2_deployStatusByType(HttpServletRequest req, HttpServletResponse resp, String type) throws ServletException, IOException {
        IDeviceDeployFileStatusBean upbean = new DeviceDeployFileStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusAllByType(type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete all deploy status history fail")).flush();
            return;
        }
    }
    private void delete_1_deploystbyid(HttpServletRequest req, HttpServletResponse resp, long dusid) throws ServletException, IOException {
        long aisid = dusid;
        IDeviceDeployFileStatusBean upbean = new DeviceDeployFileStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDfid(aisid);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete deploy status history fail")).flush();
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
                long dusid = Long.valueOf(path[0]);
                delete_1_deploystbyid(req, resp, dusid);
                break;
            case 2:
                func = path[0];
                String type = path[1];
                if(func.equals("bytype")) {
                    delete_2_deployStatusByType(req, resp, type);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
}
