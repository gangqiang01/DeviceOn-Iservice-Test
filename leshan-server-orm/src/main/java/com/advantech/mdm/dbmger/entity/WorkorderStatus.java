package com.advantech.mdm.dbmger.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "aimworkorder_status", schema = "public")
public class WorkorderStatus implements java.io.Serializable {
    @Id
    @SequenceGenerator(name = "workorder_status_wsid_seq", allocationSize = 1, initialValue = 1, sequenceName = "workorder_status_wsid_seq")
    @GeneratedValue(generator = "workorder_status_wsid_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "wsid", unique = true, nullable = false)
    private long wsid;

    @Column(nullable = false)
    private String deviceId;

    @Column(nullable = false)
    private String devname;

    private String taskname;

    @Column(nullable = false)
    private String filename;

    @Column(length = 1024*5)
    private String pkgname;

    private String versionname;

    private String versioncode;

    @Column(nullable = false)
    private String target;

    @Column(nullable = false)
    private String address;
    //schedume time
    private String stime;

    private int status;

    private Long ts;
    private Long tsBegin;
    private Long tsEnd;

    private int errorCode;

    private int dpCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wid")
    private Workorder workorder;


    public WorkorderStatus() {
    }

    private WorkorderStatus(long wsid) {
        this.wsid = wsid;
    }

    public WorkorderStatus(String taskname) {
        this.taskname = taskname;
    }
    public WorkorderStatus(String taskname, String address, String pkgname, String filename, String versionname) {
        this.address = address;
        this.taskname = taskname;
        this.pkgname = pkgname;
        this.filename = filename;
        this.versionname = versionname;
    }

    public WorkorderStatus(String taskname, String address, String pkgname, String versionname) {
        this.address = address;
        this.taskname = taskname;
        this.pkgname = pkgname;
        this.versionname = versionname;
    }


    public long getWsid() {
        return this.wsid;
    }

    private void setWsid(long wsid) {
        this.wsid = wsid;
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


    public String getTaskname() {
        return this.taskname;
    }

    public void setTaskname(String taskname) {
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

    public String getTarget(){
        return this.target;
    }
    public void setTarget(String target){
        this.target = target;
    }

    public String getAddress(){
        return this.address;
    }
    public void setAddress(String address){
        this.address = address;
    }

    public long getTs(){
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

    public long getTsEnd(){
        return this.tsEnd;
    }
    public void setTsEnd(long tsEnd){
        this.tsEnd = tsEnd;
    }

    public int getStatus() {
        return this.status;
    }
    public void setStatus(int status) {
        this.status = status;
    }

    public Workorder getWorkorder(){
        return this.workorder;
    }
    public void setWorkorder(Workorder workorder){
        this.workorder = workorder;
    }

    public int getErrorCode() {
        return errorCode;
    }
    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }

    public int getDpCount(){
        return this.dpCount;
    }
    public void setDpCount(int dpCount){
        this.dpCount = dpCount;
    }

    public String getStime(){
        return this.stime;
    }
    public void setStime(String stime){
        this.stime = stime;
    }

}
