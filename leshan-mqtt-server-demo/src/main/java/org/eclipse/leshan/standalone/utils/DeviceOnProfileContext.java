package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:27 AM
 * @description：batch install app context
 */
public class DeviceOnProfileContext implements Serializable {
    private String deviceId;
    private String target;
    private String taskName;
    private String content;
    private String profileVersion;

    private String extraInfo;
    public String getExtraInfo() {
        return this.extraInfo;
    }
    public void setExtraInfo(String extraInfo){
        this.extraInfo = extraInfo;
    }
    private String taskType;
    public String getTaskType() {
        return this.taskType;
    }
    public void setTaskType(String taskType){
        this.taskType = taskType;
    }
    private String cdnUrl;

    public String getCdnUrl() {
        return this.cdnUrl;
    }
    public void setCdnUrl(String cdnUrl){
        this.cdnUrl = cdnUrl;
    }
    public String getProfileVersion() {
        return this.profileVersion;
    }
    public void setProfileVersion(String profileVersion){
        this.profileVersion = profileVersion;
    }

    public String getDeviceId() {
        return this.deviceId;
    }
    public void setDeviceId(String deviceId){
        this.deviceId = deviceId;
    }
    public String getTarget(){
        return this.target;
    }
    public void setTarget(String target){
        this.target = target;
    }

    public String getTaskName(){
        return this.taskName;
    }
    public void setTaskName(String taskName){
        this.taskName = taskName;
    }


    public String getContent(){
        return this.content;
    }
    public void setContent(String content){
        this.content = content;
    }
    @Override
    public String toString() {
        return String
                .format("InstallApkContext [deviceId=%s, target=%s,  profileVersion=%s, taskName=%s, content=%s]",
                        this.deviceId, this.target, this.profileVersion, this.taskName, this.content);
    }
}
