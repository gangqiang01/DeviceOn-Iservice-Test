package org.eclipse.leshan.standalone.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.ibm.mqttv3.binding.ResponseError;
import org.eclipse.leshan.standalone.utils.AES;
import  org.eclipse.leshan.standalone.utils.JwtUtil;


import java.io.IOException;
import java.net.URLDecoder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class CommonServlet extends HttpServlet
{
    public static final String headerName = "accesstoken";
    public static final String srpTokenName = "Srptoken";
    private static final String SEPARATOR = "#";
    public static final String SRPNAME = "apphub";
    private static final long TIMEOUT = 60;//1min
    private static final Logger LOG = LoggerFactory.getLogger(CommonServlet.class);

    private boolean isValid(HttpServletRequest httpServletRequest, String token){
        try{
            if(token == null|| token.equals("")){
                return false;
            }
            String uname;
            HttpSession session = httpServletRequest.getSession();
            String username = JwtUtil.getSubject(token);
            uname = (String)session.getAttribute("username");
            if(username == null){
                return false;
            }
        }catch(Exception e){
            LOG.error("jwtError:"+ e);
            return false;
        }

        return true;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        resp.setHeader("Access-Control-Max-Age", "3600");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, accesstoken, Authorization,timeout, Srptoken");
        resp.setHeader("Access-Control-Allow-Credentials", "true");
        String OPTIONMETHOD  =  "OPTIONS";
        String token = req.getHeader(headerName);
        String srpToken = req.getHeader(srpTokenName);
        //common valid
        if(isValid(req, token)||
            isSrpToken(srpToken)
                || req.getMethod().equals(OPTIONMETHOD)
                ||req.getRequestURI().indexOf("/api/solutionApp/getIconByName") != -1
                ||req.getRequestURI().indexOf("/api/configmgr/downloadConfigFile") != -1
                ||req.getRequestURI().indexOf("/api/devicemgr/agentLog") > -1
                ||req.getRequestURI().indexOf("/api/devicemgr/log") > -1
                //screen shot
                ||req.getRequestURI().indexOf("/api/devicemgr/screenshotimg") > -1
                ||req.getRequestURI().indexOf("/api/configmgr/time") > -1
        ){
            super.service(req, resp);
        }else{
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().format(ResponseError.genResponseError("illegal user")).flush();
        }
    }

    public static boolean isSrpToken(String srpToken){
        try{
            if(srpToken == null)
                return false;
            srpToken = URLDecoder.decode(srpToken, "utf-8");
//            LOG.info("srptoken:"+srpToken);
            String result = AES.Decrypt(srpToken);
//            LOG.info("srptoken result:"+result);
            String[] resArray = result.split(SEPARATOR);
            long nowTime = System.currentTimeMillis()/1000;
            long otime = Long.valueOf(resArray[0]).longValue();
//            LOG.info(nowTime+"##"+otime);
            String srpname = resArray[1];

            if((nowTime-otime) < TIMEOUT && srpname.equals(SRPNAME)){
                return true;
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }
}
