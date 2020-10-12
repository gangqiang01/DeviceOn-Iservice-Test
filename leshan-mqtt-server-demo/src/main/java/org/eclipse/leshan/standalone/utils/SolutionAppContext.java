package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 12/30/19 3:18 PM
 * @description：solution app context
 */
public class SolutionAppContext implements Serializable {
    private String endpoint;
    private String target;
    private String taskName;
    private String value;
    private String type;
    private String funcId;

    public SolutionAppContext( String value){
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

    public String getType(){
        return this.type;
    }
    public void setType(String type){
        this.type = type;
    }

    public String getFuncId(){
        return this.funcId;
    }
    public void setFuncId(String funcId){
        this.funcId = funcId;
    }

    @Override
    public String toString() {
        return String
                .format("InstallApkContext [endpoint=%s, target=%s, taskname=%s, value=%s, type=%s, funcId=%s",
                        this.endpoint, this.target, this.taskName, this.value, this.type, this.funcId);
    }
}
