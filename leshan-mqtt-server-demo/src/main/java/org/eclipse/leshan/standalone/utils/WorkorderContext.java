package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * @date ：Created in 8/15/19 3:25 PM
 * @description：workorderContext
 */
public class WorkorderContext implements Serializable {
    private String endpoint;
    private String target;
    private String downloadUrl;
    private String taskName;
    private String pkgName;
    private String versionName;
    private String versionCode;
    private String fileName;
    private String scheduleTime;
    private ArrayList<WorkorderContext> wdContextList = new ArrayList<WorkorderContext>();

    public WorkorderContext( String downloadUrl){
        this.downloadUrl = downloadUrl;
    }

    public void add(WorkorderContext workorderContext){
            wdContextList.add(workorderContext);
    }

    public ArrayList<WorkorderContext> getWdContextList(){
        return wdContextList;
    }

    public String getEndpoint() {
        return this.endpoint;
    }
    public void setEndpoint(String endpoint){
        this.endpoint = endpoint;
    }
    public String getTarget(){
        return this.target;
    }
    public void setTarget(String target){
        this.target = target;
    }

    public String getDownloadUrl(){
        return this.downloadUrl;
    }
    public void setDownloadUrl(String downloadUrl){
        this.downloadUrl = downloadUrl;
    }

    public String getTaskName(){
        return this.taskName;
    }
    public void setTaskName(String taskName){
        this.taskName = taskName;
    }

    public String getPkgName() {
        return this.pkgName;
    }
    public void setPkgName(String pkgName) {
        this.pkgName = pkgName;
    }

    public String getVersionName() {
        return this.versionName;
    }
    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }
    public String getVersionCode() {
        return versionCode;
    }
    public void setVersionCode(String versionCode) {
        this.versionCode = versionCode;
    }

    public String getFileName(){
        return this.fileName;
    }
    public void setFileName(String fileName){
        this.fileName = fileName;
    }

    public String getScheduleTime(){
        return this.scheduleTime;
    }
    public void setScheduleTime(String scheduleTime){
        this.scheduleTime = scheduleTime;
    }
    @Override
    public String toString() {
        return String
                .format("InstallApkContext [endpoint=%s, target=%s, downloadUrl=%s, dpName=%s, pkgName=%s, version=%s, fileName=%s, schedule=%s, versioncode=%s",
                        this.endpoint, this.target, this.downloadUrl, this.taskName, this.pkgName, this.versionName, this.fileName, this.scheduleTime, this.versionCode);
    }
}
