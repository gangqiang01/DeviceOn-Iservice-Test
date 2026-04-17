package org.eclipse.leshan.standalone.utils;

import java.io.Serializable;

/**
 * @date ：Created in 5/28/19 10:27 AM
 * @description：batch install app context
 */
public class SimpleMqttContext implements Serializable {
    private String deviceId;
    private String type;
    public String getType() {
        return this.type;
    }
    public void setType(String type){
        this.type = type;
    }
    private String ibmcId;
    private String topic;
    private String msg;
    private String msgId;
    private String taskname;
    public String getTaskname() {
        return this.taskname;
    }
    public void setTaskname(String taskname){
        this.taskname = taskname;
    }
    public String getIbmcId() {
        return this.ibmcId;
    }
    public void setIbmcId(String ibmcId){
        this.ibmcId = ibmcId;
    }

    public String getDeviceId() {
        return this.deviceId;
    }
    public void setDeviceId(String deviceId){
        this.deviceId = deviceId;
    }
    public String getTopic() {
        return this.topic;
    }
    public void setTopic(String topic){
        this.topic = topic;
    }


    public String getMsg() {
        return this.msg;
    }
    public void setMsg(String msg){
        this.msg = msg;
    }
    public String getMsgId() {
        return this.msgId;
    }
    public void setMsgId(String msgId){
        this.msgId = msgId;
    }


    @Override
    public String toString() {
        return String
                .format("InstallApkContext [deviceId=%s, topic=%s,  msg=%s, msgId=%s]",
                        this.deviceId, this.topic, this.msg, this.msgId);
    }
}
