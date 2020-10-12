package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:57 AM
 * @description：save install apk status
 */

@Entity
@Table(name="aimdevice_extend_status",schema = "public")
public class SolutionAppStatus implements Serializable {
    @Id
    @SequenceGenerator(name = "aimdevice_extend_status_sasid_seq", allocationSize = 1, initialValue = 1, sequenceName = "aimdevice_extend_status_sasid_seq")
    @GeneratedValue(generator = "aimdevice_extend_status_sasid_seq", strategy = GenerationType.SEQUENCE)
    @Column(unique = true, nullable = false)
    private long sasid;

    @Column(nullable = false)
    private String deviceId;

    //solution app pkgname
    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String funcId;

    @Column(nullable = false)
    private String taskname;

    @Column(nullable = false)
    private String devname;

    @Column(nullable = false)
    private String value;

    private int status;

    private Long ts;

    private Long tsBegin;
    private Long tsEnd;

    private int errorCode;

    private String target;

    public SolutionAppStatus(){}
    public SolutionAppStatus(String deviceId, String value, String taskname){
        this.deviceId = deviceId;
        this.value = value;
        this.taskname = taskname;

    }

    public long getsasid(){
        return this.sasid;
    }
    private void setsasid(long sasid){
        this.sasid = sasid;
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

    public void setValue(String value) {
        this.value = value;
    }
    public String getValue() {
        return this.value;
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

    public String getFuncId(){
        return this.funcId;
    }
    public void setFuncId(String funcId){
        this.funcId = funcId;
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
