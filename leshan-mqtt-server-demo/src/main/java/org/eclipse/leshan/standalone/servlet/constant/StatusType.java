package org.eclipse.leshan.standalone.servlet.constant;

/**
 * @date ：Created in 9/9/19 11:32 AM
 * @description：deploy constant
 */
public class StatusType {
//    install app type
    static public final String APP_INSTALL_SINGLE = "sg";
    static public final String APP_INSTALL_BATCH = "bt";
    static public final String APP_EXEC_BATCH = "appbt";
    static public final String APP_WHITELIST_BATCH="wlbt";
    static public final String FILE_DEPLOY_SINGLE = "fdsg";
    static public final String FILE_DEPLOY_BATCH = "fdbt";
    static public final String WIN_PKG_SINGLE = "winsg";
    static public final String WIN_PKG_BATCH = "winbt";
    static public final String DOCKER_DEPLOY_SINGLE = "dksg";
    static public final String DOCKER_DEPLOY_BATCH = "dkbt";
    static public final String COMPOSE_EXEC_SINGLE = "dcsg";
    static public final String SERVICE_EXEC_SINGLE = "svsg";
    static public final String CONTAINER_EXEC_SINGLE = "ctsg";
    static public final String IMAGE_EXEC_SINGLE = "imsg";
    static public final String COMPOSE_EXEC_BATCH = "dcbt";
    static public final String CONTAINER_EXEC_BATCH = "ctbt";
    static public final String IMAGE_EXEC_BATCH = "imbt";
    static public final String DEB_DEPLOY_SINGLE = "debsg";
    static public final String DEB_DEPLOY_BATCH = "debbt";
    static public final String SYSTEM_SETUP_BATCH = "ssb";
    static public final String SOFTWARE_MONITOR_BATCH = "smb";
    static public final String RULE_MONITOR_BATCH = "rmb";
    static public final String PERIPHERAL_MONITOR_BATCH = "pmb";

    static public final String CDS_APP_SINGLE = "cdssg";
    static public final String CDS_APP_BATCH = "cdsbt";
    //plugin function
    static public final String SETTHRESHOLD = "Set Threshold";
    static public final String SETAPPMONITOR = "Set APP Monitor";
    static public final String SETPROCESSMONITOR = "Set Process Monitor";
    static public final String SETDOCKERMONITOR = "Set Docker Monitor";

    static public final String DEVICE_STATUS_SLEEP = "sleep";
    static public final String DEVICE_STATUS_AWAKEN = "awaken";
//  deploy status
    final int UPDATE_STAUTS_IDLE = 0;
    final int UPDATE_STAUTS_FAIL = 1;
    final int UPDATE_STAUTS_SUCESS = 2;
    //status target
    static public final String APP_INSTALL_TARGET = "/40004/0/27308";
    static public final String APP_ADD_WL_TARGET = "/40004/0/27311";
    static public final String APP_REMOVE_WL_TARGET = "/40004/0/27312";
    static public final String APP_SETKIOSK_TARGET = "/40004/0/27314";
    static public final String APP_CANCELKIOSK_TARGET = "/40004/0/27315";

    static public final String APP_UNINSTALL_TARGET = "/40004/0/27305";
    static public final String APP_START_TARGET = "/40004/0/27306";
    static public final String APP_STOP_TARGET = "/40004/0/27309";
    static public final String APP_ENABLE_TARGET = "/40004/0/27302";
    static public final String APP_DISABLE_TARGET = "/40004/0/27303";

    static public final String BSP_UPDATE_TARGET = "/5/1/2";
    //workorder
    static public final String INSTALL_WD_TARGET = "/40004/0/27313";
    static public final String KIOSK_WD_TARGET = "/40003/0/27204";
    static public final String  BOOTANIMATION_WD_TARGET = "/40003/0/27205";

    static public final String DOCKERCOMPOSE_WD_TARGET = "/70001/0/27300";
    static public final String LINUXPKG_WD_TARGET = "/70001/0/27301";
    static public final String DOCKERSWARM_WD_TARGET = "/70001/0/27302";

    static public final String WEXE_WD_TARGET = "/70001/0/28300";
    static public final String WZIP_WD_TARGET = "/70001/0/28301";

    static public final String FILE_DEPLOY_TARGET = "/40003/0/27206";

    static public final String EXTEND_GET_TARGET = "/40007/0/27600";
    static public final String EXTEND_PUT_TARGET = "/40007/0/27601";

    static public final String WIN_INSTALL_TARGET = "/50001/0/27301";
    static public final String WIN_UNINSTALL_TARGET = "/50001/0/27302";
    static public final String WIN_UPGRADE_TARGET = "/50001/0/27303";

    static public final String WZIP_INSTALL_TARGET = "/50001/0/28301";
    static public final String WZIP_UNINSTALL_TARGET = "/50001/0/28302";
    static public final String WZIP_UPGRADE_TARGET = "/50001/0/28303";

    static public final String DOCKER_INSTALL_TARGET = "/60001/0/27301";
    static public final String DOCKER_UNINSTALL_TARGET = "/60001/0/27302";
    static public final String SWARM_INSTALL_TARGET = "/60001/0/27401";
    static public final String SWARM_UNINSTALL_TARGET = "/60001/0/27402";

    static public final String DEB_PKG_INSTALL_TARGET = "/60001/0/28301";
    static public final String DEB_PKG_UNINSTALL_TARGET = "/60001/0/28302";
    static public final String DEB_PKG_UPGRADE_TARGET = "/60001/0/28303";

    static public final String COMPOSE_STOP_TARGET ="/60002/0/1017";
    static public final String COMPOSE_START_TARGET = "/60002/0/1018";
    static public final String COMPOSE_RESTART_TARGET ="/60002/0/1019";


    static public final String CONTAINER_START_TARGET = "/60002/0/1009";
    static public final String CONTAINER_STOP_TARGET = "/60002/0/1010";
    static public final String CONTAINER_RESTART_TARGET = "/60002/0/1011";
    static public final String CONTAINER_KILL_TARGET = "/60002/0/1012";
    static public final String CONTAINER_PAUSE_TARGET = "/60002/0/1013";
    static public final String CONTAINER_RESUME_TARGET = "/60002/0/1014";
    static public final String CONTAINER_REMOVE_TARGET = "/60002/0/1015";
    static public final String IMAGE_REMOVE_TARGET = "/60002/0/1016";
    static public final String IMAGE_FREMOVE_TARGET = "/60002/0/1021";

    static public final String SERVICE_REMOVE_TARGET = "/60002/0/1032";
    static public final String SWARM_STOP_TARGET = "/60002/0/1036";
    static public final String SWARM_START_TARGET = "/60002/0/1037";
    static public final String SWARM_RESTART_TARGET = "/60002/0/1038";
    static public final String SWARM_CONTENT_TARGET = "/60002/0/1035";

    static public final String CDS_START_APP =  "/80001/0/1003";
    static public final String CDS_STOP_APP =  "/80001/0/1004";
    static public final String CDS_WARM_APP =  "/80001/0/1005";
    static public final String CDS_COLD_APP =  "/80001/0/1006";
    static public final String CDS_ORIGIN_APP =  "/80001/0/1007";
    static public final String CDS_DEPLOY_APP = "/80001/0/1008";
    static public final String CDS_RELOAD_APP = "/80001/0/1009";
    static public final String CDS_SECRET_APP =  "/80001/0/1010";
    static public final String CDS_STARTPLC_APP = "/80001/0/1011";
    static public final String CDS_STOPPLC_APP = "/80001/0/1012";
    static public final String CDS_PLCSTATUS_APP = "/80001/0/1013";

    static public final String FORCE_OFFLINE_AGENT = "/40001/0/27013";
    //The client does not send messages to server
    static public final String SLEEP_DEVICE_TARGET = "/40001/0/27020";
    static public final String AWAKEN_DEVICE_TARGET = "/40001/0/27021";

//    deviceon target
    static public final String DEVICEON_SYSTEMSETTING = "/5/1/20";
    static public final String CANCEL_DEVICEON_SYSTEMSETTING = "/5/1/21";
     static public final String START_MDNS = "/40001/0/27028";
     static public final String STOP_MDNS = "/40001/0/27029";


    static public final String DEVICEON_SET_DETECT_PORT = "/40001/0/27027";


    static public final int NO_ERROR = 0;
    ////deviceon api return error code
    static public final int VNC_PWD_ERROR_CODE = 1001;
//    2001：指定文件夹不存在
//    2002：文件夹中未找到指定文件
//    2003：其他错误
}

