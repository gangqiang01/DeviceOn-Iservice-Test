package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.SolutionAppStatusBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.SolutionAppStatus;
import com.advantech.mdm.dbmger.intf.ISolutionAppStatusBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseCode;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.standalone.servlet.json.SolutionAppStatusSerializer;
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

/**
 * @date ：Created in 12/31/19 11:14 AM
 * @description：Solution App Status api
 */
public class SolutionAppStatusServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(SolutionAppStatusServlet.class);
    public static final int INSTALL_TIMEOUT = 3*60*1000;//1 hours = 3600*1000 ms

    final int UPDATE_STATUS_INSTALL = 0;
    final int UPDATE_STATUS_FAIL = 1;
    final int UPDATE_STATUS_SUCCESS = 2;

    private final Gson gson;
    public SolutionAppStatusServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(SolutionAppStatus.class, new SolutionAppStatusSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_1_allSolutionAppStatus(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<SolutionAppStatus> lists;
        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        SolutionAppStatus[] solutionAppStatuses = solutionAppBean.getStatus();
        if (solutionAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Solution app status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < solutionAppStatuses.length; i++) {
            if (solutionAppStatuses[i].getStatus() == UPDATE_STATUS_INSTALL&&
                    solutionAppStatuses[i].getTsBegin() != null &&
                    timeStamp - solutionAppStatuses[i].getTsBegin() > INSTALL_TIMEOUT) {
                solutionAppStatuses[i].setStatus(UPDATE_STATUS_FAIL);
                solutionAppStatuses[i].setErrorCode(OtaCode.ERROR_DISCARD);
                solutionAppBean.updateStatus(solutionAppStatuses[i]);
            }
        }

        String json = this.gson.toJson(solutionAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_solutionAppStatusByAgentId(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("") || devID == null|| devID.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<SolutionAppStatus> solutionAppStatuses = solutionAppBean.getStatusByDevid(devID, type);
        if (solutionAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Solution app status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (SolutionAppStatus status: solutionAppStatuses) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTsBegin() != null &&
                    timeStamp - status.getTsBegin() > INSTALL_TIMEOUT) {
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                solutionAppBean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(solutionAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_solutionAppStatusByGroupname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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
        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        List<SolutionAppStatus> solutionAppStatuses = solutionAppBean.getStatusInDevIDArray(devIdArray, type);
        if (solutionAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Solution app status is empty")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (SolutionAppStatus status: solutionAppStatuses) {
            if (status.getStatus() == UPDATE_STATUS_INSTALL &&
                    status.getTsBegin() != null &&
                    timeStamp - status.getTsBegin() > INSTALL_TIMEOUT){
                status.setStatus(UPDATE_STATUS_FAIL);
                status.setErrorCode(OtaCode.ERROR_DISCARD);
                solutionAppBean.updateStatus(status);
            }
        }

        String json = this.gson.toJson(solutionAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_solutionAppStatusByPageInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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

        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        List<SolutionAppStatus> solutionAppStatuses = solutionAppBean.getStatusByPageInGroup(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), type);
        if (solutionAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Solution app status is empty")).flush();
            return;
        }
        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (SolutionAppStatus solutionAppStatus: solutionAppStatuses) {
            if (solutionAppStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    solutionAppStatus.getTsBegin() != null &&
                    timeStamp - solutionAppStatus.getTsBegin() > INSTALL_TIMEOUT){
                solutionAppStatus.setStatus(UPDATE_STATUS_FAIL);
                solutionAppStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                solutionAppBean.updateStatus(solutionAppStatus);
            }
        }

        String json = this.gson.toJson(solutionAppStatuses);
        long count = solutionAppBean.getStatusCountInGroup(groupname,type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_solutionAppStatusByPageAndStatusInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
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

        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        List<SolutionAppStatus> solutionAppStatuses = solutionAppBean.getStatusByPageInGroup(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList,type);
        if (solutionAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Solution app status is empty")).flush();
            return;
        }
        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (SolutionAppStatus solutionAppStatus: solutionAppStatuses) {
            if (solutionAppStatus.getStatus() == UPDATE_STATUS_INSTALL &&
                    solutionAppStatus.getTsBegin() != null &&
                    timeStamp - solutionAppStatus.getTsBegin() > INSTALL_TIMEOUT){
                solutionAppStatus.setStatus(UPDATE_STATUS_FAIL);
                solutionAppStatus.setErrorCode(OtaCode.ERROR_DISCARD);
                solutionAppBean.updateStatus(solutionAppStatus);
            }
        }

        String json = this.gson.toJson(solutionAppStatuses);
        long count = solutionAppBean.getStatusCountByStatusInGroup(groupname,statusList, type);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_solutionAppStatusByType(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        List<SolutionAppStatus> lists;
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();

        SolutionAppStatus[] solutionAppStatuses = solutionAppBean.getStatus(type);
        if (solutionAppStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Status of type is not found")).flush();
            return;
        }

        //lazy-check and update
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for (int i = 0; i < solutionAppStatuses.length; i++) {
            if (solutionAppStatuses[i].getStatus() == UPDATE_STATUS_INSTALL
                    &&  solutionAppStatuses[i].getTsBegin() != null
                    && timeStamp - solutionAppStatuses[i].getTsBegin() > INSTALL_TIMEOUT) {
                solutionAppStatuses[i].setStatus(UPDATE_STATUS_FAIL);
                solutionAppStatuses[i].setErrorCode(OtaCode.ERROR_DISCARD);
                solutionAppBean.updateStatus(solutionAppStatuses[i]);
            }
        }

        String json = this.gson.toJson(solutionAppStatuses);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_2_overviewByDpname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String taskname = body.getReqBodyValue("taskname");
        String type = body.getReqBodyValue("type");
        if(taskname == null|| taskname.equals("")||
                type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        JSONObject overviewData = new JSONObject();
        ISolutionAppStatusBean solutionAppBean = new SolutionAppStatusBean();
        long execing = solutionAppBean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_INSTALL, type);
        long success = solutionAppBean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_SUCCESS, type);
        long fail = solutionAppBean.getStatusCountByTasknameAndType(taskname, UPDATE_STATUS_FAIL, type);
            LOG.info("execing:"+execing+"success:"+success+"fail:"+fail);
        if(execing>= 0&& success>= 0&& fail>= 0 ){
            overviewData.put("running",execing);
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
                    get_1_allSolutionAppStatus(req, resp);
                }else if(func.equals("byType")){
                    get_1_solutionAppStatusByType(req, resp, parseRequestBody);
                }else if(func.equals("byAgentId")){
                    get_1_solutionAppStatusByAgentId(req, resp, parseRequestBody);
                }else if(func.equals("byGroupname")){
                    get_1_solutionAppStatusByGroupname(req, resp, parseRequestBody);
                }else if(func.equals("byPageInGroup")){
                    get_1_solutionAppStatusByPageInGroup(req, resp, parseRequestBody);
                }else if(func.equals("byPageAndStatusIngroup")){
                    get_1_solutionAppStatusByPageAndStatusInGroup(req, resp, parseRequestBody);
                }else if(func.equals("overview")) {
                    get_2_overviewByDpname(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_batchDeleteStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String sasids = body.getReqBodyValue("sasids");

        if(sasids == null || sasids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("sasids is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> sasidlist = this.gson.fromJson(sasids, new TypeToken<List<String>>() {
            }.getType());
            for(String sasidString: sasidlist){
                ISolutionAppStatusBean solutionAppStatusBean = new SolutionAppStatusBean();
                long sasid = Long.valueOf(sasidString);
                isDelete = solutionAppStatusBean.deleteStatusBySasid(sasid);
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

    private void post_1_deleteStatusByDevId(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devid = body.getReqBodyValue("endpoint");
        String type = body.getReqBodyValue("type");
        if(devid == null|| devid.equals("")||
                type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        ISolutionAppStatusBean solutionAppStatusBean = new SolutionAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = solutionAppStatusBean.deleteStatusByDevId(devid, type);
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
        ISolutionAppStatusBean solutionAppStatusBean = new SolutionAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = solutionAppStatusBean.deleteStatusByDevIdArray(devIdArray, type);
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
                if(func.equals("batchdDelete")) {
                    post_1_batchDeleteStatus(req, resp, parseRequestBody);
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

    private void delete_2_statusByType(HttpServletRequest req, HttpServletResponse resp, String type) throws ServletException, IOException {
        ISolutionAppStatusBean solutionAppStatusBean = new SolutionAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = solutionAppStatusBean.deleteStatusAllByType(type);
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
    private void delete_1_statusById(HttpServletRequest req, HttpServletResponse resp, long sasid) throws ServletException, IOException {

        ISolutionAppStatusBean solutionAppStatusBean = new SolutionAppStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = solutionAppStatusBean.deleteStatusBySasid(sasid);
        if(isDelete){
            repResult.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete solution app status history fail")).flush();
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
                long sasid = Long.valueOf(path[0]);
                delete_1_statusById(req, resp, sasid);
                break;
            case 2:
                func = path[0];
                String type = path[1];
                if(func.equals("byType")) {
                    delete_2_statusByType(req, resp, type);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
}
