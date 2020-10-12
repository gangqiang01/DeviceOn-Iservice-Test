package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.SolutionAppStatus;

import java.util.List;

public interface ISolutionAppStatusBean {
    public boolean insertStatus(SolutionAppStatus stat);
    public boolean deleteStatusBySasid(long sasid);
    public boolean deleteStatusAll();
    public boolean deleteStatusAllByType(String type);
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname, String type, String funcId, String target);
    public boolean deleteStatusByDevId(String devid, String type);
    public boolean deleteStatusByDevIdArray(List<String> devArray, String type);
    public boolean updateStatus(SolutionAppStatus stat);

    public SolutionAppStatus[] getStatus();
    public SolutionAppStatus[] getStatus(String type);

    public SolutionAppStatus getStatus(String devID, String taskname, String target, String type, String funcId);
    public List<SolutionAppStatus> getStatusByTaskname(String taskname);
;
    public boolean isDevAndTypeExistAndRunning(String devID, String type);
    public boolean isInstallDevExitAndFail(String devID, String taskname, String type, String funcId, String target);
    public List<SolutionAppStatus> getStatusByDevid(String devid, String type);
    public List<SolutionAppStatus> getStatusInDevIDArray(List<String> devArray, String type);
    public long getStatusCountByTaskname(String taskname);
    public long getStatusCountByTasknameAndType(String taskname, int status, String type);

    public boolean isDeployNameAndTypeExist(String taskname, String type);
    public List<SolutionAppStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, String type);
    public List<SolutionAppStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, List<Integer> statusList, String type);
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type);
    public long getStatusCountInGroup(String groupname, String type);

}
