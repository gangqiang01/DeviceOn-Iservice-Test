package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:27 AM
 * @description：batch install app context
 */
public class InstallApkContext implements Serializable {
    private String endpoint;
    private String target;
    private String downloadUrl;
    private String taskName;
    private String pkgName;
    private String versionName;
    private String versionCode;
    private String profileVersion;
    private String fileName;


    public String getProfileVersion() {
        return this.profileVersion;
    }
    public void setProfileVersion(String profileVersion){
        this.profileVersion = profileVersion;
    }

    public String getFileName() {
        return this.fileName;
    }
    public void setFileName(String fileName){
        this.fileName = fileName;
    }

    public InstallApkContext( String downloadUrl){
        this.downloadUrl = downloadUrl;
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
        return pkgName;
    }
    public void setPkgName(String pkgName) {
        this.pkgName = pkgName;
    }

    public String getVersionName() {
        return versionName;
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
    @Override
    public String toString() {
        return String
                .format("InstallApkContext [endpoint=%s, target=%s, downloadUrl=%s, dpName=%s, pkgName=%s, version=%s, versioncode=%s",
                        this.endpoint, this.target, this.downloadUrl, this.taskName, this.pkgName, this.versionName, this.versionCode);
    }
}
