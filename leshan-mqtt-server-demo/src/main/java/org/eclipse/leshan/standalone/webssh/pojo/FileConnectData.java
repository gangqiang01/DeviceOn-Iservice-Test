package org.eclipse.leshan.standalone.webssh.pojo;

/**
 * @Description: 文件上传websocket连接消息
 *              浏览器首条消息: {"operate":"connect","endpoint":"<deviceEndpoint>","path":"/upload"}
 */
public class FileConnectData {
    private String operate;
    private String endpoint;
    private String path = "/";

    public String getOperate() {
        return operate;
    }

    public void setOperate(String operate) {
        this.operate = operate;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
