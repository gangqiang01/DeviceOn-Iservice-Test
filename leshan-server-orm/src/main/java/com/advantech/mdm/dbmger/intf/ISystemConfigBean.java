package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.SystemConfig;

import java.util.List;

public interface ISystemConfigBean {

    boolean add(SystemConfig systemConfig);

    boolean update(SystemConfig systemConfig);
    List<SystemConfig> getAll();
    List<SystemConfig> getSystemConfigByType(String type);
    SystemConfig getSystemConfigByTypeAndUsername(String type, String username);
    SystemConfig getSystemConfigById(int id);
    boolean deleteById(long id);
}
