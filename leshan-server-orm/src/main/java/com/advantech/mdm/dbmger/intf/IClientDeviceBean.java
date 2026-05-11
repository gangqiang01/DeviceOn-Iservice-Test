package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceGroup;

import javax.swing.*;
import java.util.List;

public interface IClientDeviceBean {
	/**
	 * Insert clientdevice record
	 * @param dev ClientDevice object {@link ClientDevice}
	 * @return True if success, else is false
	*/
	public boolean insertClientDevice(ClientDevice dev);
	public boolean isOnlineClientDeviceByEp(String endpoint);
	public boolean isExistClientDeviceByEp(String endpoint);
	public boolean setOnlineClientDeviceByEp(String endpoint);
	public boolean setClientDeviceOnlineByEp(String endpoint, boolean isOnline);
	
	/**
	 * Delete clientdevice record by  endpoint
	 * @param devID ClientDevice id
	 * @return True if success, else is false
	*/
	public boolean deleteClientDeviceByEp(String endpint);
	public boolean deleteClientDeviceByReqID(String registrationId);
	/**
	 * Delete all clientdevice record
	 * @return True if success, else is false
	*/
	public boolean deleteClientDeviceAll();
	
	/**
	 * Update clientdevice record
	 * @param dev ClientDevice object {@link ClientDevice}
	 * @return True if success, else is false
	*/
	public boolean updateClientDevice(ClientDevice dev);
	public List<DeviceGroup> getGroupsByEndpoint(String endpoint);
	
	/**
	 * Get all clientclientdevice record
	 * @return Array of ClientDevice Object {@link ClientDevice}
	*/
	public ClientDevice[] getClientDeviceAll();
	public List<Object[]> getClientDeviceFieldAll();
	public List<Object[]> getClientDeviceFieldAllByGroup(String gname);
	public List<Object[]> getClientDeviceFieldAllByGroupAndOs(String gname, String os);
	public ClientDevice[] getClientDeviceAliveAll();
	public ClientDevice[] getClientDeviceAliveAllByGroup(String gname);
	public ClientDevice[] getClientDeviceAliveAllByGroupAndOs(String gname, String os);
	public long getClientDeviceAliveAllCountByGroup(String gname);
	public List<ClientDevice> getClientDeviceAllByGroup(String gname);
	//ithingsEnable true or false
	public List<ClientDevice> getClientDeviceAllByIthingsEnable(String ithingsEnable);
	public List<ClientDevice> getClientDeviceAllByIthingsEnableAndGroup(String ithingsEnable, String deviceGroup);
	public long getClientDeviceAllCountByGroup(String gname);
	public long getDeviceStatusCountByGroup(String gname,long devicestatus);

	/**
	 * Get clientdevice record
	 * @return ClientDevice Object {@link ClientDevice}
	*/
	public ClientDevice getClientDeviceByEp(String endpoint);
	public ClientDevice getClientDeviceByIBmcId(String ibmcId);

	public ClientDevice getClientDeviceByEpWithException(String endpoint) throws Exception;
	public ClientDevice getClientDeviceByRegID(String registrationId);
	public ClientDevice getClientDeviceByDevname(String devname);
	public ClientDevice[] getClientDeviceLikeName(String devname);
	public ClientDevice[] getClientDeviceLikeNameInGroup(long gid, String devname);


	public ClientDevice[] getClientDeviceByStatus(boolean status);
	
	public ClientDevice[] getClientDeviceAll(String ordType, String ordSeq, int startIndex, int maxCnt);
	
	public long getOnlineClientDeviceCount();

	public ClientDevice[] getClientDeviceByPageInGroup(long gid, int currentPage, int limit);
	public long getClientDeviceCountInGroup(long gid);
	public long getOnlineClientDeviceCountInGroup(long gid);
	public ClientDevice[] getClientDeviceByPageAndStatusInGroup(long gid,int currentPage, int limit, List<Boolean> statusList);
	public long getClientDeviceCountByStatusInGroup(long gid, List<Boolean> statusList);
	public ClientDevice[] getClientDeviceByPage(int currentPage, int limit);
	public long getClientDeviceCount();
	public ClientDevice[] getClientDeviceByPageAndStatus(int currentPage, int limit, List<Boolean> statusList);
	public long getClientDeviceCountByStatus(List<Boolean> statusList);
	public ClientDevice[] getClientDeviceByPageAndKeywords(String keywords, int currentPage, int limit);
	public long getClientDeviceCountByKeywords(String keywords);
	public ClientDevice[] getClientDeviceByPageAndKeywordsInGroup(long gid, String keywords, int currentPage, int limit);
	public long getClientDeviceCountByKeywordsInGroup(long gid, String keywords);

	public String getDevnameByDevId(String endpointId);


	//class os

	public ClientDevice[] getClientDeviceByPageAndOsInGroup(long gid, String os, int currentPage, int limit);
	public long getClientDeviceCountByOsInGroup(long gid, String os);
	public ClientDevice[] getClientDeviceByPageAndOsAndStatusInGroup(long gid, String os, List<Boolean> statusList, int currentPage, int limit);
	public long getClientDeviceCountByOsAndStatusInGroup(long gid, String os, List<Boolean> statusList);
	public ClientDevice[] getClientDeviceByPageAndOs(String os, int currentPage, int limit);
	public long getClientDeviceCountByOs(String os);
	public ClientDevice[] getClientDeviceByPageAndOsAndStatus(String os, List<Boolean> statusList, int currentPage, int limit);
	public long getClientDeviceCountByOsAndStatus(String os, List<Boolean> statusList);

	public long getOnlineClientDeviceAbnormalStatusCount(long devicestatus);
	public long getClientDevicesOsCount(String deviceos);

	public ClientDevice[] getClientDeviceByPageAndHardwareStatusInGroup(long gid,int currentPage, int limit, List<Long> statusList);
	public long getClientDeviceCountByHardwareStatusInGroup(long gid, List<Long> statusList);

	public ClientDevice[] getClientDeviceByPageAndSoftwareStatusInGroup(long gid,int currentPage, int limit, List<Long> statusList);
	public long getClientDeviceCountBySoftwareStatusInGroup(long gid, List<Long> statusList);

	public ClientDevice[] getClientDeviceByPageAndOsAndBindStatusInGroup(long gid, String os, List<Boolean> bindStatusList, int currentPage, int limit);
	public long getClientDeviceCountByOsAndBindStatusInGroup(long gid, String os, List<Boolean> bindStatusList);
	public ClientDevice[] getClientDeviceByPageAndOsAndBindStatus(String os, List<Boolean> bindStatusList, int currentPage, int limit);
	public long getClientDeviceCountByOsAndBindStatus(String os, List<Boolean> bindStatusList);
	public ClientDevice[] getClientDeviceByPageAndBindStatusInGroup(long gid,int currentPage, int limit, List<Boolean> bindStatusList);
	public long getClientDeviceCountByBindStatusInGroup(long gid, List<Boolean> bindStatusList);
	public ClientDevice[] getClientDeviceByPageAndBindStatus(int currentPage, int limit, List<Boolean> bindStatusList);
	public long getClientDeviceCountByBindStatus(List<Boolean> bindStatusList);

}
