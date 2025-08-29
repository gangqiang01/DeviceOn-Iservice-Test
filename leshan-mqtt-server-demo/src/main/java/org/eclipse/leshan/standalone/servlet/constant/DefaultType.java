package org.eclipse.leshan.standalone.servlet.constant;

public class DefaultType {
    static public final String USERNAME = "admin";
    static public final String PASSWORD = "admin";
    static public final String GROUP_NAME = "default";
    static public final String GROUP_TYPE_MIX = "mix";

    static public final String ROLE_NAME = "admin";

    //1 Device Manager,2 Device Remote Control,3 Ota Deployment,4 Data Acquisition And Monitoring,
    // 5 Server System Configuration,6 codesysManager,7 User Management,8 Role Management,9 Screen Manager 10: repo manager 11:alarm manager 12: schedule task
    static public final String[] All_PERMISSION_ROLE = new String[]{
            "1","2","3","4","5","6","7","8","9", "10", "11", "12"
    };

    //env export server port and repo port
    static public final String SERVER_EXPORT_PORT = "SERVER_EXPORT_PORT";
    static public final String REPO_EXPORT_PORT = "REPO_EXPORT_PORT";

    //IBMC tag
    static public final String IBMC_DEFAULT_TAG = "IBMC";

    //mqtt info
    static public final String MQTT_INNER_SERVER_HOST = "m2m_mosquitto";
    static public final int MQTT_INNER_SERVER_PORT = 1883;

    //repo info
    static public final String REPO_INNER_SERVER_HOST= "127.0.0.1";
    static public final String REPO_INNER_SERVER_PORT = "30001";

    //novnc host
    static public final String NOVNC_INNER_SERVER_HOST = "apphub-nat";
}
