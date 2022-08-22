package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.SystemConfig;
import com.advantech.mdm.dbmger.entity.User;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

/**
 * @date ：Created in 7/5/22 9:39 AM
 * @description：system config
 */
public class SystemConfigSerializer  implements JsonSerializer<SystemConfig> {
    @Override
    public JsonElement serialize(SystemConfig src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();

        element.addProperty("cemailserver", src.getCemailserver());
        element.addProperty("password", src.getPassword());
        element.addProperty("username", src.getUsername());
        element.addProperty("type", src.getType());
        element.addProperty("protocol", src.getProtocol());
        element.addProperty("id", src.getId());
        return element;
    }
}