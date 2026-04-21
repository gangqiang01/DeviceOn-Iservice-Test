/*******************************************************************************
 * Copyright (c) 2013-2015 Sierra Wireless and others.
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v1.0 which accompany this distribution.
 * 
 * The Eclipse Public License is available at
 *    http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 *    http://www.eclipse.org/org/documents/edl-v10.html.
 * 
 * Contributors:
 *     Sierra Wireless - initial API and implementation
 *******************************************************************************/
package org.eclipse.leshan.server.client;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;

import org.eclipse.leshan.LinkObject;
import org.eclipse.leshan.core.request.BindingMode;
import org.eclipse.leshan.util.Validate;

/**
 * An immutable structure which represent a LW-M2M client registered on the server
 */
public class Client {

    private static final long DEFAULT_LIFETIME_IN_SEC = 86400L;

    private static final String DEFAULT_LWM2M_VERSION = "1.0";

    private final Date registrationDate;

    private final InetAddress address;

    private final int port;

    /*
     * The address of the LWM2M Server's CoAP end point the client used to register.
     */
    private final InetSocketAddress registrationEndpointAddress;

    private final long lifeTimeInSec;

    private final String smsNumber;

    private final String lwM2mVersion;

    private final BindingMode bindingMode;

    /**
     * The LWM2M Client's unique end point name.
     */
    private final String endpoint;

    private final String registrationId;

    private final LinkObject[] objectLinks;

    /** The location where LWM2M objects are hosted on the device */
    private final String rootPath;

    private final Date lastUpdate;

	private String organizationID;
    private String applicationID;
    private Boolean isOnline;
    private String devName;
    private String boardName;
    private String os;
    private long devicestatus;
    private long hardwarestatus;
    private long softwarestatus;
    private boolean isBind;
    private String tc;
    private String tz;
    private String iotKey;
    private String location;
    private String tenantId;
    private String mode;
    private String mac;
    public String getMac(){
        return this.mac;
    }
    public void setMac(String mac){
        this.mac = mac;
    }
    private String ithingEnable;
    public String getIthingEnable(){
        return this.ithingEnable;
    }
    public void setIthingEnable(String ithingEnable){
        this.ithingEnable = ithingEnable;
    }

    private String agentVersion;
    public String getAgentVersion(){
        return this.agentVersion;
    }
    public void setAgentVersion(String agentVersion){
        this.agentVersion = agentVersion;
    }

    private String sign;
    public String getSign(){
        return this.sign;
    }
    public void setSign(String sign){
        this.sign = sign;
    }

    private String deviceOwner;
    public String getDeviceOwner(){
        return this.deviceOwner;
    }
    public void setDeviceOwner(String deviceOwner){
        this.deviceOwner = deviceOwner;
    }

    private String batsdkinfo;
    public String getBatsdkinfo(){
        return this.batsdkinfo;
    }
    public void setBatsdkinfo(String batsdkinfo){
        this.batsdkinfo = batsdkinfo;
    }

    private String connType;
    public String getConnType(){
        return this.connType;
    }
    public void setConnType(String connType){
        this.connType = connType;
    }

    private String manufacturer;
    public String getManufacturer(){
        return this.manufacturer;
    }
    public void setManufacturer(String manufacturer){
        this.manufacturer = manufacturer;
    }
    private String serialNumber;
    public String getSerialNumber(){
        return this.serialNumber;
    }
    public void setSerialNumber(String serialNumber){
        this.serialNumber = serialNumber;
    }
    private String cpuMode;
    public String getCpuMode(){
        return this.cpuMode;
    }
    public void setCpuMode(String cpuMode){
        this.cpuMode = cpuMode;
    }
    private String bios;
    public String getBios(){
        return this.bios;
    }
    public void setBios(String bios){
        this.bios = bios;
    }

    private String osInfo;
    public String getOsInfo(){
        return this.osInfo;
    }
    public void setOsInfo(String osInfo){
        this.osInfo = osInfo;
    }

    private String bspProp;
    public String getBspProp(){
        return this.bspProp;
    }
    public void setBspProp(String bspProp){
        this.bspProp = bspProp;
    }

    private String spsVersion;
    public String getSpsVersion(){
        return this.spsVersion;
    }
    public void setSpsVersion(String spsVersion){
        this.spsVersion = spsVersion;
    }

    private String resource;
    public String getResurce(){
        return this.resource;
    }
    public void setResurce(String resource){
        this.resource = resource;
    }

    private String battery;
    public String getBattery(){
        return this.battery;
    }
    public void setBattery(String battery){
        this.battery = battery;
    }

    private String osVersion;
    public String getOsVersion(){
        return this.osVersion;
    }
    public void setOsVersion(String osVersion){
        this.osVersion = osVersion;
    }
    private String extra;
    public String getExtra() {
        return extra;
    }

    public void setExtra(String extra) {
        this.extra = extra;
    }
    public String getTc(){
        return this.tc;
    }
    public void setTc(String tc){
        this.tc = tc;
    }
    public String getTz(){
        return this.tz;
    }
    public void setTz(String tz){
        this.tz = tz;
    }
    public String getIotKey(){
        return this.iotKey;
    }
    public void setIotKey(String iotKey){
        this.iotKey = iotKey;
    }
    public String getLocation(){
        return this.location;
    }
    public void setLocation(String location){
        this.location = location;
    }

    public String getTenantId(){
        return this.tenantId;
    }
    public void setTenantId(String tenantId){
        this.tenantId = tenantId;
    }
    public String getMode(){
        return this.mode;
    }
    public void setMode(String mode){
        this.mode = mode;
    }


    public boolean getIsBind(){
        return this.isBind;
    }
    public void setIsBind(boolean isBind){
        this.isBind = isBind;
    }

    public static String getDefaultLwm2mVersion() {
        return DEFAULT_LWM2M_VERSION;
    }

    public long getDevicestatus() {
        return devicestatus;
    }

    public void setDevicestatus(long devicestatus) {
        this.devicestatus = devicestatus;
    }

    public long getHardwarestatus() {
        return hardwarestatus;
    }

    public void setHardwarestatus(long hardwarestatus) {
        this.hardwarestatus = hardwarestatus;
    }

    public long getSoftwarestatus() {
        return softwarestatus;
    }

    public void setSoftwarestatus(long softwarestatus) {
        this.softwarestatus = softwarestatus;
    }
    private String ibmcId;
    public String getIbmcId() {
        return this.ibmcId;
    }

    public void setIbmcId(String ibmcId) {
        this.ibmcId = ibmcId;
    }
    private String  ibmcVersion;
    public String getIbmcVersion() {
        return this.ibmcVersion;
    }

    public void setIbmcVersion(String ibmcVersion) {
        this.ibmcVersion = ibmcVersion;
    }
    private String ipType;
    public String getIpType() {
        return this.ipType;
    }

    public void setIpType(String ipType) {
        this.ipType = ipType;
    }
    private String ibmcIp;
    public String getIbmcIp() {
        return this.ibmcIp;
    }

    public void setIbmcIp(String ibmcIp) {
        this.ibmcIp = ibmcIp;
    }
    private String ibmcIpType;
    public String getIbmcIpType() {
        return this.ibmcIpType;
    }

    public void setIbmcIpType(String ibmcIpType) {
        this.ibmcIpType = ibmcIpType;
    }
    private String ibmcModuleName;
    public String getIbmcModuleName() {
        return this.ibmcModuleName;
    }

    public void setIbmcModuleName(String ibmcModuleName) {
        this.ibmcModuleName = ibmcModuleName;
    }

    private String ibmcController;
    public String getIbmcController() {
        return this.ibmcController;
    }

    public void setIbmcController(String ibmcController) {
        this.ibmcController = ibmcController;
    }

    private Integer ibmcStatus;
    public Integer getIbmcStatus() {
        return this.ibmcStatus;
    }

    public void setIbmcStatus(Integer ibmcStatus) {
        this.ibmcStatus = ibmcStatus;
    }

    private String ibmcMac;
    public String getIbmcMac() {
        return this.ibmcMac;
    }

    public void setIbmcMac(String ibmcMac) {
        this.ibmcMac = ibmcMac;
    }
    public static long getDefaultLifetimeInSec() {
        return DEFAULT_LIFETIME_IN_SEC;
    }

    private String lng;
    private String lat;

    public String getLng() {
        return this.lng;
    }
    public void setLng(String lng) {
        this.lng = lng;
    }
    public String getLat() {
        return this.lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    private boolean autoRegister;
    public Boolean getAutoRegister() {
        return autoRegister;
    }

    public void setAutoRegister(Boolean autoRegister) {
        this.autoRegister = autoRegister;
    }

    public Client(String registrationId, String endpoint, InetAddress address, int port,
                  InetSocketAddress registrationEndpointAddress) {
        this(registrationId, endpoint, address, port, null, null, null, null, null, registrationEndpointAddress);
    }

    public Client(String registrationId, String endpoint, InetAddress address, int port, String lwM2mVersion,
            Long lifetimeInSec, String smsNumber, BindingMode bindingMode, LinkObject[] objectLinks,
            InetSocketAddress registrationEndpointAddress) {
        this(registrationId, endpoint, address, port, lwM2mVersion, lifetimeInSec, smsNumber, bindingMode, objectLinks,
                registrationEndpointAddress, null, null, "");
    }

    public Client(String registrationId, String endpoint, InetAddress address, int port, String lwM2mVersion,
            Long lifetimeInSec, String smsNumber, BindingMode bindingMode, LinkObject[] objectLinks,
            InetSocketAddress registrationEndpointAddress, Date registrationDate, Date lastUpdate, String devName) {

        Validate.notEmpty(endpoint);
        // jinxin modify
        //Validate.notNull(address);
        Validate.notNull(port);
        // jinxin modify
        //Validate.notNull(registrationEndpointAddress);

        this.registrationId = registrationId;
        this.endpoint = endpoint;
        // jinxin modify
        this.address = address;
        this.port = port;

        this.objectLinks = objectLinks;

        // extract the root objects path from the object links
        String rootPath = "/";
        if (objectLinks != null) {
            for (LinkObject link : objectLinks) {
                if (link != null && "oma.lwm2m".equals(link.getAttributes().get("rt"))) {
                    rootPath = link.getUrl();
                    break;
                }
            }
        }
        this.rootPath = rootPath;

        this.registrationDate = registrationDate == null ? new Date() : registrationDate;
        this.lifeTimeInSec = lifetimeInSec == null ? DEFAULT_LIFETIME_IN_SEC : lifetimeInSec;
        this.lwM2mVersion = lwM2mVersion == null ? DEFAULT_LWM2M_VERSION : lwM2mVersion;
        this.bindingMode = bindingMode == null ? BindingMode.U : bindingMode;
        this.smsNumber = smsNumber;
        // jinxin modify
        this.registrationEndpointAddress = registrationEndpointAddress;
        this.lastUpdate = lastUpdate == null ? new Date() : lastUpdate;
        this.devName = devName;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public Date getRegistrationDate() {
        return registrationDate;
    }

    /**
     * Gets the client's network address.
     * 
     * @return the source address from the client's most recent CoAP message.
     */
    public InetAddress getAddress() {
        return address;
    }

    /**
     * Gets the client's network port number.
     * 
     * @return the source port from the client's most recent CoAP message.
     */
    public int getPort() {
        return port;
    }

    /**
     * Gets the network address and port number of LWM2M Server's CoAP endpoint the client originally registered at.
     * 
     * A LWM2M Server may listen on multiple CoAP end points, e.g. a non-secure and a secure one. Clients are often
     * behind a firewall which will only let incoming UDP packets pass if they originate from the same address:port that
     * the client has initiated communication with, e.g. by means of registering with the LWM2M Server. It is therefore
     * important to know, which of the server's CoAP end points the client contacted for registration.
     * 
     * This information can be used to uniquely identify the CoAP endpoint that should be used to access resources on
     * the client.
     * 
     * @return the network address and port number
     */
    public InetSocketAddress getRegistrationEndpointAddress() {
        return registrationEndpointAddress;
    }

    public LinkObject[] getObjectLinks() {
        return objectLinks;
    }

    public LinkObject[] getSortedObjectLinks() {
        // sort the list of objects
        if (objectLinks == null) {
            return null;
        }

        LinkObject[] res = Arrays.copyOf(objectLinks, objectLinks.length);

        Arrays.sort(res, new Comparator<LinkObject>() {

            /* sort by objectid, object instance and ressource */
            @Override
            public int compare(LinkObject o1, LinkObject o2) {
                if (o1 == null && o2 == null)
                    return 0;
                if (o1 == null)
                    return -1;
                if (o2 == null)
                    return 1;
                // by object
                Integer oi1 = o1.getObjectId();
                Integer oi2 = o2.getObjectId();

                if (oi1 == null && oi2 == null) {
                    return 0;
                }
                if (oi1 == null) {
                    return -1;
                }
                if (oi2 == null) {
                    return 1;
                }
                int oicomp = oi1.compareTo(oi2);
                if (oicomp != 0) {
                    return oicomp;
                }

                Integer oii1 = o1.getObjectInstanceId();
                Integer oii2 = o2.getObjectInstanceId();
                if (oii1 == null && oii2 == null) {
                    return 0;
                }
                if (oii1 == null) {
                    return -1;
                }
                if (oii2 == null) {
                    return 1;
                }
                int oiicomp = oii1.compareTo(oii2);
                if (oiicomp != 0) {
                    return oiicomp;
                }

                Integer or1 = o1.getResourceId();
                Integer or2 = o2.getResourceId();
                if (or1 == null && or2 == null) {
                    return 0;
                }
                if (or1 == null) {
                    return -1;
                }
                if (or2 == null) {
                    return 1;
                }
                return or1.compareTo(or2);

            }
        });

        return res;
    }

    public synchronized long getLifeTimeInSec() {
        return lifeTimeInSec;
    }

    public String getSmsNumber() {
        return smsNumber;
    }

    public String getLwM2mVersion() {
        return lwM2mVersion;
    }

    public BindingMode getBindingMode() {
        return bindingMode;
    }

    /**
     * @return the path where the objects are hosted on the device
     */
    public String getRootPath() {
        return rootPath;
    }

    /**
     * Gets the unique name the client has registered with.
     * 
     * @return the name
     */
    public String getEndpoint() {
        return endpoint;
    }

    public Date getLastUpdate() {
        return lastUpdate;
    }

    public boolean isAlive() {
        return lastUpdate.getTime() + lifeTimeInSec * 1000 > System.currentTimeMillis();
    }

	public synchronized String getOrganizationID() {
    	return this.organizationID;
    }
    
    public synchronized String getApplicationID() {
    	return this.applicationID;
    }
    
    public synchronized void setOrganizationID(String organizationID) {
    	this.organizationID = organizationID;
    }
    
    public synchronized void setApplicationID(String applicationID) {
    	this.applicationID = applicationID;
	}

    public synchronized Boolean getIsOnline() { return this.isOnline; }
    public synchronized void setIsOnline(Boolean isOnline) { this.isOnline = isOnline;}
    @Override
    public String toString() {
        return String
                .format("Client [registrationDate=%s, address=%s, port=%s, registrationEndpoint=%s, lifeTimeInSec=%s, smsNumber=%s, lwM2mVersion=%s, bindingMode=%s, endpoint=%s, registrationId=%s, objectLinks=%s, lastUpdate=%s, boardName=%s, devname=%s, os=%s, batsdkinfo=%s]",
                        registrationDate, address, port, registrationEndpointAddress, lifeTimeInSec, smsNumber,
                        lwM2mVersion, bindingMode, endpoint, registrationId, Arrays.toString(objectLinks), lastUpdate, boardName, devName, os, batsdkinfo);
    }

    /**
     * Computes a hash code for this client.
     * 
     * @return the hash code based on the <em>endpoint</em> property
     */
    @Override
    public int hashCode() {
        return getEndpoint().hashCode();
    }

    /**
     * Compares this Client to another object.
     * 
     * @return <code>true</code> if the other object is a Client instance and its <em>endpoint</em> property has the
     *         same value as this Client
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Client) {
            Client other = (Client) obj;
            return this.getEndpoint().equals(other.getEndpoint());
        } else {
            return false;
        }
    }

    public String getDevName(){
        return this.devName;
    }
    public void setDevName(String devName){
        this.devName = devName;
    }
    public String getOs(){
        return this.os;
    }
    public void setOs(String os){
        this.os = os;
    }

    public String getBoardName() {
        return boardName;
    }

    public void setBoardName(String boardName) {
        this.boardName = boardName;
    }
}
