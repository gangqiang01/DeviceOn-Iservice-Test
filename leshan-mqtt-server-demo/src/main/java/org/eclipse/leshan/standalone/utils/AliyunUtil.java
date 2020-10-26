package org.eclipse.leshan.standalone.utils;

import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * @date ：Created in 8/5/20 5:00 PM
 * @description：aliyun util
 */
public class AliyunUtil {
    private static final Logger LOG = LoggerFactory.getLogger(AliyunUtil.class);
    public static String getAliyunInstanceId(){
        String url = "http://100.100.100.200/latest/dynamic/instance-identity/document";
        Map<String, String> setHeader = new HashMap<String, String>();
        setHeader.put("Content-Type", "application/json");
        String res = HttpUtil.doGet(url, setHeader);
        if(res == null){
            return null;
        }

        JSONObject jsonObject = JSONObject.fromObject(res);
        String instanceId = jsonObject.getString("instance-id");
        return instanceId;
    }

    public static String getLicInfo(){
        String licInfo = null;
        String aliyunInstanceId = AliyunUtil.getAliyunInstanceId();
        if(StringUtils.isBlank(aliyunInstanceId)){
            String name = SystemUtil.selectNetName();
            if(name == null){
                LOG.error("getNetName is null");
                return null;
            }
            licInfo = SystemUtil.getMACAddressFromSys(name);
            if(licInfo == null){
                LOG.error("licInfo is null, netname="+ name);
                return null;
            }
            licInfo = licInfo.replaceAll(":","");
        }else{
            licInfo = aliyunInstanceId;
        }
        LOG.info("getLicInfo:"+ licInfo);
        return licInfo;
    }
}

