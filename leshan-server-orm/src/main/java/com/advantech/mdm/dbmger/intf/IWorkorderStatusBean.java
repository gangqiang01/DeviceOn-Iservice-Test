package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.Workorder;
import com.advantech.mdm.dbmger.entity.WorkorderStatus;

import javax.validation.constraints.Max;
import java.security.PublicKey;
import java.util.List;

public interface IWorkorderStatusBean {
    public boolean insertStatus(WorkorderStatus stat);
    public boolean deleteStatusByWsid(long wsid);
    public boolean deleteStatusByWid(long wid);
    public boolean deleteStatusByWidAndDevId(long wid, String devId);
    public boolean deleteStatusByWidAndDevIdArray(long wid, List<String> devIDArray);
    public boolean deleteStatusAll();
    public boolean updateStatus(WorkorderStatus stat);
    public boolean updateBeginTs(String devID, String taskname, String pkgname, String version, String target);
    public boolean updateBeginTs(String devID, String taskname, String target);
    public WorkorderStatus[] getStatus();
    public WorkorderStatus getStatusByWsid(long wsid);
    public List<WorkorderStatus> getStatusByWid(long wid);
    public List<WorkorderStatus> getStatusByWdname(String wdname);
    public List<WorkorderStatus> getStatusByWidAndPage(long wid, int currentPage, int limit);
    public List<WorkorderStatus> getStatusByWidAndPage(long wid, int currentPage, int limit, List<Integer> statusList);
    public List<WorkorderStatus> getStatusByPageInWidAndDevId(long wid, String devId,int currentPage, int limit);
    public List<WorkorderStatus> getStatusByStatusAndPageInWidAndDevId(long wid, String devId, int currentPage, int limit, List<Integer>statusList);

    public List<WorkorderStatus> getStatusByPageInWidAndGroup(long wid, String groupname,int currentPage, int limit);
    public List<WorkorderStatus> getStatusByStatusAndPageInWidAndGroup(long wid, String groupname, int currentPage, int limit, List<Integer>statusList);
    public WorkorderStatus[] getRuningStatus();
    public boolean isDeployDevExist(String endpoint);
    public boolean isTasknameExist(String taskname);
    public WorkorderStatus getStatus(String clientEndpoint, String dpName, String pkgName, String version, String target);
    public WorkorderStatus getStatus(String clientEndpoint, String dpName, String target);
    public long getStatusCountByStatusInWd(long wid, List<Integer> statusList);
    public long getStatusCountInWd(long wid);
    public long getStatusCountByPageInWidAndDevId(long wid, String devId);
    public long getStatusCountByStatusAndPageInWidAndDevId(long wid, String devId, List<Integer>statusList);

    public long getStatusCountByPageInWidAndGroup(long wid, String groupname);
    public long getStatusCountByStatusAndPageInWidAndGroup(long wid, String groupname, List<Integer>statusList);


    public List<WorkorderStatus> getStatusByDevIdAndIsSupOffline(String clientEndpoint,int status, int errorcode);

}
