package org.eclipse.leshan.standalone.utils;

import java.util.UUID;

public class UUIDUtil {
    static public String getUUID(){
        return  UUID.randomUUID().toString().replace("-", "");
    }

}
