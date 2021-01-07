package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.security.PrivateKey;

/**
 * @date ：Created in 5/28/19 10:57 AM
 * @description：save install apk status
 */

@Entity
@Table(name="plugins_status",schema = "public")
public class PluginsStatus implements Serializable {

    private long psid;
    private String devname;
    private String actions;
    private Long datetime;
    private String cycle;
    private int status;
    private String target;
    private String endpoint;
    private Long ts;
    private int errorcode;
    private String taskname;
    private String type;
    private String function;

    private String pkgname;
    @Column(name = "pkgname",length = 1024)
    public String getPkgname() {
        return pkgname;
    }
    public void setPkgname(String pkgname) {
        this.pkgname = pkgname;
    }

    public String getFunction() {
        return function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public long getTs() {
        return ts;
    }

    public void setTs(long ts) {
        this.ts = ts;
    }

    public int getErrorcode() {
        return errorcode;
    }

    public void setErrorcode(int errorcode) {
        this.errorcode = errorcode;
    }

    @Id
    @SequenceGenerator(name = "plugins_status_seq", allocationSize = 1, initialValue = 1, sequenceName = "plugins_status_seq")
    @GeneratedValue(generator = "plugins_status_seq", strategy = GenerationType.SEQUENCE)
    @Column(unique = true, nullable = false)
    public long getPsid() {
        return psid;
    }

    public void setPsid(long psid) {
        this.psid = psid;
    }

    public String getDevname() {
        return devname;
    }

    public void setDevname(String devname) {
        this.devname = devname;
    }
    @Column(name = "actions",length = 1024)
    public String getActions() {
        return actions;
    }

    public void setActions(String actions) {
        this.actions = actions;
    }

    public Long getDatetime() {
        return datetime;
    }

    public void setDatetime(Long datetime) {
        this.datetime = datetime;
    }

    public String getCycle() {
        return cycle;
    }

    public void setCycle(String cycle) {
        this.cycle = cycle;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }


}