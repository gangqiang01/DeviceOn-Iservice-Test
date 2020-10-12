package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.DeviceDeployFileStatus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 11/27/19 5:49 PM
 * @description：deploy file status serializer
 */
public class DeployFileStatusSerializer implements JsonSerializer<DeviceDeployFileStatus> {
    @Override
    public JsonElement serialize(DeviceDeployFileStatus src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();
        element.addProperty("dfid", src.getdfid());
        element.addProperty("deviceId", src.getDeviceId());

        element.addProperty("taskname", src.getTaskname());

        element.addProperty("status", src.getStatus());
        element.addProperty("ts", src.getTs());
        element.addProperty("tsEnd", src.getTsEnd());
        element.addProperty("savepath", src.getSavepath());
        element.addProperty("errorcode", src.getErrorCode());
        element.addProperty("devname", src.getDevname());
        element.addProperty("address", src.getAddress());
        element.addProperty("filename",src.getFilename());
        element.addProperty("target",src.getTarget() );
        return element;
    }
}
