package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.PluginsStatus;

import java.util.List;

public interface IPluginsStatusBean {

	public boolean insertPluginsStatus(PluginsStatus stat);
	public PluginsStatus getStatus(String endpoint, String taskname);
	public boolean updateStatus(PluginsStatus stat);

	public List<PluginsStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit);
	public List<PluginsStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit, List<Integer> statusList);
	public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList);
	public long getStatusCountInGroup(String groupname);

	public boolean deleteStatusByDevIdArray(List<String>devIDArray);
	public boolean deleteStatusByPsid(long psid);

	public long getStatusCountByTaskname(String taskname);
	public long getStatusCountByTaskname(String taskname, int status);

	public boolean isExistByTaskname(String taskname);


}
