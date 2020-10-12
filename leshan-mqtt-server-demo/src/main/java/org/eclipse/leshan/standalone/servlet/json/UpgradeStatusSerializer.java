package org.eclipse.leshan.standalone.servlet.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.advantech.mdm.dbmger.entity.DeviceUpgradeStatus;
import java.lang.reflect.Type;


/**
 * Created by root on 12/19/18.
 */
public class UpgradeStatusSerializer implements JsonSerializer<DeviceUpgradeStatus> {
    @Override
    public JsonElement serialize(DeviceUpgradeStatus src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();

        element.addProperty("deviceId", src.getDeviceId());
        element.addProperty("dusid", src.getDusid());
        element.addProperty("deployname", src.getDeployName());
        element.addProperty("pkgname", src.getPkgName());
        element.addProperty("type", src.getPkgType());
        element.addProperty("version", src.getVersion());
        element.addProperty("os", src.getOs());
        element.addProperty("arch", src.getArch());
        element.addProperty("extversion", src.getExtVersion());
        element.addProperty("status", src.getStatus());
        element.addProperty("comment", src.getComment());
        element.addProperty("updstatus", src.getUpdstatus());
        element.addProperty("errorcode", src.getErrorCode());
        element.addProperty("ts", src.getTs());
        element.addProperty("tsEnd", src.getTsEnd());
        element.addProperty("address", src.getAddress());
        element.addProperty("devname", src.getDevname());
        element.addProperty("boardname", src.getBoardname());
        return element;
    }
}
