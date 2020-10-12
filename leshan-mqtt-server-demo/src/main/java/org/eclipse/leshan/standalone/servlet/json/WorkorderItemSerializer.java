package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.WorkorderItem;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 8/7/19 3:30 PM
 * @description：workorder serializer
 */
public class WorkorderItemSerializer implements JsonSerializer<WorkorderItem> {

    @Override
    public JsonElement serialize(WorkorderItem src, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject element = new JsonObject();
        element.addProperty("filename", src.getFilename());
        element.addProperty("pkgname", src.getPkgname());
        element.addProperty("versionname", src.getVersionname());
        element.addProperty("wiid", src.getwiid());
        element.addProperty("target", src.getTarget());
        element.addProperty("address", src.getAddress());
        return element;
    }
}
