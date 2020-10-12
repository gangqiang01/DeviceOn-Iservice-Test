package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @date ：Created in 11/27/19 4:34 PM
 * @description：deploy file status
 */
@Entity
@Table(name="aimdevice_deployfile_status",schema = "public")
public class DeviceDeployFileStatus implements Serializable {
    @Id
    @SequenceGenerator(name = "aimdevice_deployfile_status_dfid_seq", allocationSize = 1, initialValue = 1, sequenceName = "aimdevice_deployfile_status_dfid_seq")
    @GeneratedValue(generator = "aimdevice_deployfile_status_dfid_seq", strategy = GenerationType.SEQUENCE)
    @Column(unique = true, nullable = false)
    private long dfid;

    @Column(nullable = false)
    private String deviceId;
    //class func
    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String taskname;

    @Column(nullable = false)
    private String devname;

    @Column(nullable = false)
    private String filename;

    @Column(nullable = false)
    private String address;

    private String savepath;

    private int status;

    private Long ts;

    private Long tsBegin;
    private Long tsEnd;

    private int errorCode;

    private String target;

    public DeviceDeployFileStatus(){}

    public DeviceDeployFileStatus(String deviceId, String filename, String taskname){
        this.deviceId = deviceId;
        this.filename = filename;
        this.taskname = taskname;

    }

    public long getdfid(){
        return this.dfid;
    }
    private void setdfid(long aeid){
        this.dfid = aeid;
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

    public void setFilename(String filename) {
        this.filename = filename;
    }
    public String getFilename() {
        return this.filename;
    }

    public String getAddress(){
        return this.address;
    }
    public void setAddress(String address){
        this.address = address;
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

    public String getSavepath() {
        return this.savepath;
    }

    public void setSavepath(String savepath) {
        this.savepath = savepath;
    }

}

