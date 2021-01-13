package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.bean.EventMsgBean;

import com.advantech.mdm.dbmger.entity.EventMsg;
import com.advantech.mdm.dbmger.intf.IEventMsgBean;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.json.EventMsgSerializer;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.criteria.CriteriaBuilder;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.io.IOException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 1/16/20 10:04 AM
 * @description：release restful api for web
 */
public class EventMsgServlet extends CommonServlet {

    private static final Logger LOG = LoggerFactory.getLogger(EventMsgServlet.class);
    private final Gson gson;

    public EventMsgServlet() {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(EventMsg.class, new EventMsgSerializer());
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
                get_0_getAllEventMsgs(req, resp, parseRequestBody);
                break;
            case 1:
                if(path[0].equals("byType")){
                    get_1_eventMsgByType(req, resp, parseRequestBody);
                }else if(path[0].equals("byPage")){
                    get_1_eventMsgByPage(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndType")){
                    get_1_eventMsgByPageAndType(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageInGroup")){
                    get_1_eventMsgByPageInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndKeywords")){
                    get_1_eventMsgByPageAndKeywordsAndTypelist(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndKeywordsInGroup")){
                    get_1_eventMsgByPageAndKeywordsAndTypelistInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeListInGroup")){
                    get_1_eventMsgByPageAndTypeListInGroup(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeList")){
                    get_1_eventMsgByPageAndTypeList(req, resp, parseRequestBody);
                } else if(path[0].equals("byPageAndTypeListInGroupFromDate")){
                    get_1_eventMsgByPageAndTypeListInGroupFromDate(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeListFromDate")){
                    get_1_eventMsgByPageAndTypeListFromDate(req, resp, parseRequestBody);
                }
                //device monitor
                else if(path[0].equals("byPageAndTypeListAndPkgname")){
                    get_1_eventMsgByPageAndTypeListAndPkgname(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeListAndPkgnameFromDate")){
                    get_1_eventMsgByPageAndTypeListAndPkgnameFromDate(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeListAndPkgnameInGroupFromDate")){
                    get_1_eventMsgByPageAndTypeListAndPkgnameInGroupFromDate(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeListAndPkgnameInGroup")){
                    get_1_eventMsgByPageAndTypeListAndPkgnameInGroup(req, resp, parseRequestBody);
                }

                //solution app event msg
                else if(path[0].equals("byPageAndTypeAngPkgname")){
                    get_1_eventMsgByPageAndTypeAngPkgname(req, resp, parseRequestBody);
                }else if(path[0].equals("byPageAndTypeAndPkgnameAndKeywords")){
                    get_1_eventMsgByPageAndTypeAndPkgnameAndKeywords(req, resp, parseRequestBody);
                }else{
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                    return;
                }
                break;
            case 2:
                if(path[0].equals("solutionApp")){
                    if(path[1].equals("byPageAndType")){

                    }else if(path[1].equals("byPageAndTypeAndPkgname")){

                    }
                }
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void get_1_eventMsgByPageAndTypeAngPkgname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String stype = body.getReqBodyValue("type");
        String pkgname = body.getReqBodyValue("pkgname");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||stype == null|| stype.equals("")
                ||pkgname == null|| pkgname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        int type = Integer.valueOf(stype);

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByPageAndTypeAndPkgname(type, pkgname, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeAndPkgname(type, pkgname);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageAndTypeAndPkgnameAndKeywords(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String stype = body.getReqBodyValue("type");
        String pkgname = body.getReqBodyValue("pkgname");
        String keywords = body.getReqBodyValue("keywords");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||stype == null || stype.equals("")
                ||pkgname == null || pkgname.equals("")
                ||keywords == null || keywords.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        int type = Integer.valueOf(stype);

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByPageAndTypeAndPkgnameAndKeywords(type, pkgname, keywords, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeAndAndPkgnameAndKeywords(type, pkgname, keywords);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageFromDate(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String interval = body.getReqBodyValue("interval");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||interval == null || interval.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        java.util.Date dt = new Date();
        long endtime = dt.getTime();
        long startTime = endtime-Long.valueOf(interval);
//        LOG.info("endtime="+endtime+"#starttime="+startTime);

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByPageFromDate(startTime, endtime, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountFromDate(startTime, endtime);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageAndTypeListFromDate(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String interval = body.getReqBodyValue("interval");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||interval == null || interval.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        java.util.Date dt = new Date();
        long endtime = dt.getTime();
        long startTime = endtime-Long.valueOf(interval);

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeListAndPageFromDate(startTime, endtime, typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeListFromDate(startTime, endtime, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }
    private void get_1_eventMsgByPageAndTypeListAndPkgname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String pkgname = body.getReqBodyValue("pkgname");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||pkgname == null || pkgname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeListAndPageAndPkgname(pkgname, typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeListAndPageAndPkgname(pkgname, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void  get_1_eventMsgByPageAndTypeListAndPkgnameFromDate(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String pkgname = body.getReqBodyValue("pkgname");
        String interval = body.getReqBodyValue("interval");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||pkgname == null || pkgname.equals("")
                ||interval == null || interval.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        java.util.Date dt = new Date();
        long endtime = dt.getTime();
        long startTime = endtime-Long.valueOf(interval);

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeListAndPageAndPkgnameFromDate(pkgname,startTime, endtime, typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeListAndPageAndPkgnameFromDate(pkgname, startTime, endtime, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void  get_1_eventMsgByPageAndTypeListAndPkgnameInGroupFromDate(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String pkgname = body.getReqBodyValue("pkgname");
        String groupname = body.getReqBodyValue("groupname");
        String interval = body.getReqBodyValue("interval");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||pkgname == null || pkgname.equals("")
                ||interval == null || interval.equals("")
                ||groupname == null || groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        java.util.Date dt = new Date();
        long endtime = dt.getTime();
        long startTime = endtime-Long.valueOf(interval);

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeListAndPageAndPkgnameInGroupFromDate(groupname, pkgname,startTime, endtime, typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeListAndPageAndPkgnameInGroupFromDate(groupname, pkgname, startTime, endtime, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void  get_1_eventMsgByPageAndTypeListAndPkgnameInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String pkgname = body.getReqBodyValue("pkgname");
        String groupname = body.getReqBodyValue("groupname");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||pkgname == null || pkgname.equals("")
                ||groupname == null || groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeListAndPageAndPkgnameInGroup(groupname, pkgname, typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeListAndPageAndPkgnameInGroup(groupname, pkgname, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageAndTypeListInGroupFromDate(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String groupname = body.getReqBodyValue("groupname");
        String interval = body.getReqBodyValue("interval");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||groupname == null || groupname.equals("")
                ||interval == null || interval.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());
        java.util.Date dt = new Date();
        long endtime = dt.getTime();
        long startTime = endtime-Long.valueOf(interval);
        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventInGroupByTypeListAndPageFromDate(startTime, endtime, groupname,typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountInGroupByTypeListFromDate(startTime, endtime, groupname, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }


    private void get_1_eventMsgByPageAndTypeListInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        String groupname = body.getReqBodyValue("groupname");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")
                ||groupname == null || groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventInGroupByTypeListAndPage(groupname,typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountInGroupByTypeList(groupname, typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }



    private void get_1_eventMsgByPageAndTypeList(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String typeListJson = body.getReqBodyValue("typeList");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeListAndPage(typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByTypeList(typeList);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageAndKeywordsAndTypelistInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String keywords = body.getReqBodyValue("keywords");
        String groupname = body.getReqBodyValue("groupname");
        String typeListJson = body.getReqBodyValue("typeList");
        EventMsgBean eventMsgBean = new EventMsgBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<EventMsg> eventMsgs = null;
        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());
        long count = -1;
        if(keywords == null || keywords.equals("")){
            eventMsgs = eventMsgBean.getEventInGroupByPage(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = eventMsgBean.getEventCountInGroup(groupname);
        }else{
            eventMsgs = eventMsgBean.getEventByPageAndKeywordsInGroup(groupname, typeList, keywords, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = eventMsgBean.getEventCountByKeywordsInGroup(groupname, typeList, keywords);
        }

        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(eventMsgs);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }


    private void get_1_eventMsgByPageAndKeywordsAndTypelist(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String keywords = body.getReqBodyValue("keywords");
        String typeListJson = body.getReqBodyValue("typeList");
        EventMsgBean eventMsgBean = new EventMsgBean();

        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||typeListJson == null|| typeListJson.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());
        List<EventMsg> eventMsgs = null;
        long count = -1;
        if(keywords == null || keywords.equals("")){
            eventMsgs = eventMsgBean.getEventByTypeListAndPage(typeList, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = eventMsgBean.getEventCountByTypeList(typeList);
        }else{
            eventMsgs = eventMsgBean.getEventByPageAndKeywords(typeList, keywords, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = eventMsgBean.getEventCountByKeywords(typeList, keywords);
        }

        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get client device error")).flush();
            return;
        }
        String json = this.gson.toJson(eventMsgs);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageInGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String groupname = body.getReqBodyValue("groupname");
        if(currentpage == null || currentpage.equals("")
            ||limit == null || limit.equals("")
            ||groupname == null || groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventInGroupByPage(groupname, Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountInGroup(groupname);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPageAndType(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        String type = body.getReqBodyValue("type");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
                ||type == null || type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByTypeAndPage(Integer.valueOf(type), Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCountByType(Integer.valueOf(type));
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_eventMsgByPage(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {

        String currentpage = body.getReqBodyValue("currentpage");
        String limit = body.getReqBodyValue("limit");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        EventMsgBean eventMsgBean = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgBean.getEventByPage(Integer.valueOf(currentpage), Integer.valueOf(limit));
        if (eventMsgs == null) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Event msg is empty")).flush();
            return;
        }

        String json = this.gson.toJson(eventMsgs);
        long count = eventMsgBean.getEventCount();
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_0_getAllEventMsgs(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        IEventMsgBean eventMsgService = new EventMsgBean();
        List<EventMsg> eventMsgs = eventMsgService.getEvent();
        if(eventMsgs != null){
            String json = this.gson.toJson(eventMsgs);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get event msgs fail")).flush();
            return;
        }

    }

    private void get_1_eventMsgByType(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody)  throws ServletException, IOException {
        IEventMsgBean eventMsgService = new EventMsgBean();
        String type = parseRequestBody.getReqBodyValue("type");
        List<EventMsg> eventMsgs = eventMsgService.getEventByType(Integer.valueOf(type));
        if(eventMsgs != null){
            String json = this.gson.toJson(eventMsgs);
            resp.setContentType("application/json");
            resp.getOutputStream().write(json.getBytes("UTF-8"));
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get event msgs by type fail")).flush();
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
                    post_1_batchDeleteEventMsg(req, resp, parseRequestBody);
                }else if(func.equals("deleteByTypeList")){
                    post_1_deleteEventMsgByTypeList(req, resp, parseRequestBody);
                }else if(func.equals("deleteByTypeListAndGroup")){
                    post_1_deleteEventMsgByTypeListAndGroup(req, resp, parseRequestBody);
                } else if (func.equals("deleteByType")) {
                    post_1_deleteEventMsgByType(req, resp, parseRequestBody);
                } else if(func.equals("deleteByTypeAndGroup")){
                    post_1_deleteEventMsgByTypeAndGroup(req, resp, parseRequestBody);
                }
                //solution app api
                else if(func.equals("deleteByTypeAndPkgname")){
                    post_1_deleteEventMsgByTypeAndPkgname(req, resp, parseRequestBody);
                } else {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                    return;
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void post_1_deleteEventMsgByTypeAndPkgname(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String type = body.getReqBodyValue("type");
        String pkgname = body.getReqBodyValue("pkgname");
        if(type == null|| type.equals("")
        ||pkgname == null|| pkgname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        EventMsgBean eventMsgBean = new EventMsgBean();
        boolean isDelete = eventMsgBean.deleteEventAllByPkgnameAndType(Integer.valueOf(type), pkgname);

        JSONObject result = new JSONObject();
        if(isDelete){
            result.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Batch delete event msg error")).flush();
            return;
        }
    }

    private void post_1_deleteEventMsgByType(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String type = body.getReqBodyValue("type");
        if(type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        EventMsgBean eventMsgBean = new EventMsgBean();
        boolean isDelete = eventMsgBean.deleteEventByType(Integer.valueOf(type));

        JSONObject result = new JSONObject();
        if(isDelete){
            result.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Batch delete event msg error")).flush();
            return;
        }
    }

    private void post_1_deleteEventMsgByTypeAndGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String type = body.getReqBodyValue("type");
        String groupname = body.getReqBodyValue("groupname");

        if(type == null|| type.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        EventMsgBean eventMsgBean = new EventMsgBean();
        boolean isDelete = eventMsgBean.deleteEventAllInGroupAndType(groupname, Integer.valueOf(type));

        JSONObject result = new JSONObject();
        if(isDelete){
            result.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Batch delete event msg error")).flush();
            return;
        }
    }

    private void post_1_deleteEventMsgByTypeList(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String typeListJson = body.getReqBodyValue("typeList");

        if(typeListJson == null|| typeListJson.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        EventMsgBean eventMsgBean = new EventMsgBean();
        boolean isDelete = eventMsgBean.deleteEventByTypeList(typeList);

        JSONObject result = new JSONObject();
        if(isDelete){
            result.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Batch delete event msg error")).flush();
            return;
        }
    }

    private void post_1_deleteEventMsgByTypeListAndGroup(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String groupname = body.getReqBodyValue("groupname");
        String typeListJson = body.getReqBodyValue("typeList");

        if(typeListJson == null|| typeListJson.equals("")
                ||groupname == null|| groupname.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        List<Integer> typeList = this.gson.fromJson(typeListJson, new TypeToken<List<Integer>>() {
        }.getType());

        EventMsgBean eventMsgBean = new EventMsgBean();
        boolean isDelete = eventMsgBean.deleteEventAllInGroupAndTypeList(groupname, typeList);

        JSONObject result = new JSONObject();
        if(isDelete){
            result.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Batch delete event msg error")).flush();
            return;
        }
    }

    private void post_1_batchDeleteEventMsg(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
        String eids = body.getReqBodyValue("eids");

        if(eids == null || eids.equals("")){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("eids is null")).flush();
            return;
        }
        try {
            boolean isDelete = false;
            List<String> eidlist = this.gson.fromJson(eids, new TypeToken<List<String>>() {
            }.getType());
            for(String eidString: eidlist){
                IEventMsgBean embean = new EventMsgBean();
                long eid = Long.valueOf(eidString);
                isDelete = embean.deleteEventByEid(eid);
            }
            JSONObject repResult = new JSONObject();
            if(isDelete){
                repResult.put("status", org.eclipse.leshan.ResponseCode.CHANGED);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(repResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().format(ResponseError.genResponseError("Batch delete event msg error")).flush();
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
                delete_0_AllEventMsg(req, resp);
                break;
            case 1:
                long eid = Long.valueOf(path[0]);
                delete_1_byEid(req, resp, eid);
                break;
            case 2:
                func = path[0];
                if(func.equals("byType")){
                    String type = path[1];
                    delete_2_byType(req, resp, Integer.valueOf(type));
                }else if(func.equals("byGroup")){
                    String groupname = path[1];
                    delete_2_byGroup(req, resp, groupname);
                }else{
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                    return;
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void delete_0_AllEventMsg(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IEventMsgBean eventMsgService = new EventMsgBean();
        JSONObject result = new JSONObject();
        if(eventMsgService.deleteEventAll()){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete all event msg error")).flush();
            return;
        }
    }

    private void delete_1_byEid(HttpServletRequest req, HttpServletResponse resp, long eid) throws ServletException, IOException {
        IEventMsgBean eventMsgService = new EventMsgBean();
        JSONObject result = new JSONObject();
        if(eventMsgService.deleteEventByEid(eid)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete event msg by eid error")).flush();
            return;
        }
    }

    private void delete_2_byType(HttpServletRequest req, HttpServletResponse resp, int type) throws ServletException, IOException {
        IEventMsgBean eventMsgService = new EventMsgBean();
        JSONObject result = new JSONObject();
        if(eventMsgService.deleteEventByType(type)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete event msg by type error")).flush();
            return;
        }
    }

    private void delete_2_byGroup(HttpServletRequest req, HttpServletResponse resp, String groupname) throws ServletException, IOException {
        IEventMsgBean eventMsgService = new EventMsgBean();
        JSONObject result = new JSONObject();
        if(eventMsgService.deleteEventAllInGroup(groupname)){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Delete event msg by groupname error")).flush();
            return;
        }
    }
}
