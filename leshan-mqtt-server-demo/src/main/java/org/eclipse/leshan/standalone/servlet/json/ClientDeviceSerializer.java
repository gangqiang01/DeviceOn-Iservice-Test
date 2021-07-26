package org.eclipse.leshan.standalone.servlet.json;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import org.eclipse.leshan.server.client.Client;

import java.lang.reflect.Type;

public class ClientDeviceSerializer implements JsonSerializer<ClientDevice> {
    @Override
    public JsonElement serialize(ClientDevice src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject element = new JsonObject();

        element.addProperty("endpoint", src.getEndpoint());
//        element.addProperty("registrationId", src.getRegistrationId());
        element.addProperty("isonline", src.getIsOnline());
        element.add("registrationDate", context.serialize(src.getRegistrationDate()));
        //jinxin modify
        //element.addProperty("address", src.getAddress().toString() + ":" + src.getPort());
//        element.addProperty("smsNumber", src.getSmsNumber());
//        element.addProperty("lwM2MmVersion", src.getLwM2mVersion());
//        element.addProperty("lifetime", src.getLifeTimeInSec());
//        element.addProperty("bindingMode", src.getBindingMode());
//        element.add("rootPath", context.serialize(src.getRootPath()));
//        element.add("objectLinks", context.serialize(src.getObjectLinks()));
        element.add("ipaddress", context.serialize(src.getAddress()));
        element.addProperty("devName", src.getDevName());
        element.addProperty("boardName", src.getBoardName());
        element.addProperty("os", src.getOs());
        element.addProperty("softwarestatus", src.getSoftwarestatus());
        element.addProperty("hardwarestatus", src.getHardwarestatus());
        element.addProperty("isBind", src.getIsBind());
        // jinxin modify
        /*
        element.add("secure",
                context.serialize(src.getRegistrationEndpointAddress().getPort() == LeshanServerBuilder.PORT_DTLS));
        */
        return element;
    }
}
