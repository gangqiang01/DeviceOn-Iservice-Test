package org.eclipse.leshan.standalone.utils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Created by root on 19-8-19.
 */
public class AutoReportRegistry {
    private final List<AutoReportListener> listeners = new CopyOnWriteArrayList<>();

    public void reportData(String endpoint, String devname, String appName, String funcId, String content, int type){
        for (AutoReportListener l : listeners) {
            l.newValue(endpoint, devname, appName, funcId, content, type);
        }
    }

    public void addListener(AutoReportListener listener) {
        listeners.add(listener);
    }

    public void removeListener(AutoReportListener listener) {
        listeners.remove(listener);
    }
}
