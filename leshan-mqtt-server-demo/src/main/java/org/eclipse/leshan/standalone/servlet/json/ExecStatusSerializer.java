package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.DeviceExecStatus;
import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 9/30/19 11:42 AM
 * @description：exec
 */
public class ExecStatusSerializer implements JsonSerializer<DeviceExecStatus> {
    @Override
    public JsonElement serialize(DeviceExecStatus src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();
        element.addProperty("aeid", src.getaeid());
        element.addProperty("deviceId", src.getDeviceId());

        element.addProperty("taskname", src.getTaskname());

        element.addProperty("status", src.getStatus());
        element.addProperty("ts", src.getTs());
        element.addProperty("tsEnd", src.getTsEnd());

        element.addProperty("errorcode", src.getErrorCode());
        element.addProperty("devname", src.getDevname());
        element.addProperty("value", src.getValue());
        element.addProperty("target",src.getTarget() );
        return element;
    }
}
