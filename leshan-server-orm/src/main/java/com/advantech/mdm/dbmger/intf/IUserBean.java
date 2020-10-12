package com.advantech.mdm.dbmger.intf;

import com.advantech.mdm.dbmger.entity.User;

public interface IUserBean {
	public boolean insertUser(User user);
	public boolean deleteUserByUserName(String name);
	public boolean deleteUserAndDepend(long uid);
	public boolean deleteUserAll();
	public boolean updateUser(User user);
	public User[] getUserAll();
	public User[] getUserAllByPage(int currentPage, int limit);
	public long getUserCount();
	public User getUserByUserName(String name);
	public User[] getUserByPageAndKeywords(String keywords, int currentPage, int limit);
	public long getUserCountByKeywords(String keywords);
}
