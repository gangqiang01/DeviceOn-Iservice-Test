package org.eclipse.leshan.standalone.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

import com.google.gson.JsonArray;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.SystemUtils;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.utils.ParseRequestBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.sf.json.JSONObject;
import net.sf.json.JSONArray;
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.User;
import java.net.*;

public class ServiceServlet extends CommonServlet {
    private static final Logger LOG = LoggerFactory.getLogger(ServiceServlet.class);
    public ServiceServlet() {
        //TODO
    }

    private boolean scanPort(String host, int port) {
        try {
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), 5000);
            socket.close();
            return true;
        } catch (Exception ex) {
            //System.out.println("Port " + port + " is close");
            return false;
        }
    }

    private void get_1_servicestatus(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        JSONObject jsonObj = new JSONObject();
        JSONArray statusArray = new JSONArray();
        UserBean userBean = new UserBean();
        User user = userBean.getUserByUserName("admin");
        String repoIp = user.getrepoIp();
        String vncIp = user.getVncIp();
        String strVncPort = user.getVncPort();
        int vncPort = 9191;
        int astorePortalPort = 30001;
        int astoreFilePort = 30002;
        if(strVncPort != null && !strVncPort.equals("")){
            vncPort = Integer.parseInt(strVncPort);
        }

        // astore server status
        JSONObject astoreObj = new JSONObject();
        boolean bAstore = false;
        if(repoIp != null && !repoIp.equals("")) {
            bAstore = scanPort(repoIp, astorePortalPort) && scanPort(repoIp, astoreFilePort);
        }
        astoreObj.put("name", "astore server");
        astoreObj.put("status", bAstore);
        statusArray.add(0, astoreObj);

        // vnc server status
        JSONObject vncObj = new JSONObject();
        boolean bVnc = false;
        if(vncIp != null && !vncIp.equals("")){
            bVnc = scanPort(vncIp, vncPort);
        }
        vncObj.put("name", "vnc server");
        vncObj.put("status", bVnc);
        statusArray.add(1, vncObj);

        jsonObj.put("status", ResponseCode.CHANGED);
        jsonObj.put("content", statusArray);
        String content = jsonObj.toString();
        resp.setContentType("application/json");
        resp.getOutputStream().write(content.getBytes("UTF-8"));
        resp.setStatus(HttpServletResponse.SC_OK);
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        String func = null;
        switch(length){
            case 1:
                func = path[0];
                if(func.equals("status")) {
                    get_1_servicestatus(req, resp);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //TODO
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //TODO
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //TODo
    }

}

