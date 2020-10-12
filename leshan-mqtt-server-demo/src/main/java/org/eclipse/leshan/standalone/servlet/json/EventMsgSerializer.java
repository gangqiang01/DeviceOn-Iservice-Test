package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.DeviceExecStatus;
import com.advantech.mdm.dbmger.entity.EventMsg;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 1/16/20 10:07 AM
 * @description：serializer data of return api
 */
public class EventMsgSerializer implements JsonSerializer<EventMsg> {
    @Override
    public JsonElement serialize(EventMsg src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();
        element.addProperty("eid", src.getEid());
        element.addProperty("devname", src.getDevname());

        element.addProperty("deviceid", src.getDeviceId());
        element.addProperty("ts", src.getTs());
        element.addProperty("type", src.getType());
        element.addProperty("pkgname", src.getPkgname());
        element.addProperty("funcId",src.getFuncId());
        element.addProperty("content",src.getContent());
        return element;
    }
}
