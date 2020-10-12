package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:27 AM
 * @description：batch install app context
 */
public class ExecContext implements Serializable {
    private String endpoint;
    private String target;
    private String taskName;
    private String value;

    public ExecContext( String value){
        this.value = value;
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

    public String getTaskName(){
        return this.taskName;
    }
    public void setTaskName(String taskName){
        this.taskName = taskName;
    }

    public String getValue(){
        return this.value;
    }
    public void setValue(String value){
        this.value = value;
    }

    @Override
    public String toString() {
        return String
                .format("InstallApkContext [endpoint=%s, target=%s, taskname=%s, value=%s",
                        this.endpoint, this.target, this.taskName, this.value);
    }
}
