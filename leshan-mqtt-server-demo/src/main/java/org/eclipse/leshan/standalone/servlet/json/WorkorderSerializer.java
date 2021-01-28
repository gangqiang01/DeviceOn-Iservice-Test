package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.Workorder;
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
public class WorkorderSerializer implements JsonSerializer<Workorder> {

    @Override
    public JsonElement serialize(Workorder src, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject element = new JsonObject();

        element.addProperty("name", src.getName());
        element.addProperty("description", src.getDescription());
        element.addProperty("ts", src.getTs());
        element.addProperty("wid", src.getWid());
        element.addProperty("wdtype", src.getType());
        return element;
    }
}
