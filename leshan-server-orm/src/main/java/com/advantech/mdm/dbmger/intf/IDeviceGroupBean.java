package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.DeviceGroup;
import java.util.List;
public interface IDeviceGroupBean {

	public boolean insertDeviceGroup(DeviceGroup group);

	public boolean deleteDeviceGroupByName(String name);

	public boolean deleteDeviceGroupAll();

	public DeviceGroup[] getDeviceGroupAll();

	public DeviceGroup getDeviceGroupByName(String name);
	public DeviceGroup getDeviceGroupFieldsByName(String name);

	public boolean updateDeviceGroup(DeviceGroup group);

	public List<DeviceGroup> getDeviceGroupByType(String type);
	public List<DeviceGroup> getDeviceGroupByTypeList(List<String>  types);

}

