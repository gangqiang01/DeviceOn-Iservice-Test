package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:27 AM
 * @description：batch install app context
 */
public class PluginsBatchScheduleContext implements Serializable {
    private String endpoint;
    private String target;
    private String taskname;
    private String parseRequestBody;
    private String version;
    //1 设置阈值　２　设置软件监控　３　控制设备　４　定时任务
    private int type;
    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
    public PluginsBatchScheduleContext( String parseRequestBody){
        this.parseRequestBody = parseRequestBody;
    }

    @Override
    public String toString() {
        return String
                .format("InstallApkContext [client=%s, target=%s, parseRequestBody=%s, taskname=%s",
                        this.endpoint, this.target, this.parseRequestBody, this.taskname);
    }

    public String getTaskname() {
        return taskname;
    }

    public void setTaskname(String taskname) {
        this.taskname = taskname;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getParseRequestBody() {
        return parseRequestBody;
    }

    public void setParseRequestBody(String parseRequestBody) {
        this.parseRequestBody = parseRequestBody;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
