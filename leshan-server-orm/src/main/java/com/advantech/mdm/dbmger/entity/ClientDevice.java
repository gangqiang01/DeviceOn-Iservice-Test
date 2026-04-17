package com.advantech.mdm.dbmger.entity;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;


import javax.persistence.*;


@Entity
@Table(name = "aimclientdevice", schema = "public",
        uniqueConstraints = @UniqueConstraint(columnNames = "endpoint")
        ,indexes = {@Index(name = "aimclientdevice_endpoint_id", columnList = "cdid, endpoint")})
public class ClientDevice implements java.io.Serializable {

    /**
     * The LWM2M Client's unique end point name.
     */
    private long cdid;
    private String endpoint;
	private Boolean isOnline;
    private Date registrationDate;
    private InetAddress address;
    private int port;
    private InetSocketAddress registrationEndpointAddress;
    private long lifeTimeInSec;
    private String smsNumber;
    private String lwM2mVersion;
    private int bindingMode;
    private String registrationId;
    //private LinkObject[] objectLinks;
    private String  objectLinks;
    private String rootPath;
    private Date lastUpdate;
	private String organizationID;
    private String applicationID;
    private String devName;
    private Set<DeviceGroup> deviceGroups = new HashSet<DeviceGroup>(0);
    private String boardName;
    private long softwarestatus;
    private long hardwarestatus;
    private long deviceStatus;
    private String os;
    private String tz;
    public String getTz() {
        return tz;
    }
    public void setTz(String tz) {
        this.tz = tz;
    }
    private String ithingsEnable;
    public String getIthingsEnable(){
        return ithingsEnable;
    }
    public void setIthingsEnable(String ithingsEnable){
        this.ithingsEnable = ithingsEnable;
    }
    private String ibmcId;
    public String getIbmcId() {
        return this.ibmcId;
    }
    public void setIbmcId(String ibmcId) {
        this.ibmcId = ibmcId;
    }

    private String signInfo;
    public String getSignInfo(){
        return signInfo;
    }
    public void setSignInfo(String signInfo){
        this.signInfo = signInfo;
    }

    private Boolean isBind;
    @Column(name = "isBind", nullable = true)
    public boolean getIsBind(){
        return isBind;
    }
    public void setIsBind(boolean isBind){
        this.isBind = isBind;
    }
//stop/start
    private String runningStatus;
    public String getRunningStatus() {
        return runningStatus;
    }

    public void setRunningStatus(String runningStatus) {
        this.runningStatus = runningStatus;
    }
    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public long getDeviceStatus() {
        return deviceStatus;
    }

    public void setDeviceStatus(long deviceStatus) {
        this.deviceStatus = deviceStatus;
    }

    public long getSoftwarestatus() {
        return softwarestatus;
    }

    public void setSoftwarestatus(long softwarestatus) {
        this.softwarestatus = softwarestatus;
    }

    public long getHardwarestatus() {
        return hardwarestatus;
    }

    public void setHardwarestatus(long hardwarestatus) {
        this.hardwarestatus = hardwarestatus;
    }

    public ClientDevice() {}


    public ClientDevice(String registrationId, String endpoint) {
        this.registrationId = registrationId;
        this.endpoint = endpoint;
    }
    public ClientDevice(String registrationId, String endpoint, long lifeTimeInSec, String smsNumber, String lwM2mVersion, int bindingMode, String objectLinks){
        this.registrationId =  registrationId;
        this.endpoint = endpoint;
        this.lifeTimeInSec = lifeTimeInSec;
        this.smsNumber = smsNumber;
        this.lwM2mVersion = lwM2mVersion;
        this.bindingMode = bindingMode;
        this.objectLinks = objectLinks;
    }
    public ClientDevice(String registrationId, String endpoint, long lifeTimeInSec, String smsNumber, String lwM2mVersion, int bindingMode, String objectLinks, long softwarestatus, long hardwarestatus){
        this.registrationId =  registrationId;
        this.endpoint = endpoint;
        this.lifeTimeInSec = lifeTimeInSec;
        this.smsNumber = smsNumber;
        this.lwM2mVersion = lwM2mVersion;
        this.bindingMode = bindingMode;
        this.objectLinks = objectLinks;
        this.hardwarestatus =hardwarestatus;
        this.softwarestatus =softwarestatus;
    }


    @Id
    @SequenceGenerator(name = "clientdevice_cdid_seq", allocationSize = 1, initialValue = 1, sequenceName = "clientdevice_cdid_seq")
    @GeneratedValue(generator = "clientdevice_cdid_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "cdid", unique = true, nullable = false)
    public long getCdid() {
        return this.cdid;
    }
    private void setCdid(long cdid) {
        this.cdid = cdid;
    }

    @Column(name = "endpoint", unique = true)
    public String getEndpoint() {
        return this.endpoint;
    }
    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

	@Column(name = "isonline")
    public Boolean getIsOnline() {
        return this.isOnline;
    }

    public void setIsOnline(Boolean isOnline) {
        this.isOnline = isOnline;
    }

    public Date getRegistrationDate() {
        return this.registrationDate;
    }
    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }

    public InetAddress getAddress() {
        return this.address;
    }
    public void setAddress(InetAddress address) {
        this.address = address;
    }

    public int getPort() {
        return this.port;
    }
    public void setPort(int port){
        this.port = port;
    }

    public InetSocketAddress getRegistrationEndpointAddress() {
        return this.registrationEndpointAddress;
    }
    public void setRegistrationEndpointAddress(InetSocketAddress address) {
        this.registrationEndpointAddress = address;
    }

    public long getLifeTimeInSec() {
        return this.lifeTimeInSec;
    }
    public void setLifeTimeInSec(long sec){
        this.lifeTimeInSec = sec;
    }

    public String getSmsNumber() {
        return this.smsNumber;
    }
    public void setSmsNumber(String smsNumber){
        this.smsNumber = smsNumber;
    }

    public String getLwM2mVersion() {
        return this.lwM2mVersion;
    }
    public void setLwM2mVersion(String lwM2mVersion){
        this.lwM2mVersion = lwM2mVersion;
    }

    public int getBindingMode(){ return this.bindingMode; }
    public void setBindingMode(int bindingMode) { this.bindingMode =  bindingMode; }


    public String getRegistrationId() {
        return this.registrationId;
    }
    public void setRegistrationId(String registrationId){
        this.registrationId = registrationId;
    }

    @Column(name = "objectLinks", length = 1024)
    public String getObjectLinks() {
        return this.objectLinks;
    }
    public void setObjectLinks(String objectLinks){
        this.objectLinks = objectLinks;
    }

    public String getRootPath() {
        return this.rootPath;
    }
    public void setRootPath(String rootPath){
        this.rootPath = rootPath;
    }

    public Date getLastUpdate() {
        return this.lastUpdate;
    }
    public void setLastUpdate(Date lastUpdate){
        this.lastUpdate = lastUpdate;
    }

    public String getOrganizationID() {
        return this.organizationID;
    }
    public void setOrganizationID(String organizationID) {
        this.organizationID = organizationID;
    }

    public String getApplicationID() {
        return this.applicationID;
    }
    public void setApplicationID(String applicationID) {
        this.applicationID = applicationID;
    }
    
    @Column(name = "devname")
    public String getDevName(){
        return this.devName;
    }
    public void setDevName(String name){
        this.devName = name;
    }

    public String getBoardName() {
        return boardName;
    }

    public void setBoardName(String boardName) {
        this.boardName = boardName;
    }


    @ManyToMany(fetch = FetchType.LAZY,
            cascade = {
                    CascadeType.PERSIST,
                    CascadeType.MERGE,
                    CascadeType.REMOVE
            })
    @JoinTable(name = "device_group_relationship",
            joinColumns = { @JoinColumn(name = "device_id") },
            inverseJoinColumns = { @JoinColumn(name = "group_id") })
    public Set<DeviceGroup> getDeviceGroups() {
        return this.deviceGroups;
    }
    public void setDeviceGroups(Set<DeviceGroup> deviceGroups){
        this.deviceGroups = deviceGroups;
    }
}

