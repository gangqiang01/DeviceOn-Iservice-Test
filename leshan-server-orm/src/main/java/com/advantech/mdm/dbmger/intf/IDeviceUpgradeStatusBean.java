package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import com.advantech.mdm.dbmger.entity.DeviceUpgradeStatus;
import java.util.List;

public interface IDeviceUpgradeStatusBean {
	public boolean insertStatus(DeviceUpgradeStatus stat, long beginTs);
	public boolean deleteStatus(String devID, String dpName, String pkgType, String version);
	public boolean deleteStatusAll();
	public boolean deleteStatusByDusid(long dusid);
	public boolean deleteStatusByDevId(String devid);
	public boolean deleteStatusByDevIdArray(List<String>devIDArray);
	public boolean updateStatus(DeviceUpgradeStatus stat);
	public List<DeviceUpgradeStatus> getStatusByDevid(String devID);
	public List<DeviceUpgradeStatus> getStatusByDevidAndPage(String devid, int currentPage, int limit);
	public List<DeviceUpgradeStatus> getStatusByDevidAndPage(String devid, int currentPage, int limit, List<Integer> statusList);
	public long getStatusCountByDevidAndStatus(String devid, List<Integer> statusList);
	public long getStatusCountByDevid(String devid);

	public List<DeviceUpgradeStatus> getStatusInGroup(String groupname);
	public List<DeviceUpgradeStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit);
	public List<DeviceUpgradeStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit, List<Integer> statusList);
	public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList);
	public long getStatusCountInGroup(String groupname);

	public boolean updateStatus(String devID, String dpName, String type, String version, int status, int updstatus, int errorcode);
	public boolean updateBeginTs(String devID, String dpName, String type, String version);
	public DeviceUpgradeStatus[] getStatus();
	public DeviceUpgradeStatus getStatus(String devID, String dpName, String pkgType, String version);
	public DeviceUpgradeStatus getStatus(String devID, String dpName, String pkgType, String version, String target);
	public List<DeviceUpgradeStatus> getStatusByType(String pkgType);
	public boolean isDpnameExistAndFail(String clientEndpoint, String dpName);
	public boolean isDpnameExist(String dpName);
	public boolean isDeployExist(String devID, String pkgType, String version);
	public boolean isTypedDeployExist(String devID, String pkgType);

	public long getStatusCountByDeployName(String dpName);
	public long getStatusCountByDeployName(String dpName, int status);
}
