package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

public class DeviceGroupSerializer implements JsonSerializer<DeviceGroup>{
    @Override
    public JsonElement serialize(DeviceGroup src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();

        element.addProperty("gid", src.getGid());
        element.addProperty("name", src.getName());
        element.addProperty("desc", src.getDescription());
        element.addProperty("type", src.getType());
        element.addProperty("total", src.getTotal());
        element.addProperty("online", src.getOnline());
        element.addProperty("ts", src.getTs());
        return element;
    }
}
