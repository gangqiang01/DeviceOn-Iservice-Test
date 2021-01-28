package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;
import com.advantech.mdm.dbmger.intf.IUserBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.json.DeviceGroupSerializer;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GroupServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(GroupServlet.class);
    private final Gson gson;

    public GroupServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(DeviceGroup.class, new DeviceGroupSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_1_allGroups(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
        IClientDeviceBean deviceServer = new ClientDeviceBean();
        DeviceGroup[] deviceGroups = deviceGroupServer.getDeviceGroupAll();
        for(int i=0; i< deviceGroups.length; i++){
            long gid = deviceGroups[i].getGid();
            long onlineCount = deviceServer.getOnlineClientDeviceCountInGroup(gid);
            long totalCount = deviceServer.getClientDeviceCountInGroup(gid);
//            LOG.info("onlineCount:"+onlineCount+"##gname:"+deviceGroups[i].getName());
            deviceGroups[i].setOnline(onlineCount);
            deviceGroups[i].setTotal(totalCount);
        }
        String json = this.gson.toJson(deviceGroups);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private void get_1_groupByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String gname = parseRequestBody.getReqBodyValue("groupname");
        IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
        DeviceGroup deviceGroup = deviceGroupServer.getDeviceGroupFieldsByName(gname);
        if(deviceGroup == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceGroup);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }


    private void get_1_groupByDevId(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String endpoint = parseRequestBody.getReqBodyValue("endpoint");
        ClientDeviceBean clientDeviceBean  = new ClientDeviceBean();
        List<DeviceGroup> deviceGroups = clientDeviceBean.getGroupsByEndpoint(endpoint);
        if(deviceGroups == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceGroups);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_groupByType(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String type = parseRequestBody.getReqBodyValue("type");
        IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
        List<DeviceGroup> deviceGroups = deviceGroupServer.getDeviceGroupByType(type);
        if(deviceGroups == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceGroups);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_groupByTypeList(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String typeString = parseRequestBody.getReqBodyValue("types");
        String types = URLDecoder.decode(typeString, "UTF-8");
        if(StringUtils.isBlank(types)){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<String> typeList = this.gson.fromJson(types, new TypeToken<List<String>>() {
        }.getType());

        IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
        List<DeviceGroup> deviceGroups = deviceGroupServer.getDeviceGroupByTypeList(typeList);
        if(deviceGroups == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String json = this.gson.toJson(deviceGroups);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

	 private void get_1_allStatusAndGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
	 IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
            IClientDeviceBean clientDeviceBean = new ClientDeviceBean();
            DeviceGroup[] deviceGroup = deviceGroupServer.getDeviceGroupAll();
            List list = new ArrayList();
            if(deviceGroup!=null){
                for(int i = 0; i < deviceGroup.length; i++){
                    JSONObject result = new JSONObject();
                    Long totalcount = clientDeviceBean.getClientDeviceAllCountByGroup(deviceGroup[i].getName());
                    Long onlinecount = clientDeviceBean.getClientDeviceAliveAllCountByGroup(deviceGroup[i].getName());
                    Long warningcount = clientDeviceBean.getDeviceStatusCountByGroup(deviceGroup[i].getName(),2);
                    Long errorcount = clientDeviceBean.getDeviceStatusCountByGroup(deviceGroup[i].getName(),1);
//                    System.out.print(onlinecount);
                    result.put("gname", deviceGroup[i].getName());
                    result.put("type", deviceGroup[i].getType());
                    result.put("total", totalcount);
                    result.put("online", onlinecount);
                    result.put("warning", warningcount);
                    result.put("error", errorcount);
                    list.add(result);
                }
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
                return;
            }
            String json = this.gson.toJson(list);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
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
        switch (length) {
            case 1:
                if(path[0].equals("all")){
                    get_1_allGroups(req, resp);
                }else if(path[0].equals("byname")){
                    get_1_groupByName(req, resp, parseRequestBody);
                }else if(path[0].equals("getGroupByDevId")){
                    get_1_groupByDevId(req, resp,parseRequestBody);
                }else if(path[0].equals("getGroupByType")){
                    get_1_groupByType(req, resp, parseRequestBody);
                }else if(path[0].equals("getGroupByTypeList")){
                    get_1_groupByTypeList(req, resp, parseRequestBody);
                }else if(path[0].equals("allStatusAndGroup")){
                    get_1_allStatusAndGroup(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        String gname = parseRequestBody.getReqBodyValue("groupname");
        String username = parseRequestBody.getReqBodyValue("username");
        String description = parseRequestBody.getReqBodyValue("desc");
        String type = parseRequestBody.getReqBodyValue("type");
        JSONObject repResult = new JSONObject();
        if(gname == null || gname.equals("")
        ||username == null|| username.equals("")
        ||type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        //check group is exist
        IDeviceGroupBean groupBean = new DeviceGroupBean();
        DeviceGroup Group = groupBean.getDeviceGroupByName(gname);
        if(Group != null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The group you want to add already exists")).flush();
            return;
        }
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(username);
        if(u != null){
            DeviceGroup deviceGroup = new DeviceGroup();
            deviceGroup.setName(gname);
            deviceGroup.setUser(u);
            deviceGroup.setDescription(description);
            deviceGroup.setType(type);
            IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
            Boolean isinsert = deviceGroupServer.insertDeviceGroup(deviceGroup);
            if(isinsert){
                repResult.put("status", ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Insert group fail")).flush();
                return;
            }
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("The user does not exist")).flush();
            return;
        }

    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        if (path.length == 1 && "byname".equals(path[0])) {
            String oldgname = parseRequestBody.getReqBodyValue("oldname");
            String newgname = parseRequestBody.getReqBodyValue("name");
            String description = parseRequestBody.getReqBodyValue("desc");
            if(oldgname == null || oldgname.equals("")|| newgname == null || newgname.equals("")){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
                return;
            }
            JSONObject repResult = new JSONObject();
            IDeviceGroupBean deviceGroupServer = new DeviceGroupBean();
            DeviceGroup deviceGroup =  deviceGroupServer.getDeviceGroupByName(oldgname);
            if(deviceGroup == null){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("The group you want to modify does not exist")).flush();
                return;
            }

            deviceGroup.setName(newgname);
            deviceGroup.setDescription(description);
            Boolean isupdate = deviceGroupServer.updateDeviceGroup(deviceGroup);
            if(isupdate){
                repResult.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Update group name fail")).flush();
                return;
            }

        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Request path error")).flush();
            return;
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        if (path.length == 1){
            String gname = path[0];
            DeviceGroupBean deviceGroupServer = new DeviceGroupBean();
            ClientDeviceBean clientDeviceServer = new ClientDeviceBean();
            List<ClientDevice> clientDevices = clientDeviceServer.getClientDeviceAllByGroup(gname);
            if(clientDevices.size()> 0){
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("The group you want to delete must be empty")).flush();
                return;
            }
            JSONObject repResult = new JSONObject();
            Boolean isDelete = deviceGroupServer.deleteDeviceGroupByName(gname);
            if(isDelete){
                repResult.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("The group you want to delete must be empty")).flush();
                return;
            }
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Request path error")).flush();
            return;
        }
    }




}
