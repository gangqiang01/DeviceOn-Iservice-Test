package org.eclipse.leshan.standalone.utils;

/**
 * @date ：Created in 7/19/22 9:21 AM
 * @description：notification util
 */

import java.util.ArrayList;
import java.util.List;

import com.advantech.mdm.dbmger.bean.SystemConfigBean;
import com.advantech.mdm.dbmger.entity.SystemConfig;
import com.advantech.mdm.dbmger.intf.ISystemConfigBean;
import jdk.nashorn.internal.parser.JSONParser;
import net.sf.json.JSONObject;
import org.eclipse.leshan.standalone.servlet.constant.SystemConfigType;
import org.slf4j.Logger;

public class NotificationUtil {
    private static final Logger LOG = org.slf4j.LoggerFactory.getLogger(NotificationUtil.class);
    public static boolean sendDingDingMsg(String name, String content) {
        try {
            ISystemConfigBean systemConfigBean = new SystemConfigBean();
            SystemConfig systemConfig = systemConfigBean.getSystemConfigByTypeAndUsername(SystemConfigType.DINGDING, name);
            if(systemConfig == null){
                LOG.error("Dingding config empty");
            }
//            String dingUrl = "https://oapi.dingtalk.com/robot/send?access_token=6dcfc5e062de0b451c952d20f4f87bc9488eba73778529e9f4f8a5e2ce3c8bf2";
            String dingUrl = systemConfig.getCemailserver();
            //是否通知所有人
            boolean isAtAll = true;
            //通知具体人的手机号码列表
            List mobileList = new ArrayList();
//            mobileList.add("18392113609");
            //钉钉机器人消息内容
            String keyword = systemConfig.getPassword();
            content = keyword+":"+ content;
            //组装请求内容
            JSONObject contentJson = new JSONObject();
            contentJson.put("content", content);
            JSONObject atJson = new JSONObject();
            atJson.put("isAtAll", isAtAll);
            atJson.put("atMobiles", mobileList);
            JSONObject reqJson = new JSONObject();
            reqJson.put("msgtype", "text");
            reqJson.put("text", contentJson);
            reqJson.put("at", atJson);

            //推送消息(http请求)

            String result = HttpUtil.doPost(dingUrl, reqJson);
            if(result != null){
                JSONObject json = JSONObject.fromObject(result);
                if(json.getInt("errcode") == 0){
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
