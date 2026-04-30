package org.eclipse.leshan.standalone.utils;


import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.User;
import net.sf.json.JSONObject;
import org.eclipse.leshan.standalone.servlet.constant.UserRole;
import org.eclipse.leshan.util.StringUtils;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @date ：Created in 9/2/20 11:33 AM
 * @description：restful api  from cloud
 */

public class RepoRestfulManager {

    private String repoIp = "127.0.0.1";
    private String repoPort = "30001";
    private final String PROTOCOL = "http://";
    private final String SRPNAME = "apphub";
    public RepoRestfulManager(){
//        String port = System.getenv("apphub_repo_port");
//        if(port != null){
//            repoPort = port;
//        }
//        UserBean userService = new UserBean();
//        List<User> users = userService.getUserByRole(UserRole.ADMINISTRATOR.ordinal());
//        if(users !=null){
//            User user = users.get(0);
//            String ip = user.getRepoIp();
//            if(!StringUtils.isEmpty(ip)){
//                repoIp = ip;
//            }
//        }
//        if(!org.apache.commons.lang.StringUtils.isBlank(System.getenv("SERVER_HOST"))){
//            repoIp = System.getenv("SERVER_HOST");
//        }
    }
    public String doGet (String path){
        String url =  PROTOCOL+ repoIp+ ":"+ repoPort+  path;
        Map<String, String> setHeader = new HashMap<String, String>();
        String srpToken = createSrptoken();
        System.out.println("url="+ url + "##srptoken="+srpToken);
        setHeader.put("Srptoken", srpToken);
        setHeader.put("Content-Type", "application/json");
        String res = HttpUtil.doGet(url, setHeader);
        if(res == null){
            return null;
        }
        return res;
    }


    public String createSrptoken(){
//        String url =  PROTOCOL+ repoIp+ ":"+ repoPort + "/configMap/time";
//        String skey = "androidlink/apphub%#$abc";
//        Map<String, String> setHeader = new HashMap<String, String>();
//        long nowTime = System.currentTimeMillis()/1000;
//        String res = HttpUtil.doGet(url, setHeader);
//        System.out.println("responce:"+ res);
//        if(res != null){
//            JSONObject responce = JSONObject.fromObject(res);
//            if(responce.getString("status").equals("success")){
//                nowTime = Long.valueOf(responce.getString("data"));
//            }
//        }
//
//        String enString = String.format("%s#%s", nowTime, SRPNAME);
//        String srpToken = null;
//        try{
//            srpToken = URLEncoder.encode(AES.Encrypt(enString, skey));
//            return srpToken;
//        }catch(Exception e){
//            e.printStackTrace();
//            return null;
//        }
        return "DRyHeif0L1BMPPkYAz6%2BbOp01vvt40Mqhw6RgcWTvO8%3D%0D%0A";
    }



}
