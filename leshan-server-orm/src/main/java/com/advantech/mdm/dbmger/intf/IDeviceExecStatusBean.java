package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.DeviceExecStatus;
import java.util.List;

public interface IDeviceExecStatusBean {
    public boolean insertStatus(DeviceExecStatus stat);
    public boolean deleteStatusByAeid(long aisid);
    public boolean deleteStatusAll();
    public boolean deleteStatusAllByType(String type);
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname);
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname, String type);
    public boolean deleteStatusByDevId(String devid, String type);
    public boolean deleteStatusByDevIdArray(List<String>devArray, String type);
    public boolean updateStatus(DeviceExecStatus stat);
    public boolean updateStatus(String devID, String taskname, int status);
    public boolean updateBeginTs(String devID, String taskname);
    public DeviceExecStatus[] getStatus();
    public DeviceExecStatus[] getStatus(String type);
    public DeviceExecStatus getStatus(String devID, String taskname);
    public DeviceExecStatus getStatus(String devID, String taskname, String target);
    public List<DeviceExecStatus> getStatusByTaskname(String taskname);
    public boolean isInstallTaskExist(String devID, String taskname);
    public boolean isInstallDevExist(String devID);
    public boolean isInstallDevAndTypeExist(String devID, String type);
    public boolean isInstallDevAndTypeAndTargetExist(String devID, String type, String target);
    public boolean isInstallDevExitAndFail(String devID, String taskname);
    public List<DeviceExecStatus> getStatusByDevid(String devid, String type);
    public List<DeviceExecStatus> getStatusInDevIDArray(List<String>devArray, String type);
    public long getStatusCountByTaskname(String taskname, String type);
    public long getStatusCountByTaskname(String taskname, int status);
    public long getStatusCountByTasknameAndType(String taskname, int status, String type);

    public boolean isDeployNameExist(String taskname);
    public boolean isDeployNameAndTypeExist(String taskname, String type);
    public List<DeviceExecStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, String type);
    public List<DeviceExecStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, List<Integer> statusList, String type);
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type);
    public long getStatusCountInGroup(String groupname, String type);

}
