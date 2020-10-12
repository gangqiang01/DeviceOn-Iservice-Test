package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 11/28/19 9:24 AM
 * @description：File Deploy Context
 */

public class DeployFileContext implements Serializable {

    private String endpoint;
    private String filename;
    private String dpname;
    private String downloadurl;
    private String target;
    private String savepath;


    public DeployFileContext(String endpoint, String filename, String dpname, String downloadurl, String target){
        this.endpoint = endpoint;
        this.filename = filename;
        this.dpname = dpname;
        this.downloadurl = downloadurl;
        this.target = target;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getDpname() {
        return dpname;
    }

    public void setDpname(String dpname) {
        this.dpname = dpname;
    }


    public String getDownloadurl() {
        return downloadurl;
    }

    public void setDownloadurl(String downloadurl) {
        this.downloadurl = downloadurl;
    }

    public String getSavepath() {
        return savepath;
    }

    public void setSavepath(String savepath) {
        this.savepath = savepath;
    }


    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    @Override
    public String toString() {
        return String
                .format("DeployContext [endpoint=%s, filename=%s, dpname=%s, downloadurl=%s, target=%s, savepath=%s]",
                        endpoint, filename, dpname, downloadurl, target, savepath);
    }
}
