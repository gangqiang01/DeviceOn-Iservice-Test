package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

public class DeployContext implements Serializable {

    private String endpoint;
    private String name;
    private String type;
    private String comment;
    private String version;
    private String bspUrl;
    private String target;
    private String boardname;

    public DeployContext(String name, String type, String comment, String version, String bspUrl, String boardname){
        this.name = name;
        this.type = type;
        this.comment = comment;
        this.version = version;
        this.bspUrl = bspUrl;
        this.boardname = boardname;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getBspUrl() {
        return bspUrl;
    }

    public void setBspUrl(String bspUrl) {
        this.bspUrl = bspUrl;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getBoardname(){
        return boardname;
    }
    public void setBoardname(String boardname){
        this.boardname = boardname;
    }
    private String extraInfo;
    public String getExtraInfo() {
        return this.extraInfo;
    }
    public void setExtraInfo(String extraInfo){
        this.extraInfo = extraInfo;
    }

    private String cdnUrl;

    public String getCdnUrl() {
        return this.cdnUrl;
    }
    public void setCdnUrl(String cdnUrl){
        this.cdnUrl = cdnUrl;
    }
    @Override
    public String toString() {
        return String
                .format("DeployContext [endpoint=%s, name=%s, type=%s, comment=%s, version=%s, bspUrl=%s, target=%s, boardname=%s]",
                        endpoint, name, type, comment, version, bspUrl, target, boardname);
    }

    /*
    public DeployContext clone(){
        DeployContext dp = null;
        try {
            dp = (DeployContext) super.clone();
            return dp;
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            return null;
        }
    }
    */
}