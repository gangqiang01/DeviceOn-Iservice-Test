package org.eclipse.leshan.standalone.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

import com.advantech.mdm.dbmger.entity.User;
import com.ibm.mqttv3.binding.ResponseError;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.utils.JwtUtil;

import net.sf.json.JSONObject;

import com.advantech.mdm.dbmger.bean.UserBean;

import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.codec.digest.DigestUtils;


public class LoginServlet extends HttpServlet
{
    private static final Logger LOG = LoggerFactory.getLogger(LoginServlet.class);

    protected void service(HttpServletRequest req, HttpServletResponse resp)throws ServletException, IOException {
        resp.setHeader("Access-Control-Allow-Origin", req.getHeader("Origin"));
        resp.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        resp.setHeader("Access-Control-Max-Age", "3600");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type,accesstoken");
        resp.setHeader("Access-Control-Allow-Credentials", "true");
        super.service(req, resp);
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ParseRequestBody parseRequestBody = new ParseRequestBody(request);
        UserBean userBean = new UserBean();
        JSONObject repResult = new JSONObject();
        String username = parseRequestBody.getReqBodyValue("username");
        String password = parseRequestBody.getReqBodyValue("password");
        String encodePwd = DigestUtils.md5Hex(password);
        HttpSession session = request.getSession();
        User user = userBean.getUserByUserName(username);
        if(user == null){
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().format(ResponseError.genResponseError("User does not exist")).flush();
            return;
        }
        response.setContentType("application/json");
        if(user.getPasswd().equals(encodePwd)){
            session.setAttribute("username", username);
            String token = JwtUtil.generateToken(username, 1000*60*60);
            repResult.put("status", ResponseCode.CHANGED.toString());
            repResult.put("token", token);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().print(repResult);
            return;

        }else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().format(ResponseError.genResponseError("Username or password error")).flush();
            return;
        }
    }
}

