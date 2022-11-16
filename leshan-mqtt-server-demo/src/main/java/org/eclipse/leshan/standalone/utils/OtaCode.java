package org.eclipse.leshan.standalone.utils;

public class OtaCode {

    /* OTA status */
    // is running
    public static int OTA_UPDATE_STATUS_IS_RUNNING = 0;
    //  fail
    public static int OTA_UPDATE_STATUS_FAIL = 1;
    // success
    public static int OTA_UPDATE_STATUS_SUCCESS = 2;
    //waiting
    public static int OTA_UPDATE_STATUS_WAITING = 3;


    /*errorCode */
    public static int NO_ERROR = 0;
    public static  int ERROR_WIFI_NOT_AVALIBLE = 1;  // require wifi network, for OTA app.
    public static  int ERROR_CANNOT_FIND_SERVER = 2;
    public static  int ERROR_PACKAGE_VERIFY_FAILED = 3;
    public static  int ERROR_WRITE_FILE_ERROR = 4;
    public static  int ERROR_NETWORK_ERROR = 5;
    public static  int ERROR_PACKAGE_INSTALL_FAILED = 6;
    public static  int ERROR_PACKAGE_DEPLOY_TIMEOUT = 7;
    public static  int ERROR_PACKAGE_VERSION_CHECK_ERROR = 8;
    public static  int ERROR_PACKAGE_STATUS_SYNC_ERROR = 9;


    public static  int ERROR_INITIAL_PHASE = 30;// initial phase error
    public static int ERROR_APPLICATION_RUNNING = 31;//application is running
    public static int ERROR_DEVICE_OFFLINE = 32;// device is offline
    public static int ERROR_DOWNLOAD_FAILED = 33;// install app error
    public static int ERROR_REQUEST_TIMEOUT = 34;//request agent timeout
    public static int ERROR_DISCARD = 35;//web get from servlet timeout
    public static int NOT_SUPPORT = 36;//old version agent is not support
    public static int ERROR_SCHEDULETIME = 40;
    public static int ERROR_EXEC_ERROR = 41;

    //deviceon profile setting status
    public static int PROFILE_SETTING_STATUS_SUCCESS = 1;
    public static int PROFILE_SETTING_STATUS_FAIL = 0;
}