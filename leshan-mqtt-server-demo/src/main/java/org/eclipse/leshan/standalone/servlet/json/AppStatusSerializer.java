package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 5/28/19 4:32 PM
 * @description：serialize InstallAppStatus bean
 */
public class AppStatusSerializer implements JsonSerializer<DeviceInstallAppStatus> {
    @Override
    public JsonElement serialize(DeviceInstallAppStatus src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();
        element.addProperty("aisid", src.getaisid());
        element.addProperty("deviceId", src.getDeviceId());
        element.addProperty("filename", src.getFilename());
        element.addProperty("taskname", src.getTaskname());
        element.addProperty("pkgname", src.getPkgname());
        element.addProperty("versionname", src.getVersionname());
        element.addProperty("status", src.getStatus());
        element.addProperty("ts", src.getTs());
        element.addProperty("tsEnd", src.getTsEnd());
        element.addProperty("address", src.getAddress());
        element.addProperty("errorcode", src.getErrorCode());
        element.addProperty("devname", src.getDevname());
        element.addProperty("versioncode", src.getVersioncode());
        element.addProperty("target",src.getTarget() );
        element.addProperty("type",src.getType());
        return element;
    }
}
