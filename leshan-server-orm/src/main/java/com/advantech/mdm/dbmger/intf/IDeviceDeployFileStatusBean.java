package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.DeviceDeployFileStatus;
import java.util.List;

public interface IDeviceDeployFileStatusBean {
    public boolean insertStatus(DeviceDeployFileStatus stat);
    public boolean deleteStatusByDfid(long dfid);
    public boolean deleteStatusAll();
    public boolean deleteStatusAllByType(String type);
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname);
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname, String type);
    public boolean deleteStatusByDevId(String devid, String type);
    public boolean deleteStatusByDevIdArray(List<String>devArray, String type);
    public boolean updateStatus(DeviceDeployFileStatus stat);
    public boolean updateStatus(String devID, String taskname, String filename, int status);
    public boolean updateBeginTs(String devID, String taskname, String filename);
    public DeviceDeployFileStatus[] getStatus();
    public DeviceDeployFileStatus[] getStatus(String type);
    public DeviceDeployFileStatus getStatus(String devID, String taskname);
    public DeviceDeployFileStatus getStatus(String devID, String taskname, String target, String filename);
    public List<DeviceDeployFileStatus> getStatusByTaskname(String taskname);
    public boolean isInstallTaskExist(String devID, String taskname);
    public boolean isInstallDevExist(String devID);
    public boolean isInstallDevAndTypeExist(String devID, String type);
    public boolean isInstallDevAndTypeAndFilenameExist(String devID, String type, String filename);
    public boolean isDeployDevAndTargetExist(String devID, String target);
    public boolean isInstallDevExitAndFail(String devID, String taskname, String filename);
    public List<DeviceDeployFileStatus> getStatusByDevid(String devid, String type);
    public List<DeviceDeployFileStatus> getStatusInGroup(String groupname, String type);
    public long getStatusCountByTaskname(String taskname);
    public long getStatusCountByTaskname(String taskname, int status);
    public long getStatusCountByTasknameAndType(String taskname, int status, String type);

    public boolean isDeployNameExist(String taskname);
    public boolean isDeployNameAndTypeExist(String taskname, String type);
    public List<DeviceDeployFileStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, String type);
    public List<DeviceDeployFileStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, List<Integer> statusList, String type);
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type);
    public long getStatusCountInGroup(String groupname, String type);

    public List<DeviceDeployFileStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit);
    public List<DeviceDeployFileStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit, List<Integer> statusList);
    public long getStatusCountByDevidAndStatus(String devid, List<Integer> statusList, String type);
    public long getStatusCountByDevid(String devid, String type);

}


