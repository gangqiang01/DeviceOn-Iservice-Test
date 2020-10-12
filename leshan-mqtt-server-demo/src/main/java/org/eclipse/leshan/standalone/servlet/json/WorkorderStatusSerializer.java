package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.WorkorderStatus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 8/7/19 3:30 PM
 * @description：workorder serializer
 */
public class WorkorderStatusSerializer implements JsonSerializer<WorkorderStatus> {

    @Override
    public JsonElement serialize(WorkorderStatus src, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject element = new JsonObject();

        element.addProperty("taskname", src.getTaskname());
        element.addProperty("pkgname", src.getPkgname());
        element.addProperty("filename", src.getFilename());
        element.addProperty("versionname", src.getVersionname());
        element.addProperty("tsEnd", src.getTsEnd());
        element.addProperty("errorCode", src.getErrorCode());
        element.addProperty("target", src.getTarget());
        element.addProperty("deviceId", src.getDeviceId());
        element.addProperty("ts", src.getTs());
        element.addProperty("wsid", src.getWsid());
        element.addProperty("status", src.getStatus());
        element.addProperty("devname", src.getDevname());
        return element;
    }
}
