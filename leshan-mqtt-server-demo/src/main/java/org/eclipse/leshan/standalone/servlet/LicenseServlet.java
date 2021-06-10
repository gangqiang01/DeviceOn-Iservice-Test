package org.eclipse.leshan.standalone.servlet;

import javax.servlet.MultipartConfigElement;
import javax.servlet.ServletException;
import javax.servlet.http.*;

import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.User;
import com.ibm.mqttv3.binding.ResponseError;
import leshan.server.mqtt.impl.ClientRegistryAdvImpl;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.server.Request;
import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.standalone.truelicense.VerifyLicense;
import org.eclipse.leshan.standalone.utils.*;
import org.omg.Messaging.SYNC_WITH_TRANSPORT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Collection;

/**
 * Created by root on 19-7-22.
 */
public class LicenseServlet extends HttpServlet {
    private String licenseDir = System.getProperty("user.dir") + "/license";
    private static final Logger LOG = LoggerFactory.getLogger(LicenseServlet.class);
    private final String BASEURL = "https://wise-paas.advantech.com";
    private final String LOCALE = "en-us";

    private boolean verifyLicense(){
        boolean ret = false;
        VerifyLicense vLicense = new VerifyLicense();
        vLicense.setParam("param.properties");
        ret = vLicense.verify();
        return ret;
    }

    private void post_1_add(HttpServletRequest request, HttpServletResponse response, ParseRequestBody body) throws ServletException, IOException {
        //File file1 = (File) req.getAttribute( "filename" );
        //String licFileName = licenseDir + "/androidlink.lic";
        HttpSession session = request.getSession();
        String uname = (String)session.getAttribute("username");
        if(uname == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().format(ResponseError.genResponseError("Server session timeout")).flush();
            return;
        }
        UserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(uname);
        String licenseKey = user.getLicenseKey();
        String authCode = user.getAuthcode();
        if(licenseKey == null || licenseKey.equals("")
        || authCode == null || authCode.equals("")){
            MultipartConfigElement multipartConfigElement = new MultipartConfigElement((String)null);
            request.setAttribute(Request.__MULTIPART_CONFIG_ELEMENT, multipartConfigElement);
            response.setContentType("text/html;charset=UTF-8");
            // Create path components to save the file
            final Part filePart = request.getPart("filelic");
            String licFileName = licenseDir + "/androidlink.lic";

            OutputStream out = null;
            InputStream filecontent = null;

            try {
                File licFile = new File(licenseDir);
                if(!licFile.exists()){
                    licFile.mkdirs();
                }
                out = new FileOutputStream(new File(licFileName));
                filecontent = filePart.getInputStream();
                boolean ret = false;
                int read = 0;
                final byte[] bytes = new byte[1024];

                while ((read = filecontent.read(bytes)) != -1) {
                    out.write(bytes, 0, read);
                }
                LOG.info("upload success");

                ret = verifyLicense();
                if(ret == true) {
                    JSONObject repResult = new JSONObject();
                    repResult.put("status", ResponseCode.CHANGED);
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().println(repResult);
                    return;
                }else{
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.getWriter().format(ResponseError.genResponseError("Verify license fail")).flush();
                }
            } catch (FileNotFoundException fne) {
                LOG.info("upload error");
                fne.printStackTrace();
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().format(ResponseError.genResponseError("Upload file error")).flush();
                return;
            } finally {
                if (out != null) {
                    out.close();
                }
                if (filecontent != null) {
                    filecontent.close();
                }
            }
        }else{
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().format(ResponseError.genResponseError("License from WISE-PaaS  has been activated")).flush();
            return;
        }

    }

    private void post_1_verifyAuthcode(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody body) throws ServletException, IOException {
//        String licenseKey = body.getReqBodyValue("licenseKey");
        String authCode = body.getReqBodyValue("authCode");
        if(authCode == null || authCode.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        HttpSession session = req.getSession();
        String uname = (String)session.getAttribute("username");
        if(uname == null){
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().format(ResponseError.genResponseError("Server session timeout")).flush();
            return;
        }

        String licenseKey = (String)session.getAttribute("licenseKey");
        if(licenseKey == null){
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().format(ResponseError.genResponseError("Server session timeout")).flush();
            return;
        }
        VerifyWpLicense verifyWpLicense = new VerifyWpLicense(licenseKey, authCode);
        Boolean ret = verifyWpLicense.verify();
        if(ret){
            UserBean userBean = new UserBean();
            User user = userBean.getUserByUserName(uname);
            user.setAuthcode(authCode);
            user.setLicenseKey(licenseKey);
            userBean.updateUser(user);
            JSONObject repResult = new JSONObject();
            repResult.put("status", ResponseCode.CHANGED);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().println(repResult);
            return;
        }else{
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Verify authcode fail")).flush();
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
            case 1:
                func = path[0];
                if(func.equals("add")) {
                    post_1_add(req, resp, parseRequestBody);
                }else if(func.equals("verifyauthcode")){
                    post_1_verifyAuthcode(req, resp, parseRequestBody);
                }
                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                break;
        }
    }

    private void get_1_hardwareinfo(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        JSONObject repResult = new JSONObject();
        String licFileName = licenseDir + "/androidlink.lic";
        String name = null;
        String info = null;
        String encryInfo = null;
        name = SystemUtil.selectNetName();
        if(name == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get license info fail")).flush();
            return;
        }
        info = SystemUtil.getMACAddressFromSys(name);
        if(info == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get license info fail")).flush();
            return;
        }
        encryInfo = DESUtil.encrypt(DESUtil.licenseKey, info);
        int maxAgent = ClientRegistryAdvImpl.getMaxAgent();
        HttpSession session = req.getSession();
        String uname = (String)session.getAttribute("username");
        if(uname == null){
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().format(ResponseError.genResponseError("Server session timeout")).flush();
            return;
        }
        UserBean userBean = new UserBean();
        User user = userBean.getUserByUserName(uname);
        String licenseKey = user.getLicenseKey();
        String authCode = user.getAuthcode();
        if(licenseKey == null || licenseKey.equals("")
                || authCode == null || authCode.equals("")){
            File licFile = new File(licFileName);
            boolean ret = false;

            if(licFile.exists()){
                ret = verifyLicense();
                if(ret){
                    maxAgent = ClientRegistryAdvImpl.getMaxAgent();
                }
            }
        }else{
            VerifyWpLicense verifyWpLicense = new VerifyWpLicense(licenseKey, authCode);
            Boolean ret = verifyWpLicense.verify();
            if(ret){
                maxAgent = ClientRegistryAdvImpl.getMaxAgent();
            }
        }

        JSONObject userPermissionJson = new JSONObject();
        userPermissionJson.put("maxAgent", maxAgent);
        userPermissionJson.put("deviceInfo", encryInfo);
        repResult.put("status", ResponseCode.CONTENT);
        repResult.put("info", userPermissionJson);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void get_1_licenseQRcodeData(HttpServletRequest req, HttpServletResponse resp, ParseRequestBody parseRequestBody) throws ServletException, IOException {
        String licenseKey = parseRequestBody.getReqBodyValue("licenseKey");
        if( licenseKey == null ||  licenseKey.equals("")){
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().format(ResponseError.genResponseError("Parameter error")).flush();
            return;
        }
        HttpSession session = req.getSession();
        String uname = (String)session.getAttribute("username");
        if(uname == null){
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().format(ResponseError.genResponseError("Server session timeout")).flush();
            return;
        }

        session.setAttribute("licenseKey", licenseKey);
        JSONObject repResult = new JSONObject();

        //get aliyun instance id
        String macAddress= AliyunUtil.getLicInfo();
        if(macAddress == null){
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().format(ResponseError.genResponseError("Get license info fail")).flush();
            return;
        }
        
        //        https://srp-management.wise-paas.com/api/partNum/authcode?pn=32WPEDGEADDM01&licensekey=1-1U0M70W&machineID=000BAB123412
        String qrcodeData = String.format("%s/en-us/marketplace/activation-offline-authcode?partnumber=%s&machineID=%s&tid=%s",
                BASEURL,
                VerifyWpLicense.PARTNUMBER,
                macAddress,
                licenseKey);
        repResult.put("status", ResponseCode.CONTENT);
        repResult.put("data", qrcodeData);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    private void get_1_licenseId(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        JSONObject repResult = new JSONObject();
        JSONObject result = new JSONObject();
        VerifyEnsaasLicense verifyEnsaasLicense = VerifyEnsaasLicense.getInstance();
        String licenseId = verifyEnsaasLicense.getLicenseID();
        verifyEnsaasLicense.verifyWithActiveInfo();
        int maxAgent = ClientRegistryAdvImpl.getMaxAgent();

        String mac = SystemUtil.getMac();
        result.put("licenseId", licenseId);
        result.put("mac", mac);
        result.put("maxAgent", maxAgent);
        repResult.put("status", ResponseCode.CONTENT);
        repResult.put("data", result);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().println(repResult);
        return;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //Timer.Context context = requests.time();
        String[] path = StringUtils.split(req.getPathInfo(), '/');
        ParseRequestBody parseRequestBody = new ParseRequestBody(req);
        int length = 0;
        if(path == null)
            length = 0;
        else
            length = path.length;
        switch (length) {
            case 1:
                // get devices by groupname
                //get self license info
                if(path[0].equals("licinfo")){
                    get_1_hardwareinfo(req, resp, parseRequestBody);
                } else if (path[0].equals("qrcodedata")) {
                    get_1_licenseQRcodeData(req, resp, parseRequestBody);
                }
                // ensaas license
                else if(path[0].equals("licenseId")){
                    get_1_licenseId(req, resp);
                }

                break;
            default:
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid path");
                return;
        }

    }
}
