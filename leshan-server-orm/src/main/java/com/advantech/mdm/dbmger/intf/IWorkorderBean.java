package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.Workorder;

public interface IWorkorderBean {
    public boolean insertStatus(Workorder stat);
    public boolean deleteStatusByWid(long wid);
    public boolean deleteStatusAll();
    public boolean updateStatus(Workorder stat);
    public Workorder[] getStatus();
    public Workorder getStatusByName(String name);
}
