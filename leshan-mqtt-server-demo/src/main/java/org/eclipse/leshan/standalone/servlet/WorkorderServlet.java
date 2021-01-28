package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.bean.WorkorderBean;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.entity.Workorder;
import com.advantech.mdm.dbmger.intf.IUserBean;
import com.advantech.mdm.dbmger.intf.IWorkorderBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.json.WorkorderSerializer;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @date ：Created in 8/7/19 5:53 PM
 * @description：workorderList servlet
 */
public class WorkorderServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(WorkorderServlet.class);
    private final Gson gson;

    public WorkorderServlet() {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(Workorder.class, new WorkorderSerializer());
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
                get_0_getAllWorkorders(req, resp, parseRequestBody);
                break;
            case 1:
                if(path[0].equals("byname")){
                    get_1_getWorkorderByName(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }
    private void get_0_getAllWorkorders(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        IWorkorderBean workorderService = new WorkorderBean();
        Workorder[] workorders = workorderService.getStatus();
        if(workorders != null){
            String json = this.gson.toJson(workorders);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get workorder fail")).flush();
            return;
        }

    }

    private void get_1_getWorkorderByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        IWorkorderBean workorderService = new WorkorderBean();
        String name = parseRequestBody.getReqBodyValue("name");
        Workorder workorder = workorderService.getStatusByName(name);
        if(workorder != null){
            String json = this.gson.toJson(workorder);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get workorder fail")).flush();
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
            case 0:
                post_0_insertWorkorder(req, resp, parseRequestBody);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }
    private void post_0_insertWorkorder(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        IWorkorderBean workorderService = new WorkorderBean();
        JSONObject result = new JSONObject();
        String name = parseRequestBody.getReqBodyValue("name");
        String description = parseRequestBody.getReqBodyValue("desc");
        String username = parseRequestBody.getReqBodyValue("username");
        String wdtype = parseRequestBody.getReqBodyValue("type");
        if( StringUtils.isBlank(name) || StringUtils.isBlank(description) || StringUtils.isBlank(username) ||StringUtils.isBlank(wdtype)){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IUserBean userService = new UserBean();
        User user = userService.getUserByUserName(username);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Username error")).flush();
            return;
        }
        Workorder workorder = new Workorder(name);
        workorder.setDescription(description);
        workorder.setUser(user);
        workorder.setType(wdtype);
        if(workorderService.insertStatus(workorder)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Insert workerorder fail")).flush();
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
            case 1:
                if(path[0].equals("byname")){
                    put_1_setWorkorderByname(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }
    private void put_1_setWorkorderByname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        IWorkorderBean workorderService = new WorkorderBean();
        JSONObject result = new JSONObject();
        String name = parseRequestBody.getReqBodyValue("name");
        String oldName = parseRequestBody.getReqBodyValue("oldname");
        String description = parseRequestBody.getReqBodyValue("desc");
        if(name == null || description == null || oldName == null || name.equals("") || description.equals("") || oldName.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        Workorder workorder = workorderService.getStatusByName(oldName);
        workorder.setName(name);
        workorder.setDescription(description);
        if(workorderService.updateStatus(workorder)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Update workorder fail")).flush();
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
                long wid = Long.valueOf(path[0]);
                delete_1_bywid(req, resp, wid);
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_1_bywid(HttpServletRequest req, HttpServletResponse resp, long wid) throws ServletException, IOException {
        IWorkorderBean workorderService = new WorkorderBean();
        JSONObject result = new JSONObject();
        if(workorderService.deleteStatusByWid(wid)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The workorder you want to delete must be empty")).flush();
            return;
        }
    }
}
