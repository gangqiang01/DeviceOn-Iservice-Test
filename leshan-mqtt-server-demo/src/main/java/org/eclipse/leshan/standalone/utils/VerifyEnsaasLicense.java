package org.eclipse.leshan.standalone.utils;

import com.ibm.mqttv3.binding.ResponseError;
import leshan.server.mqtt.impl.ClientRegistryAdvImpl;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.codec.digest.Md5Crypt;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @date ：Created in 4/26/21 10:36 AM
 * @description：verify ensaas license
 */
public class VerifyEnsaasLicense {
    private String bascpartnumber = "980GWPAHO02";
    private String addpartnumber = "980GWPAHO03";
    private String appname = "AppHub";
    private String licenseID = "";
    //docker-compsoe container name
    private String licenseUrl = "http://127.0.0.1:8081";
    private static VerifyEnsaasLicense instance;
    private static final Logger LOG = LoggerFactory.getLogger(VerifyEnsaasLicense.class);
    private final String ACTIVEINFO = "NvrfcprMnn7rJEemIEfgAZTqKFrvhqVjIsJSvrqlu5g=";
    public static int level = 0;



    public VerifyEnsaasLicense(){
        String mac = SystemUtil.getMac();
        //licenseID=cluster+workspaceid+namespace  上架未指定cluster和namespace则为空
        //workspaceid为下面方法生成的,  需要填写到catalog上进行license激活
        if(mac != null){
            licenseID = DigestUtils.md5Hex(mac);
        }
    }

    public String getLicenseID() {
        return this.licenseID;
    }

    public static synchronized VerifyEnsaasLicense getInstance(){
        if(instance == null) {
            instance = new VerifyEnsaasLicense();
        }
        return instance;
    }


    public boolean verifyWithActiveInfo(){
        String licenseInfo = getLicenseInfoByAppName();
        System.out.println("licenseInfo:"+licenseInfo);
        if(StringUtils.isBlank(licenseInfo)){
            LOG.error("get licenseinfo error");
            return false;
        }
        try{
            JSONObject licenseInfoJson = JSONObject.fromObject(licenseInfo);
            JSONArray licenseInfoArray =  licenseInfoJson.getJSONArray("resources");
            int maxCount = 0;
            for(int i=0; i<licenseInfoArray.size(); i++){
                JSONObject licenseObj = JSONObject.fromObject(licenseInfoArray.get(i).toString());
                String pn  = licenseObj.getString("pn");
                String count = licenseObj.getString("number");
                String authcode = licenseObj.getString("authCode");
                String expireTimestamp = licenseObj.getString("expireTimestamp");

                if(verifyPnWithActiveInfo(pn, authcode, ACTIVEINFO, count, expireTimestamp)){
                    maxCount+=Integer.valueOf(count);
                    level = 1;
                }
            }
            if(maxCount != 0){
                ClientRegistryAdvImpl.setMaxAgent(maxCount*50);
            }


        }catch (Exception e){
            e.printStackTrace();
        }

        return false;
    }

    private boolean verifyPnWithActiveInfo(
            String pn,
            String authCode,
            String activeInfo,
            String number,
            String expireTimestamp
    ){
        String[] authCodeArray = authCode.split("-");
        if(authCodeArray.length != 4){
            LOG.error("authCodeArray length is not 4");
            return false;
        }

        String str1 = String.format("%s+%s+%s" ,pn, number, activeInfo);
        String str1Md5 = DigestUtils.md5Hex(str1);
        String randNum1 = authCodeArray[0].substring(3, 4);
        String p1 = str1Md5.substring(Integer.valueOf(randNum1), Integer.valueOf(randNum1)+3);
        p1 = String.format("%s%s",p1, randNum1);

        String randNum2 = authCodeArray[1].substring(2, 3);
        String p2 = str1Md5.substring(Integer.valueOf(randNum2), Integer.valueOf(randNum2)+2);
        p2 = String.format("%s%s%s",p2, randNum2, (str1Md5.length()-Integer.valueOf(randNum2))%10);


        String str2 = String.format("%s+%s+%s" ,licenseID, expireTimestamp, activeInfo);
        String str2Md5 = DigestUtils.md5Hex(str2);
        String randNum3 = authCodeArray[2].substring(3, 4);
        String p3 = str2Md5.substring(Integer.valueOf(randNum3), Integer.valueOf(randNum3)+3);
        p3 = String.format("%s%s",p3, randNum3);

        String randNum4 = authCodeArray[3].substring(2, 3);
        String p4 = str2Md5.substring(Integer.valueOf(randNum4), Integer.valueOf(randNum4)+2);
        p4 = String.format("%s%s%s",p4, randNum4, (str2Md5.length()-Integer.valueOf(randNum4))%10);

        String authcode1 = String.format("%s-%s-%s-%s", p1, p2, p3, p4);
        if(authcode1.equals(authCode)){
            return true;
        }else{
            System.out.println("authcode:"+authCode+"##create authcode:"+authcode1);
            return false;
        }
    }

    public void timerVerifyLicense(){
        try{
            new Thread(){
                @Override
                public void run() {
                    while(true){
                        verifyWithActiveInfo();
                        long PERIOD_DAY = 60*60*1000;
                        try{
                            sleep(PERIOD_DAY);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                }

            }.start();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private String getLicenseInfoByAppName(){
        try {
            String urlPatch = licenseUrl + "/v1/api/ensaasService/"+ appname +"/licenseId/"+ licenseID;
            System.out.println("licenseInfourl="+urlPatch);
            Map<String, String> setHeader = new HashMap<String, String>();
            return HttpUtil.doGet(urlPatch, setHeader);
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
}
