package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.WorkorderBean;
import com.advantech.mdm.dbmger.bean.WorkorderItemBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.Workorder;
import com.advantech.mdm.dbmger.entity.WorkorderItem;
import com.advantech.mdm.dbmger.intf.IWorkorderBean;
import com.advantech.mdm.dbmger.intf.IWorkorderItemBean;
import com.auth0.jwt.internal.org.bouncycastle.crypto.tls.CertificateStatusType;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.servlet.json.WorkorderItemSerializer;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @date ：Created in 8/7/19 5:53 PM
 * @description：WorkorderItem servlet
 */
public class WorkorderItemServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(WorkorderItemServlet.class);
    private final Gson gson;


    IWorkorderItemBean workorderItemService = new WorkorderItemBean();
    JSONObject result = new JSONObject();

    public WorkorderItemServlet() {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(WorkorderItem.class, new WorkorderItemSerializer());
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
                if(path[0].equals("byname")){
                    get_1_getWorkorderItemsByWorkorderName(req, resp, parseRequestBody);
                    break;
                } else  if(path[0].equals("bytargetandname")){
                    get_1_getWorkorderItemsByTargetAndWorkorderName(req, resp, parseRequestBody);
                    break;
                }
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }
    private void get_1_getWorkorderItemsByTargetAndWorkorderName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        String target = parseRequestBody.getReqBodyValue("target");
        if(wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        WorkorderItemBean workorderItemBean = new WorkorderItemBean();
        List<WorkorderItem> workorderItems = workorderItemBean.getStatusByTargetAndWdname(target, wdname);
        if(workorderItems == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }
        String json = this.gson.toJson(workorderItems.toArray(new WorkorderItem[] {}));
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_getWorkorderItemsByWorkorderName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String wdname = parseRequestBody.getReqBodyValue("wdname");
        if(wdname == null || wdname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        WorkorderItemBean workorderItemBean = new WorkorderItemBean();
        List<WorkorderItem> workorderItems = workorderItemBean.getStatusByWdname(wdname);
        if(workorderItems == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }
        String json = this.gson.toJson(workorderItems.toArray(new WorkorderItem[] {}));
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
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
                post_0_insertWorkorderItem(req, resp, parseRequestBody);
                break;
            case 1:
                func = path[0];
                if(func.equals("batchdelete")) {
                    post_1_batchdelete(req, resp, parseRequestBody);
                }else if(func.equals("batchinsert")){
                    post_1_batchInsert(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_1_batchdelete(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{

    }

    private void post_1_batchInsert(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String target = parseRequestBody.getReqBodyValue("target");
        String appsInfo = parseRequestBody.getReqBodyValue("appsInfo");
        String wordorderName = parseRequestBody.getReqBodyValue("wdname");
        String filename = "", pkgname = "", versionname = "", versioncode = "";
        if(target == null || target.equals("") || appsInfo == null || appsInfo.equals("") || wordorderName == null || wordorderName.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<String> appsInfoList = this.gson.fromJson(appsInfo, new TypeToken<List<String>>() {
        }.getType());

        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wordorderName);
        long wid = workorder.getWid();
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Wdname error")).flush();
            return;
        }

        ArrayList<WorkorderItem> workorderItems = new ArrayList<WorkorderItem>();
        for(String appinfo: appsInfoList){
            JSONObject appinfoJson = JSONObject.fromObject(appinfo);
            filename = appinfoJson.getString("filename");
            pkgname = appinfoJson.getString("pkgname");
            versionname = appinfoJson.getString("versionname");
            versioncode = appinfoJson.getString("versioncode");
            if(target.equals(StatusType.INSTALL_WD_TARGET)){
                if(filename == null || filename.equals("") ||
                    pkgname == null || pkgname.equals("") ||
                    versionname == null || versionname.equals("")||
                    versioncode == null|| versioncode.equals("")){
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
                    return;
                }
                if(workorderItemService.isPkgnameExitInWd(pkgname, target, wid)){
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    resp.getWriter().format(ResponseError.genResponseError("App already exists")).flush();
                    return;
                }
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
                return;
            }
            WorkorderItem workorderItem = new WorkorderItem(filename);
            workorderItem.setPkgname(pkgname);
            workorderItem.setTarget(target);
            workorderItem.setVersionname(versionname);
            workorderItem.setWorkorder(workorder);
            workorderItems.add(workorderItem);

        }
        if(workorderItemService.insertStatus(workorderItems)){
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

    private void post_0_insertWorkorderItem(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String target = parseRequestBody.getReqBodyValue("target");
        String filename = parseRequestBody.getReqBodyValue("filename");
        String wordorderName = parseRequestBody.getReqBodyValue("wdname");
        String address = parseRequestBody.getReqBodyValue("address");
        String versioncode = parseRequestBody.getReqBodyValue("versioncode");
        String pkgname="", versionname = "";
        if(target == null || target.equals("") ||
            wordorderName == null || wordorderName.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IWorkorderBean workorderService = new WorkorderBean();
        Workorder workorder = workorderService.getStatusByName(wordorderName);
        if(workorder == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Workorder name error")).flush();
            return;
        }
        long wid = workorder.getWid();

        //filename is only on a target
        if(target.equals(StatusType.BOOTANIMATION_WD_TARGET)){
            if(workorderItemService.isFilenameExitInWd(filename, target, wid)){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("File already exists")).flush();
                return;
            }
        }else if(
            target.equals(StatusType.KIOSK_WD_TARGET)
            ||target.equals(StatusType.INSTALL_WD_TARGET)
            ||target.equals(StatusType.DOCKERCOMPOSE_WD_TARGET)
            ||target.equals(StatusType.LINUXPKG_WD_TARGET)
            ||target.equals(StatusType.WEXE_WD_TARGET)
            ||target.equals(StatusType.WZIP_WD_TARGET)
            ||target.equals(StatusType.DOCKERSWARM_WD_TARGET)){
            pkgname = parseRequestBody.getReqBodyValue("pkgname");
            versionname = parseRequestBody.getReqBodyValue("version");
            if(pkgname == null || pkgname.equals("") ||
                versionname == null || versionname.equals("")){
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
                return;
            }

        }else if(target.equals(StatusType.EXTEND_PUT_TARGET)){
            pkgname = parseRequestBody.getReqBodyValue("pkgname");
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Target error")).flush();
            return;
        }
        //update kioskitem
        WorkorderItem workorderItem = null;
        if(target.equals(StatusType.BOOTANIMATION_WD_TARGET)
                || target.equals(StatusType.KIOSK_WD_TARGET)
            ||target.equals(StatusType.EXTEND_PUT_TARGET)){
            if(workorderItemService.isTargetExitInWd(target, wid)){
                workorderItem = workorderItemService.getStatus(target, wid);
            }
        }else{
            if(workorderItemService.isPkgnameExitInWd(pkgname, target, wid)){
                workorderItem = workorderItemService.getStatus(pkgname, target, wid);
            }
        }
        if(workorderItem != null){
            workorderItem.setFilename(filename);
            workorderItem.setPkgname(pkgname);
            workorderItem.setVersionname(versionname);
            workorderItem.setAddress(address);
            workorderItem.setVersioncode(versioncode);
            boolean res = workorderItemService.updateStatus(workorderItem);
            if(res){
                result.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(result);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update workorder item fail")).flush();
                return;
            }
        }else{
            workorderItem = new WorkorderItem(filename);
            workorderItem.setPkgname(pkgname);
            workorderItem.setTarget(target);
            workorderItem.setVersionname(versionname);
            workorderItem.setAddress(address);
            workorderItem.setVersioncode(versioncode);
            workorderItem.setWorkorder(workorder);
            if(workorderItemService.insertStatus(workorderItem)){
                result.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(result);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Insert workorder item fail")).flush();
                return;
            }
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
                long wiid = Long.valueOf(path[0]);
                delete_1_bywiid(req, resp, wiid);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_1_bywiid(HttpServletRequest req, HttpServletResponse resp, long wiid) throws ServletException, IOException{
        if(workorderItemService.deleteStatusByWiid(wiid)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete workorderItem fail")).flush();
            return;
        }
    }
}
