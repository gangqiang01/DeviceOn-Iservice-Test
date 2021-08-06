package org.eclipse.leshan.standalone.servlet;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.IUserBean;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ibm.mqttv3.binding.ResponseError;
import net.sf.json.JSONObject;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.StringUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.servlet.json.UserSerializer;
import org.eclipse.leshan.standalone.utils.EmailUtil;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;

public class UserServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(UserServlet.class);
    private final Gson gson;

    public UserServlet() {

        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(User.class, new UserSerializer());
        gsonBuilder.setDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
        this.gson = gsonBuilder.create();
    }

    private void get_0_users(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        IUserBean userServer = new UserBean();
        User[] users = userServer.getUserAll();
        if(users == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Get user error")).flush();
            return;
        }
        String json = this.gson.toJson(users);
        resp.setContentType("application/json");
        resp.getOutputStream().write(json.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_usersByPage(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String currentpage = parseRequestBody.getReqBodyValue("currentpage");
        String limit = parseRequestBody.getReqBodyValue("limit");
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IUserBean userServer = new UserBean();
        User[] users = userServer.getUserAllByPage(Integer.valueOf(currentpage), Integer.valueOf(limit));
        long count = userServer.getUserCount();
        if(users == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Get user error")).flush();
            return;
        }
        String json = this.gson.toJson(users);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_usersByPageAndKeywords(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String currentpage = parseRequestBody.getReqBodyValue("currentpage");
        String limit = parseRequestBody.getReqBodyValue("limit");
        String keywords = parseRequestBody.getReqBodyValue("keywords");
        User[] users = null;
        long count = -1;
        if(currentpage == null || currentpage.equals("")
                ||limit == null || limit.equals("")
        ){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        if(keywords == null|| keywords.equals("")){
            IUserBean userServer = new UserBean();
            users = userServer.getUserAllByPage(Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = userServer.getUserCount();
        }else{
            IUserBean userServer = new UserBean();
            users = userServer.getUserByPageAndKeywords(keywords, Integer.valueOf(currentpage), Integer.valueOf(limit));
            count = userServer.getUserCountByKeywords(keywords);
        }

               if(users == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Get user error")).flush();
            return;
        }
        String json = this.gson.toJson(users);
        JSONObject result = new JSONObject();
        result.put("count",count);
        result.put("data",json);
        resp.setContentType("application/json");
        resp.getOutputStream().write(result.toString().getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
        return;
    }

    private void get_1_userByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String username = parseRequestBody.getReqBodyValue("name");
        if(username == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(username);
        if(u == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Get user error")).flush();
            return;
        }
        String json = this.gson.toJson(u);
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
            case 0:
                get_0_users(req, resp);
                break;
            case 1:
                if(path[0].equals("byname")){
                    get_1_userByName(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("byPage")){
                    get_1_usersByPage(req, resp, parseRequestBody);
                    break;
                }else if(path[0].equals("byPageAndKeywords")){
                    get_1_usersByPageAndKeywords(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void put_1_resetPasswd(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String name = parseRequestBody.getReqBodyValue("name");
        String oldpasswd = parseRequestBody.getReqBodyValue("oldpasswd");
        String newpasswd = parseRequestBody.getReqBodyValue("newpasswd");
        if(name == null || name.equals("") || oldpasswd == null || oldpasswd.equals("") || newpasswd == null || newpasswd.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        String encodeOldPwd = DigestUtils.md5Hex(oldpasswd);
        String encodeNewPwd = DigestUtils.md5Hex(newpasswd);

        JSONObject userResult = new JSONObject();
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(name);
        if(u != null){
            if(u.getPasswd().equals(encodeOldPwd)){
                u.setPasswd(encodeNewPwd);
                userServer.updateUser(u);
                userResult.put("status", ResponseCode.CHANGED.toString());
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().println(userResult);
                return;
            }else{
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().format(ResponseError.genResponseError("Old password is incorrect")).flush();
                return;
            }
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("This user does not exist")).flush();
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
                if(path[0].equals("resetPasswd")){
                    put_1_resetPasswd(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }

    private void post_0_createUser(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException{
        String name = parseRequestBody.getReqBodyValue("name");
        String password = parseRequestBody.getReqBodyValue("password");
        String role = parseRequestBody.getReqBodyValue("role");
        String email = parseRequestBody.getReqBodyValue("email");
        if(name == null || name.equals("") || password == null || password.equals("") || role == null || role.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        UserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(name);
        if(user != null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("The user already exists")).flush();
            return;
        }
        String pwd = DigestUtils.md5Hex(password);
        JSONObject result = new JSONObject();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        User u = new User();
         u.setName(name);
         u.setPasswd(pwd);
         u.setEmail(email);
         Date dt = new Date();
         u.setTs(dt.getTime());
         u.setRole(Integer.valueOf(role));
         try{
             session.save(u);
             if(EmailUtil.sendMail(email, name, password)){
                 tx.commit();
                 result.put("status", ResponseCode.CHANGED.toString());
                 resp.setStatus(HttpServletResponse.SC_OK);
                 resp.getWriter().println(result);
                 return;
             }else{
                 if(tx != null)
                 tx.rollback();
                 resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                 resp.getWriter().format(ResponseError.genResponseError("Email Server error")).flush();
                 return;
             }
         }catch (Exception e){
             e.printStackTrace();
             resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
             resp.getWriter().format(ResponseError.genResponseError("Create user error")).flush();
             return;
         }finally {
             session.close();
         }

    }

    private void post_1_updateUserByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String name = parseRequestBody.getReqBodyValue("name");
        String role = parseRequestBody.getReqBodyValue("role");
        if(name == null || name.equals("")  || role == null || role.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        JSONObject result = new JSONObject();
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(name);
        if(u == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("User name error")).flush();
            return;
        }
        u.setRole(Integer.valueOf(role));
        boolean isSuccess = userServer.updateUser(u);
        if(isSuccess){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Update user error")).flush();
            return;
        }
    }

    private void post_1_updateEmailByName(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String name = parseRequestBody.getReqBodyValue("name");
        String email = parseRequestBody.getReqBodyValue("email");
        if(name == null || name.equals("")  || email == null || email.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }

        JSONObject result = new JSONObject();
        IUserBean userServer = new UserBean();
        User u = userServer.getUserByUserName(name);
        if(u == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("User name error")).flush();
            return;
        }
        u.setEmail(email);
        boolean isSuccess = userServer.updateUser(u);
        if(isSuccess){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Update user error")).flush();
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
        switch (length) {
            case 0:
                post_0_createUser(req, resp, parseRequestBody);
                break;
            case 1:
                if(path[0].equals("byname")){
                    post_1_updateUserByName(req, resp, parseRequestBody);
                }else if(path[0].equals("updateEmail")){
                    post_1_updateEmailByName(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }
    }
    private void delete_1_UserByName(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        String name = path[0];
        if(name == null || name.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        IUserBean userServer = new UserBean();
        User user = userServer.getUserByUserName(name);
        if(user == null){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        long uid = user.getUid();

        JSONObject result = new JSONObject();
        boolean isSuccess = userServer.deleteUserAndDepend(uid);
        if(isSuccess){
            result.put("status", ResponseCode.CHANGED.toString());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(result);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Delete user error")).flush();
            return;
        }
    }
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        if (path.length == 1){
            delete_1_UserByName(req, resp);
        }
    }

}