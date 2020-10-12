package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.WorkorderBean;
import com.advantech.mdm.dbmger.bean.WorkorderItemBean;
import com.advantech.mdm.dbmger.bean.WorkorderStatusBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.Workorder;
import com.advantech.mdm.dbmger.entity.WorkorderItem;
import com.advantech.mdm.dbmger.entity.WorkorderStatus;
import com.advantech.mdm.dbmger.intf.IWorkorderBean;
import com.advantech.mdm.dbmger.intf.IWorkorderItemBean;
import com.advantech.mdm.dbmger.intf.IWorkorderStatusBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.servlet.json.WorkorderStatusSerializer;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.criteria.CriteriaBuilder;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.io.IOException;

/**
 * @date ：Created in 8/7/19 5:54 PM
 * @description：WorkorderStatus servlet
 */
public class WorkorderStatusServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(WorkorderStatusServlet.class);
    public static final int WD_FILE_TIMEOUT = 60*60*1000;//1 hours = 3600*1000 ms
    public static final int WD_APP_TIMEOUT = AppStatusServlet.INSTALL_TIMEOUT;
    public static final int WD_KIOSK_TIMEOUT = ExecStatusServlet.INSTALL_TIMEOUT;
    final int UPDATE_STAUTS_IDLE = 0;
    final int UPDATE_STAUTS_FAIL = 1;
    final int UPDATE_STAUTS_SUCESS = 2;
    final int ERROR_NO_ERROR = 0;
    final int ERROR_TIMEOUT = 7;
    private final Gson gson;
    IWorkorderStatusBean workorderStatusService = new WorkorderStatusBean();
    JSONObject result = new JSONObject();

    public WorkorderStatusServlet() {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(WorkorderStatus.class, new WorkorderStatusSerializer());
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
            String func = null;
        switch (length) {
            case 0:
                // : all registered clients
                break;
            case 1:
                func = path[0];
                if(func.equals("bywdname")) {
                    get_1_getWorkorderStatusesByName(req, resp, parseRequestBody);
                }else if(func.equals("bypageinwdname")) {
                    get_1_getWorkorderStatusesByPageInWd(req, resp, parseRequestBody);
                }else if(func.equals("bystatusandpageinwdname")) {
                    get_1_getWorkorderStatusesByStatusAndPageInWd(req, resp, parseRequestBody);
                }else if(func.equals("byPageInDevidAndWd")){
                    get_1_statusesByPageInDevidAndWd(req, resp, parseRequestBody);
                }else if(func.equals("byStatusAndPageInDevidAndWd")){
                    get_1_statusesByStatusAndPageInDevidAndWd(req, resp, parseRequestBody);
                }else if(func.equals("byPageInGroupAndWd")){
                    get_1_statusesByPageInGroupAndWd(req, resp, parseRequestBody);
                }else if(func.equals("byStatusAndPageInGroupAndWd")){
                    get_1_statusesByStatusAndPageInGroupAndWd(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }
    private void get_1_statusesByPageInDevidAndWd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String wdname = body.getReqBodyValue("wdname");
        if( devID == null|| devID.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder is empty")).flush();
            return;
        }
        long wid = workorder.getWid();

        IWorkorderStatusBean wdbean = new WorkorderStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<WorkorderStatus> workorderStatuses = wdbean.getStatusByPageInWidAndDevId(wid, devID,  Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (workorderStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder status is empty")).flush();
            return;
        }

        //lazy-check and update
        lazyCheckStatus(workorderStatuses);

        String json = this.gson.toJson(workorderStatuses);
        long count = wdbean.getStatusCountByPageInWidAndDevId(wid, devID);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_statusesByStatusAndPageInDevidAndWd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devID = body.getReqBodyValue("endpoint");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String wdname = body.getReqBodyValue("wdname");
        if( devID == null|| devID.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")
                ||wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder is empty")).flush();
            return;
        }
        long wid = workorder.getWid();
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());
        IWorkorderStatusBean wdbean = new WorkorderStatusBean();
        //LOG.info("debug, endpoint="+endpoint+";dpname="+dpname+";type="+type+";version="+version);
        List<WorkorderStatus> workorderStatuses = wdbean.getStatusByStatusAndPageInWidAndDevId(wid, devID, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (workorderStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder status is empty")).flush();
            return;
        }

        //lazy-check and update
        lazyCheckStatus(workorderStatuses);

        String json = this.gson.toJson(workorderStatuses);
        long count = wdbean.getStatusCountByStatusAndPageInWidAndDevId(wid, devID, statusList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_statusesByPageInGroupAndWd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String wdname = body.getReqBodyValue("wdname");
        if( groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder is empty")).flush();
            return;
        }
        long wid = workorder.getWid();
        IWorkorderStatusBean wdbean = new WorkorderStatusBean();
        List<WorkorderStatus> workorderStatuses = wdbean.getStatusByPageInWidAndGroup(wid, groupname,  Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (workorderStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder status is empty")).flush();
            return;
        }

        //lazy-check and update
        lazyCheckStatus(workorderStatuses);

        String json = this.gson.toJson(workorderStatuses);
        long count = wdbean.getStatusCountByPageInWidAndGroup(wid, groupname);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_statusesByStatusAndPageInGroupAndWd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String status = body.getReqBodyValue("status");
        String wdname = body.getReqBodyValue("wdname");
        if( groupname == null|| groupname.equals("")
                ||currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")
                ||wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());

        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder is empty")).flush();
            return;
        }
        long wid = workorder.getWid();

        IWorkorderStatusBean wdbean = new WorkorderStatusBean();
        List<WorkorderStatus> workorderStatuses = wdbean.getStatusByStatusAndPageInWidAndGroup(wid, groupname, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
        if (workorderStatuses == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder status is empty")).flush();
            return;
        }

        //lazy-check and update
        lazyCheckStatus(workorderStatuses);

        String json = this.gson.toJson(workorderStatuses);
        long count = wdbean.getStatusCountByStatusAndPageInWidAndGroup(wid, groupname,statusList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    
    private void get_1_getWorkorderStatusesByPageInWd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        String currentpage = parseRequestBody.getReqBodyValue("currentpage");
        String limit = parseRequestBody.getReqBodyValue("limit");
        if(currentpage == null || currentpage.equals("")
        ||wdname == null || wdname.equals("")
        ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IWorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder != null){
            long wid = workorder.getWid();
            List<WorkorderStatus> workorderStatuses = workorderStatusBean.getStatusByWidAndPage(wid, Integer.valueOf(currentpage), Integer.valueOf(limit));
            //lazy-check and update
            lazyCheckStatus(workorderStatuses);

            long count = workorderStatusBean.getStatusCountInWd(wid);
            String json = this.gson.toJson(workorderStatuses.toArray(new WorkorderStatus[] {}));
            JSONObject result = new JSONObject();
            result.put("count", count);
            result.put("data", json);
            resp.setContentType("application/json");
            resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }
    }

    private void get_1_getWorkorderStatusesByStatusAndPageInWd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        String currentpage = parseRequestBody.getReqBodyValue("currentpage");
        String limit = parseRequestBody.getReqBodyValue("limit");
        String status = parseRequestBody.getReqBodyValue("status");
        if(currentpage == null || currentpage.equals("")
                ||wdname == null || wdname.equals("")
                ||limit == null || limit.equals("")
                ||status == null || status.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> statusList = this.gson.fromJson(status, new TypeToken<List<Integer>>() {
        }.getType());
        IWorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder != null){
            long wid = workorder.getWid();
            List<WorkorderStatus> workorderStatuses = workorderStatusBean.getStatusByWidAndPage(wid, Integer.valueOf(currentpage), Integer.valueOf(limit), statusList);
            //lazy-check and update
            lazyCheckStatus(workorderStatuses);

            long count = workorderStatusBean.getStatusCountByStatusInWd(wid, statusList);
            String json = this.gson.toJson(workorderStatuses.toArray(new WorkorderStatus[] {}));
            JSONObject result = new JSONObject();
            result.put("count",count);
            result.put("data",json);
            resp.setContentType("application/json");
            resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }
    }

    private void get_1_getWorkorderStatusesByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        if(wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IWorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        long wid = workorder.getWid();
        if(workorder != null){
            List<WorkorderStatus> workorderStatuses = workorderStatusBean.getStatusByWid(wid);
            //lazy-check and update
            lazyCheckStatus(workorderStatuses);

            String json = this.gson.toJson(workorderStatuses.toArray(new WorkorderStatus[] {}));
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }
    }

    //lazy-check and update status
    private void lazyCheckStatus(List<WorkorderStatus> workorderStatuses){
        IWorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
        Date dt = new Date();
        Long timeStamp = dt.getTime();
        for(WorkorderStatus wdstatus : workorderStatuses) {
            if (wdstatus.getStatus() == UPDATE_STAUTS_IDLE && wdstatus.getTsBegin() != null ) {
                boolean isTimeout = false;
                if(wdstatus.getTarget().equals(StatusType.INSTALL_WD_TARGET) && timeStamp - wdstatus.getTsBegin() > WD_APP_TIMEOUT){
                    isTimeout = true;
                }
                if(wdstatus.getTarget().equals(StatusType.KIOSK_WD_TARGET) && timeStamp - wdstatus.getTsBegin() > WD_KIOSK_TIMEOUT){
                    isTimeout = true;
                }
                if(wdstatus.getTarget().equals(StatusType.BOOTANIMATION_WD_TARGET) && timeStamp - wdstatus.getTsBegin() > WD_FILE_TIMEOUT){
                    isTimeout = true;
                }
                if(isTimeout){
                    wdstatus.setErrorCode(OtaCode.ERROR_DISCARD);
                    wdstatus.setStatus(UPDATE_STAUTS_FAIL);
                    workorderStatusBean.updateStatus(wdstatus);
                }

            }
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
            case 0:
                post_0_insertWorkorderStatus(req, resp, parseRequestBody);
                break;
            case 1:
                func = path[0];
                if(func.equals("batchdelete")) {
                    post_1_batchdelete(req, resp, parseRequestBody);
                }else if(func.equals("byWdnameAndDevid")){
                    post_1_deleteByWdnameAndDevid(req, resp, parseRequestBody);
                }else if(func.equals("byWdnameAndGroup")){
                    post_1_deleteByWdnameAndGroup(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_batchdelete(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String wsids = parseRequestBody.getReqBodyValue("wsids");
        System.out.println("wsid:"+wsids);
        if(wsids == null || wsids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("wsid is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> wsidlist = this.gson.fromJson(wsids, new TypeToken<List<String>>() {
            }.getType());
            for(String wsidString: wsidlist){
                IWorkorderStatusBean wdbean = new WorkorderStatusBean();
                long wsid = Long.valueOf(wsidString);
                isDelete = wdbean.deleteStatusByWsid(wsid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Delete wdstatus update history error")).flush();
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

    private void post_1_deleteByWdnameAndDevid(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String devid = body.getReqBodyValue("endpoint");
        String wdname = body.getReqBodyValue("wdname");
        if(devid == null|| devid.equals("")||
                wdname == null|| wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        IWorkorderBean workorderBean = new WorkorderBean();
        Workorder workorder = workorderBean.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        long wid = workorder.getWid();

        IWorkorderStatusBean wdbean = new WorkorderStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = wdbean.deleteStatusByWidAndDevId(wid, devid);
        if(isDelete){
            repResult.put("status", com.ibm.mqttv3.binding.ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete workorder status history by devid fail")).flush();
            return;
        }
    }

    private void post_1_deleteByWdnameAndGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String wdname = body.getReqBodyValue("wdname");
        if(groupname == null|| groupname.equals("")||
                wdname == null|| wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        WorkorderBean workorderBean = new WorkorderBean();
        Workorder workorder = workorderBean.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        long wid = workorder.getWid();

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

        IWorkorderStatusBean wdbean = new WorkorderStatusBean();
        JSONObject repResult = new JSONObject();
        Boolean isDelete = wdbean.deleteStatusByWidAndDevIdArray(wid, devIdArray);
        if(isDelete){
            repResult.put("status", com.ibm.mqttv3.binding.ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete workorder status history by group fail")).flush();
            return;
        }
    }

    private void  post_0_insertWorkorderStatus(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        String taskname = parseRequestBody.getReqBodyValue("taskname");
        String deviceId = parseRequestBody.getReqBodyValue("deviceId");
        if( wdname == null ||  wdname.equals("") || taskname == null || taskname.equals("") || deviceId == null || deviceId.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        WorkorderStatus workorderStatus = new WorkorderStatus(taskname);
        workorderStatus.setDeviceId(deviceId);
        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }
        workorderStatus.setWorkorder(workorder);
        if(workorderStatusService.insertStatus(workorderStatus)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Insert workorderitem fail")).flush();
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
                delete_0_allWorkorderStatuses(req, resp);
                break;
            case 1:
                long wsid = Long.valueOf(path[0]);
                delete_1_byWsid(req, resp, wsid);
                break;
            case 2:
                func = path[0];
                if(func.equals("bywdname")) {
                    String wdname = path[1];
                    delete_1_byWdname(req, resp, wdname);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_0_allWorkorderStatuses(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if(workorderStatusService.deleteStatusAll()){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete all workorder status fail")).flush();
            return;
        }
    }
    private void delete_1_byWsid(HttpServletRequest req, HttpServletResponse resp, Long wsid) throws ServletException, IOException {
        if(workorderStatusService.deleteStatusByWsid(wsid)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete this workorder status fail")).flush();
            return;
        }
    }

    private void delete_1_byWdname(HttpServletRequest req, HttpServletResponse resp, String wdname) throws ServletException, IOException {
        if(wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        WorkorderBean workorderBean = new WorkorderBean();
        Workorder workorder = workorderBean.getStatusByName(wdname);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        long wid = workorder.getWid();
        if(workorderStatusService.deleteStatusByWid(wid)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete workorder status in workorder fail")).flush();
            return;
        }
    }
}
