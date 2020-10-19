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
    static public final String DEB_DEPLOY_SINGLE = "debsg";
    static public final String DEB_DEPLOY_BATCH = "debbt";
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

    static public final String INSTALL_WD_TARGET = "/40004/0/27313";
    static public final String KIOSK_WD_TARGET = "/40003/0/27204";
    static public final String  BOOTANIMATION_WD_TARGET = "/40003/0/27205";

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
    static public final String DOCKER_UPGRADE_TARGET = "/60001/0/27303";

    static public final String DEB_PKG_INSTALL_TARGET = "/60001/0/28301";
    static public final String DEB_PKG_UNINSTALL_TARGET = "/60001/0/28302";
    static public final String DEB_PKG_UPGRADE_TARGET = "/60001/0/28303";

}
