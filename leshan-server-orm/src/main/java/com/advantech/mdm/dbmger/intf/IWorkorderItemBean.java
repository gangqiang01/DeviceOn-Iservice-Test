package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.WorkorderItem;

import java.util.List;

public interface IWorkorderItemBean {
    public boolean insertStatus(WorkorderItem stat);
    public boolean insertStatus(List<WorkorderItem> stats);
    public boolean deleteStatusByWiid(long wiid);
    public boolean deleteStatusAll();
    public boolean updateStatus(WorkorderItem stat);
    public WorkorderItem[] getStatus();
    public List<WorkorderItem> getStatusByWdname(String wdname);
    public List<WorkorderItem> getStatusByTargetAndWdname(String target, String wdname);
    public WorkorderItem getStatus(String target, long wid);
    public WorkorderItem getStatus(String pkgname, String target, long wid);
    public boolean isFilenameExitInWd(String filename, String target, long wid);
    public boolean isTargetExitInWd(String target, long wid);
    public boolean isPkgnameExitInWd(String pkgname, String target, long wid);
}
