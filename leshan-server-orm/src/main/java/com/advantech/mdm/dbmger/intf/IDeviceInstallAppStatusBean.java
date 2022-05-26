package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;

import java.util.ArrayList;
import java.util.List;

public interface IDeviceInstallAppStatusBean {
    public boolean insertStatus(DeviceInstallAppStatus stat);
    public boolean deleteStatusByAisid(long aisid);
    public boolean deleteStatusAll();
    public boolean deleteStatusAllByType(String type);
    public boolean deleteStatusByDevId(String devId, String type);
    public boolean deleteStatusByDevIdArray(List<String>devIDArray, String type);

    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname);
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname, String type);
    public boolean updateStatus(DeviceInstallAppStatus stat);
    public boolean updateStatus(String devID, String taskname, int status);
    public boolean updateBeginTs(String devID, String taskname);
    public DeviceInstallAppStatus[] getStatus();
    public DeviceInstallAppStatus[] getStatus(String type);
    public DeviceInstallAppStatus getStatus(String devID, String taskname, String pkgName, String version);
    public DeviceInstallAppStatus getStatus(String devID, String taskname, String pkgName, String version, String target);
    public DeviceInstallAppStatus getStatus(String devID, String taskname, String target);
    public List<DeviceInstallAppStatus> getStatusByTaskname(String taskname);
    public boolean isInstallTaskExist(String devID, String taskname);
    public boolean isInstallDevExist(String devID);
    public boolean isInstallDevAndTypeExist(String devID, String type);
    public boolean isInstallDevAndTypeAndPkgnameExist(String devID, String type, String pkgName);
    public boolean isInstallDevExitAndFail(String devID, String taskname);
    public boolean isInstallDevExitAndFail(String devID, String taskname, String target);

    public List<DeviceInstallAppStatus> getStatusByDevid(String devid, String type);
    public List<DeviceInstallAppStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit);
    public List<DeviceInstallAppStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit, List<Integer> statusList);
    public long getStatusCountByDevidAndStatus(String devid, List<Integer> statusList, String type);
    public long getStatusCountByDevid(String devid, String type);

    public List<DeviceInstallAppStatus> getStatusInDevIDArray(List<String>devArray, String type);
    public List<DeviceInstallAppStatus> getStatusInGroupByPage(String groupname, String type, int currentPage, int limit);
    public List<DeviceInstallAppStatus> getStatusInGroupByPage(String groupname, String type, int currentPage, int limit, List<Integer> statusList);
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type);
    public long getStatusCountInGroup(String groupname, String type);

    public long getStatusCountByTaskname(String taskname);
    public long getStatusCountByTaskname(String taskname, int status);
    public long getStatusCountByTasknameAndType(String taskname, int status, String type);
    public long getStatusCountByTasknameAndType(String taskname, String type);

    public boolean isDeployNameExist(String taskname);
    public boolean isDeployNameAndTypeExist(String taskname, String type);

}
