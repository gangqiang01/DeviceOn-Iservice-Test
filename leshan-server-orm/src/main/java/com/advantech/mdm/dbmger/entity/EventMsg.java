package com.advantech.mdm.dbmger.entity;

import javax.persistence.Column;
import javax.persistence.Entity;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;


@Entity
@Table(name = "aimeventmsg", schema = "public")
public class EventMsg implements java.io.Serializable {

    private long eid;
    private int type;
    private String content;
    private Long ts;
    private String deviceId;
    private String devname;
    private String pkgname;
    private String funcId;

    public EventMsg() {
    }

    private EventMsg(long eid) {
        this.eid = eid;
    }

    public EventMsg(Long eid, String devname) {
        this.eid = eid;
        this.devname = devname;
    }

    @Id
    @SequenceGenerator(name = "eventmsg_eid_seq", allocationSize = 1, initialValue = 1, sequenceName = "eventmsg_eid_seq")
    @GeneratedValue(generator = "eventmsg_eid_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "eid", unique = true, nullable = false)
    public long getEid() {
        return this.eid;
    }

    private void setEid(long eid) {
        this.eid = eid;
    }

    //0: info, 1: error, 2: warning
    @Column(name = "type")
    public int getType() {
        return this.type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getContent(){
        return this.content;
    }
    public void setContent(String content){
        this.content = content;
    }

    public Long getTs(){
        return this.ts;
    }
    public void setTs(Long ts){
        this.ts = ts;
    }

    public String getDevname(){
        return devname;
    }
    public void setDevname(String devname){
        this.devname = devname;
    }

    public String getDeviceId(){
        return deviceId;
    }
    public void setDeviceId(String deviceId){
        this.deviceId = deviceId;
    }

    public String getPkgname(){
        return pkgname;
    }
    public void setPkgname(String pkgname){
        this.pkgname = pkgname;
    }

    public String getFuncId(){
        return funcId;
    }
    public void setFuncId(String funcId){
        this.funcId = funcId;
    }

}
