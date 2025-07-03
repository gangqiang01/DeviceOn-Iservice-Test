package com.advantech.mdm.dbmger.entity;

import javax.persistence.*;


@Entity
@Table(name = "device_extend", schema = "public")
public class DeviceRecord implements java.io.Serializable {

    private long id;
    private String deviceId;
    private String details;
    public DeviceRecord() {}
    public DeviceRecord(String deviceId, String details) {
        this.deviceId = deviceId;
        this.details = details;
    }
    @Id
    @SequenceGenerator(name = "device_extend_seq", allocationSize = 1, initialValue = 1, sequenceName = "device_extend_seq")
    @GeneratedValue(generator = "device_extend_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id", unique = true, nullable = false)
    public long getId() {
        return this.id;
    }
    private void setId(long id) {
        this.id = id;
    }

    @Column(name = "device_id", unique = true)
    public String getDeviceId() {
        return this.deviceId;
    }
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    @Column(name = "details", length = 4096)
    public String getDetails() {
        return details;
    }
    public void setDetails(String details) {
        this.details = details;
    }
}

