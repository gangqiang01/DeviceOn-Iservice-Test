package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.DeviceRecord;

public interface IDeviceRecordBean {
	public boolean insertRecord(DeviceRecord dev);
	public boolean updateRecord(DeviceRecord dev);
	public boolean deleteByDeviceId(String deviceId);
	public DeviceRecord getRecordByDeviceId(String endpoint);
}
