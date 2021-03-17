package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:57 AM
 * @description：save install apk status
 */

@Entity
@Table(name="aimdevice_install_status",schema = "public")
public class DeviceInstallAppStatus implements Serializable {
    @Id
    @SequenceGenerator(name = "aimdevice_install_status_aisid_seq", allocationSize = 1, initialValue = 1, sequenceName = "aimdevice_install_status_aisid_seq")
    @GeneratedValue(generator = "aimdevice_install_status_aisid_seq", strategy = GenerationType.SEQUENCE)
    @Column(unique = true, nullable = false)
    private long aisid;

    @Column(nullable = false)
    private String deviceId;
    //class func
    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String taskname;

    @Column(nullable = false)
    private String devname;

    private String filename;

    @Column(nullable = false)
    private String pkgname;

    private String versionname;

    private String versioncode;

    @Column(length = 2048)
    private String address;

    private int status;

    private Long ts;

    private Long tsBegin;
    private Long tsEnd;
    
    private int errorCode;

    private String target;

    public DeviceInstallAppStatus(){}
    public DeviceInstallAppStatus(String deviceId, String filename, String pkgname){
        this.deviceId = deviceId;
        this.filename = filename;
        this.pkgname = pkgname;
    }
    public DeviceInstallAppStatus(String deviceId, String filename, String pkgname, String versionname){
        this.deviceId = deviceId;
        this.filename = filename;
        this.pkgname = pkgname;
        this.versionname = versionname;
    }

    public long getaisid(){
        return this.aisid;
    }
    private void setaisid(long aisid){
        this.aisid = aisid;
    }

    public String getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDevname() {
        return this.devname;
    }

    public void setDevname(String devname) {
        this.devname = devname;
    }

    public String getTaskname(){
        return this.taskname;
    }
    public void setTaskname(String taskname){
        this.taskname = taskname;
    }
    public String getFilename(){
        return this.filename;
    }
    public void setFilename(String filename){
        this.filename = filename;
    }

    public String getPkgname(){
        return this.pkgname;
    }
    public void setPkgname(String pkgname){
        this.pkgname = pkgname;
    }


    public String getVersionname(){
        return this.versionname;
    }
    public void setVersionname(String versionname){
        this.versionname = versionname;
    }

    public String getVersioncode(){
        return this.versioncode;
    }
    public void setVersioncode(String versioncode){
        this.versioncode = versioncode;
    }

    public int getStatus() {
        return this.status;
    }
    public void setStatus(int status) {
        this.status = status;
    }

    public Long getTs(){
        return this.ts;
    }
    public void setTs(long ts){
        this.ts = ts;
    }

    public Long getTsBegin() {
        return this.tsBegin;
    }

    public void setTsBegin(Long tsBegin) {
        this.tsBegin = tsBegin;
    }

    public Long getTsEnd(){
        return this.tsEnd;
    }
    public void setTsEnd(long tsEnd){
        this.tsEnd = tsEnd;
    }


    public String getAddress(){
        return this.address;
    }
    public void setAddress(String address){
        this.address = address;
    }

    public String getType(){
        return this.type;
    }
    public void setType(String type){
        this.type = type;
    }


    public int getErrorCode() {
        return this.errorCode;
    }

    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }

    public String getTarget() {
        return this.target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

}
