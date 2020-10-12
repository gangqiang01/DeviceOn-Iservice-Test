package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.SolutionAppStatus;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 12/31/19 11:19 AM
 * @description：Serializer solution app status
 */
public class SolutionAppStatusSerializer implements JsonSerializer<SolutionAppStatus> {
@Override
public JsonElement serialize(SolutionAppStatus src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();
        element.addProperty("sasid", src.getsasid());
        element.addProperty("deviceId", src.getDeviceId());

        element.addProperty("taskname", src.getTaskname());

        element.addProperty("status", src.getStatus());
        element.addProperty("ts", src.getTs());
        element.addProperty("tsEnd", src.getTsEnd());

        element.addProperty("errorcode", src.getErrorCode());
        element.addProperty("devname", src.getDevname());
        element.addProperty("value", src.getValue());
        element.addProperty("target",src.getTarget() );
        element.addProperty("type", src.getType());
        element.addProperty("funcId", src.getFuncId());
        return element;
        }
}