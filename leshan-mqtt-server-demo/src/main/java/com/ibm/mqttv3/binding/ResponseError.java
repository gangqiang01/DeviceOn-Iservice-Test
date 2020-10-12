package com.ibm.mqttv3.binding;

import org.eclipse.leshan.*;
import net.sf.json.JSONObject;
/**
 * Created by root on 12/26/18.
 */
public class ResponseError {

    // server directly responses.
    public static String genResponseError(String errmsg){
        JSONObject repResult = new JSONObject();
        repResult.put("status", org.eclipse.leshan.ResponseCode.SERVER_ERROR.toString());
        repResult.put("errmsg", errmsg);
        return repResult.toString();
    }
    public static String genCommlogError(String endpoint, String errmsg){
        JSONObject repResult = new JSONObject();
        repResult.put("ep", endpoint);
        repResult.put("status", org.eclipse.leshan.ResponseCode.SERVER_ERROR.toString());
        repResult.put("errmsg", errmsg);
        return repResult.toString();
    }
}
