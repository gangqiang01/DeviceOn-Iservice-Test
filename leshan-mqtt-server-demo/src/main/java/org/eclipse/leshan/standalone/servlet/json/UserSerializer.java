package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.User;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;

public class UserSerializer implements JsonSerializer<User> {
    @Override
    public JsonElement serialize(User src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();

        element.addProperty("name", src.getName());
//        element.addProperty("passwd", src.getPasswd());
        element.addProperty("ts", src.getTs());
        element.addProperty("role", src.getRole());
        element.addProperty("menu", src.getMenu());
        element.addProperty("email", src.getEmail());
        return element;
    }
}
