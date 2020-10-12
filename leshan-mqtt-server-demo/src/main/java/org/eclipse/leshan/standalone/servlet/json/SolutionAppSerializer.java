package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.SolutionApp;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 12/3/19 2:06 PM
 * @description：solution app serializer
 */
public class SolutionAppSerializer implements JsonSerializer<SolutionApp> {
    @Override
    public JsonElement serialize(SolutionApp src, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject element = new JsonObject();

        element.addProperty("name", src.getName());
        element.addProperty("appname",src.getAppname());
        element.addProperty("description", src.getDescription());
        element.addProperty("iconAddress", src.getIconAddress());
        element.addProperty("url", src.getUrl());
        element.addProperty("said", src.getSaid());
        return element;
    }
}
