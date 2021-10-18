package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.bean.DeviceExecStatusBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.entity.DeviceExecStatus;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;
import com.advantech.mdm.dbmger.intf.IDeviceExecStatusBean;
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
 * @description：restful api to get exec status in db
 */
public class ExecStatusServlet extends CommonServlet{
    private static final Logger LOG = LoggerFactory.getLogger(ExecStatusServlet.class);
    public static final int INSTALL_TIMEOUT = 10*60*1000;//1 hours = 3600*1000 ms

    final int UPDATE_STATUS_INSTALL = 0;
    final int UPDATE_STATUS_FAIL = 1;
    final int UPDATE_STATUS_SUCCESS = 2;

    private final Gson gson;
    public ExecStatusServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(DeviceExecStatus.class, new ExecStatusSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_1_allexecst(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<DeviceExecStatus> lists;
        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();
        DeviceExecStatus[] deviceExecStatuses = execbean.getStatus();
        if (deviceExecStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Exec status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < deviceExecStatuses.length; i++) {
            if (deviceExecStatuses[i].getStatus() == UPDATE_STATUS_INSTALL&&
                    deviceExecStatuses[i].getTs() != null &&
                    timeStamp - deviceExecStatuses[i].getTs() > INSTALL_TIMEOUT) {
                deviceExecStatuses[i].setStatus(UPDATE_STATUS_FAIL);
                deviceExecStatuses[i].setErrorCode(OtaCode.ERROR_DISCARD);
                execbean.updateStatus(deviceExecStatuses[i]);
            }
        }

        String json = this.gson.toJson(deviceExecStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getexecstbydevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("") || devID == null|| devID.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<DeviceExecStatus> deviceExecStatuses = execbean.getStatusByDevid(devID, type);
        if (deviceExecStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Exec status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceExecStatus status: deviceExecStatuses) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTsBegin() != null &&
                    timeStamp - status.getTsBegin() > INSTALL_TIMEOUT) {
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                execbean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceExecStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getexecstbygroupname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();
        List<DeviceExecStatus> deviceExecStatuses = execbean.getStatusInDevIDArray(devIdArray, type);
        if (deviceExecStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Exec status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceExecStatus status: deviceExecStatuses) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTsBegin() != null &&
                    timeStamp - status.getTsBegin() > INSTALL_TIMEOUT){
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                execbean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(deviceExecStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getexecstbypageingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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

        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();
        List<DeviceExecStatus> deviceExecStatuses = execbean.getStatusByPageInGroup(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), type);
        if (deviceExecStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Exec status is empty")).flush();
            return;
        }
        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceExecStatus execStatus: deviceExecStatuses) {
            if (execStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    execStatus.getTsBegin() != null &&
                    timeStamp - execStatus.getTsBegin() > INSTALL_TIMEOUT){
                execStatus.setStatus(UPDATE_STATUS_FAIL);
                execStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                execbean.updateStatus(execStatus);
            }
        }

        String json = this.gson.toJson(deviceExecStatuses);
        long count = execbean.getStatusCountInGroup(groupname,type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getexecstbypageandstatusingroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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

        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();
        List<DeviceExecStatus> deviceExecStatuses = execbean.getStatusByPageInGroup(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList,type);
        if (deviceExecStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Exec status is empty")).flush();
            return;
        }
        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (DeviceExecStatus execStatus: deviceExecStatuses) {
            if (execStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    execStatus.getTsBegin() != null &&
                    timeStamp - execStatus.getTsBegin() > INSTALL_TIMEOUT){
                execStatus.setStatus(UPDATE_STATUS_FAIL);
                execStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                execbean.updateStatus(execStatus);
            }
        }

        String json = this.gson.toJson(deviceExecStatuses);
        long count = execbean.getStatusCountByStatusInGroup(groupname,statusList, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_getexecstbytype(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        List<DeviceExecStatus> lists;
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();

        DeviceExecStatus[] deviceExecStatuses = execbean.getStatus(type);
        if (deviceExecStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Status of type is not found")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < deviceExecStatuses.length; i++) {
            if (deviceExecStatuses[i].getStatus() == UPDATE_STATUS_INSTALL
                    &&  deviceExecStatuses[i].getTsBegin() != null
                    && timeStamp - deviceExecStatuses[i].getTsBegin() > INSTALL_TIMEOUT) {
                deviceExecStatuses[i].setStatus(UPDATE_STATUS_FAIL);
                deviceExecStatuses[i].setErrorCode(OtaCode.ERROR_DISCARD);
                execbean.updateStatus(deviceExecStatuses[i]);
            }
        }

        String json = this.gson.toJson(deviceExecStatuses);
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
        IDeviceExecStatusBean execbean = new DeviceExecStatusBean();
        long total = execbean.getStatusCountByTaskname(taskname, type);
        long execing = execbean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_INSTALL, type);
        long success = execbean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_SUCCESS, type);
        long fail = execbean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_FAIL, type);
//            LOG.info("total:"+total+"execing:"+execing+"success:"+success+"fail:"+fail);
        if(total>0&& execing>= 0&& success>= 0&& fail>= 0 ){
            overviewData.put("total", total);
            overviewData.put("execing",execing);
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
                    get_1_allexecst(req, resp);
                }else if(func.equals("bytype")){
                    get_1_getexecstbytype(req, resp, parseRequestBody);
                }else if(func.equals("bydevid")){
                    get_1_getexecstbydevid(req, resp, parseRequestBody);
                }else if(func.equals("bygroupname")){
                    get_1_getexecstbygroupname(req, resp, parseRequestBody);
                }else if(func.equals("bypageingroup")){
                    get_1_getexecstbypageingroup(req, resp, parseRequestBody);
                }else if(func.equals("bypageandstatusingroup")){
                    get_1_getexecstbypageandstatusingroup(req, resp, parseRequestBody);
                }else if(func.equals("overview")) {
                    get_2_getoverviewofdpname(req, resp, parseRequestBody);
                }
                    break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_batchdeleteexecinst(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
                IDeviceExecStatusBean upbean = new DeviceExecStatusBean();
                long aisid = Long.valueOf(aisidString);
                isDelete = upbean.deleteStatusByAeid(aisid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete exec status error")).flush();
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

    private void post_1_deleteExecStatusByDevId(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devid = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(devid == null|| devid.equals("")||
                type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IDeviceExecStatusBean upbean = new DeviceExecStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevId(devid, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete exec status history by deviceId fail")).flush();
            return;
        }
    }

    private void post_1_deleteExecStatusByGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
        IDeviceExecStatusBean upbean = new DeviceExecStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByDevIdArray(devIdArray, type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("delete all exec status history by group fail")).flush();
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
                    post_1_batchdeleteexecinst(req, resp, parseRequestBody);
                }else if(func.equals("deleteByDevId")){
                    post_1_deleteExecStatusByDevId(req, resp, parseRequestBody);
                }else if(func.equals("deleteByGroup")){
                    post_1_deleteExecStatusByGroup(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_2_execStatusByType(HttpServletRequest req, HttpServletResponse resp, String type) throws ServletException, IOException {
        IDeviceExecStatusBean upbean = new DeviceExecStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusAllByType(type);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete all exec status history fail")).flush();
            return;
        }
    }
    private void delete_1_upgradestbyid(HttpServletRequest req, HttpServletResponse resp, long dusid) throws ServletException, IOException {
        long aisid = dusid;
        IDeviceExecStatusBean upbean = new DeviceExecStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = upbean.deleteStatusByAeid(aisid);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete exec status history fail")).flush();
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
                delete_1_upgradestbyid(req, resp, dusid);
                break;
            case 2:
                func = path[0];
                String type = path[1];
                if(func.equals("bytype")) {
                    delete_2_execStatusByType(req, resp, type);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

}
