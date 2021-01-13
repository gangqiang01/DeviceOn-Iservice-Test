package org.eclipse.leshan.standalone.utils;

/**
 * Created by root on 19-8-19.
 */
public interface AutoReportListener {
    void newValue(String endpoint, String devname, String res, String id, String value, int type);
}
