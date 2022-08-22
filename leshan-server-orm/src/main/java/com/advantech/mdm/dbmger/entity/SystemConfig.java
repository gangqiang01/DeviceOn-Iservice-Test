package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;

/**
 * @date ：Created in 11/26/21 11:03 AM
 * @description：System Config
 */
@Entity
@Table(name = "systemconfig", schema = "public")
public class SystemConfig implements java.io.Serializable {

    @Id
    @SequenceGenerator(name = "systemconfig_id_seq", allocationSize = 1, initialValue = 1, sequenceName = "systemconfig_id_seq")
    @GeneratedValue(generator = "systemconfig_id_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id", unique = true, nullable = false)
    private long id;

    private String cemailserver;

    private String username;

    private String password;

    private String protocol;

    private String type;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCemailserver() {
        return cemailserver;
    }

    public void setCemailserver(String cemailserver) {
        this.cemailserver = cemailserver;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
