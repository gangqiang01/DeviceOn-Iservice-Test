package org.eclipse.leshan.standalone.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.ibm.mqttv3.binding.ResponseError;
import  org.eclipse.leshan.standalone.utils.JwtUtil;


import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class CommonServlet extends HttpServlet
{
    public static final String headerName = "accesstoken";
    private static final Logger LOG = LoggerFactory.getLogger(CommonServlet.class);

    private boolean isValid(HttpServletRequest httpServletRequest, String token){
        try{
            String uname;
            HttpSession session = httpServletRequest.getSession();
            String username = JwtUtil.getSubject(httpServletRequest, token);
            uname = (String)session.getAttribute("username");
            if(username == null || !uname.equals(username)){
                return false;
            }
        }catch(Exception e){
            LOG.info("jwtError:"+ e);
            return false;
        }

        return true;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        resp.setHeader("Access-Control-Allow-Origin", req.getHeader("Origin"));
        resp.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        resp.setHeader("Access-Control-Max-Age", "3600");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type,accesstoken,timeout");
        resp.setHeader("Access-Control-Allow-Credentials", "true");
        String mothod  =  "OPTIONS";
        String token = req.getHeader(headerName);
//        LOG.info("request url"+ req.getRequestURI());

        //extend solution app valid
//        if(req.getRequestURI().indexOf("/api/solutionApp/") != -1){
//            if(req.getRequestURI().indexOf(StatusType.EXTEND_GET_TARGET) != -1
//                    || req.getRequestURI().indexOf(StatusType.EXTEND_PUT_TARGET) != -1
//                    || req.getMethod().equals("GET")
//                    ){
//                super.service(req, resp);
//                return;
//            }
//        }

        //common valid
        if(isValid(req, token)
                || req.getMethod().equals(mothod)
                ||req.getRequestURI().indexOf("/api/solutionApp/getIconByName") != -1
                ||req.getRequestURI().indexOf("/api/configmgr/downloadConfigFile") != -1
                //screen shot
                ||req.getRequestURI().indexOf("screenshotimg") != -1
                //for solution apps
//                || (req.getRequestURI().indexOf("/api/devicemgr") != -1&& req.getMethod().equals("GET"))
//                || (req.getRequestURI().indexOf("/api/groupmgr") != -1&& req.getMethod().equals("GET"))
//                || req.getRequestURI().indexOf(StatusType.APP_CANCELKIOSK_TARGET) != -1
//                || req.getRequestURI().indexOf(StatusType.APP_SETKIOSK_TARGET) != -1
//                || req.getRequestURI().indexOf(StatusType.APP_START_TARGET) != -1
//                || req.getRequestURI().indexOf(StatusType.APP_STOP_TARGET) != -1
        ){
//            // user permission control
//            String requestUrl = req.getRequestURI();
//            HttpSession session = req.getSession();
//            String username = (String)session.getAttribute("username");
//            UserBean userBean = new UserBean();
//            User u = userBean.getUserByUserName(username);
//            int role = u.getRole();
//            UserRole userRole = UserRole.values()[role];
//            switch (userRole){
//                case ADMINISTRATOR:
//                    break;
//                case SUPERUSER:
//                    if(requestUrl.indexOf("/api/usermgr/") != -1){
//                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//                        resp.getWriter().format(ResponseError.genResponseError("The user's permissions error")).flush();
//                        return;
//                    }
//                    break;
//                case GENERALUSER:
//                    if(requestUrl.indexOf("/api/usermgr/") != -1){
//                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//                        resp.getWriter().format(ResponseError.genResponseError("The user's permissions error")).flush();
//                        return;
//                    }
//                    break;
//                default:
//                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//                    resp.getWriter().format(ResponseError.genResponseError("The user's permissions error")).flush();
//            }


            super.service(req, resp);
        }else{
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().format(ResponseError.genResponseError("illegal user")).flush();
        }
    }

}
