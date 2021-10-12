package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.User;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

public class ConfigSerializer implements JsonSerializer<User> {
    @Override
    public JsonElement serialize(User src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();

        element.addProperty("name", src.getName());
        element.addProperty("repoip", src.getRepoIp());
        element.addProperty("serverIp", src.getServerIp());
        element.addProperty("isSep", src.getIsSep());
        element.addProperty("vncip", src.getVncIp());
        element.addProperty("vncport", src.getVncPort());
        element.addProperty("menu", src.getMenu());
        element.addProperty("managerInt",src.getIsShow());
        element.addProperty("productname", src.getProductname());
        return element;
    }
}