package org.eclipse.leshan.standalone.utils;

import leshan.server.mqtt.impl.ClientRegistryAdvImpl;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;


/**
 * @date ：Created in 10/30/19 9:05 AM
 * @description：verity wispaas license
 */
public class VerifyWpLicense implements Serializable {
    private static final Logger LOG = LoggerFactory.getLogger(VerifyWpLicense.class);
    public static final String PARTNUMBER = "32WPEDGEADDM01";
    private String macAddress;
    private int maxAgent;
    private String licenseKey;
    private String authCode;
    private static VerifyWpLicense instance;


    public VerifyWpLicense(String licenseKey, String authCode){
        this.licenseKey = licenseKey;
        this.authCode = authCode;
    }

    public static synchronized VerifyWpLicense getInstance(String licenseKey, String authCode){
        if(instance == null) {
            instance = new VerifyWpLicense(licenseKey, authCode);
        }
        return instance;
    }


    public Boolean verify(){
        String name = SystemUtil.selectNetName();
        if(name == null){
            LOG.error("getNetName is null");
        }
        macAddress = SystemUtil.getMACAddressFromSys(name);
        if(macAddress == null){
            LOG.error("macAddress is null, netname="+ name);
        }
        macAddress = macAddress.replaceAll(":","");
 
        String[] authCodeArray = StringUtils.split(this.authCode, "-");
        if(authCodeArray.length != 3){
            LOG.error("authCodeArray length is not 3");
            return false;
        }
        //解析设备的最大连接数
        maxAgent = ThirtySixToTenUtil.ThirtysixToDeciaml(authCodeArray[2].toUpperCase());

        LOG.info("macAddress="+macAddress+",maxAgent="+maxAgent+",licensekey="+this.licenseKey+",partnumber="+PARTNUMBER);

        String verifydata = String.format("%s+%s+%s+%s" ,PARTNUMBER, macAddress, maxAgent, this.licenseKey);
        String md5VerifyData = DigestUtils.md5Hex(verifydata);
        LOG.info("verifyData="+verifydata);
        LOG.info("md5Data="+md5VerifyData);

        //取出authcode第一部分的值
        String authCode1 = authCodeArray[0].substring(0, authCodeArray[0].length()-1);
        //解析出authcode第一部分值的位置
        int authCode1In = Integer.valueOf(authCodeArray[0].substring(authCodeArray[0].length()-1), 16);
        //取出authcode第二部分的值
        String authCode2 = authCodeArray[1].substring(0, authCodeArray[1].length()-2);
        //解析出authcode第二部分值的位置
        int authCode2In = Integer.valueOf(authCodeArray[1].substring(authCodeArray[1].length()-1), 16);

        if(md5VerifyData != null){
            String result1 = md5VerifyData.substring(authCode1In, authCode1In+authCode1.length());
            String result2 =  md5VerifyData.substring(authCode2In, authCode2In+authCode2.length());

            if(authCode1.equalsIgnoreCase(result1) && authCode2.equalsIgnoreCase(result2)){
                LOG.info("verify authcode success; maxAgent:"+maxAgent);
                ClientRegistryAdvImpl.setMaxAgent(maxAgent);
                return true;
            }else{
                LOG.info("verify authcode fail");
            }
        }
        return false;
    }

    private int trans2int(char c)
    {
        int num = 0;
        switch (c)
        {
            case 'A' :  num = 10; break;

            case 'B' :  num = 11;break;
            case 'C' :  num = 12;break;
            case 'D' :  num = 13;break;
            case 'E' :  num = 14;break;
            case 'F' :  num = 15;break;
            default :    num =  c-'0';
        }
        return num;
    }



    @Override
    public String toString() {
        return String.format("[VerifyWpLicense]parnumber=%s;macAddress=%s;maxAgent=%s;licenseKey=%s;authCode=%s" ,
                PARTNUMBER, macAddress, maxAgent, this.licenseKey, this.authCode);
    }
}
