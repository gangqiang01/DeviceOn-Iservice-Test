package com.advantech.mdm.dbmger.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.DeviceUpgradeStatus;
import com.advantech.mdm.dbmger.intf.IDeviceUpgradeStatusBean;

public class DeviceUpgradeStatusBean implements IDeviceUpgradeStatusBean{
	final private int UPGRADE_IS_RUNNING = 0;
	final private int UPGRADE_IS_FAIL = 1;
	final private int UPGRADE_IS_SUCCESS = 2;
	public boolean insertStatus(DeviceUpgradeStatus stat, long beginTs){
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		if(null == stat) return false;
		try{
			Date dt = new Date();
			stat.setTs(dt.getTime());
			stat.setTsBegin(beginTs);
	        session.save(stat);
	        tx.commit();
	        session.close();
		}
		catch (Exception e){
			if(tx != null) tx.rollback();
			session.close();
			return false;
		}
        return true;
	}

	public boolean deleteStatus(String devID, String dpName, String pkgType, String version){
		boolean nRet = false;
		if( null == devID || devID.equals("") || null == pkgType || pkgType.equals("") || null == version || version.equals("") || null == dpName || dpName.equals("")) return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
        	String hql="delete DeviceUpgradeStatus as dus where dus.deviceId=? and dus.deployName=? and dus.pkgType=? and dus.version=?";
        	Query query=session.createQuery(hql);
        	query.setParameter(0, devID);
        	query.setParameter(1, dpName);
        	query.setParameter(2, pkgType);
			query.setParameter(3, version);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[DeviceUpgradeStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
        	System.out.println("[DeviceUpgradeStatusBean] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}

	@Override
	public boolean deleteStatusAll() {
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="delete DeviceUpgradeStatus as dus ";
			Query query=session.createQuery(hql);
			int tmpValue = query.executeUpdate();
			System.out.println("[DeviceUpgradeStatusBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][deleteStatusAll]test delete exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	public boolean deleteStatusByDusid(long dusid){
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="delete DeviceUpgradeStatus as dus where dus.dusid=? ";
			Query query=session.createQuery(hql);
			query.setParameter(0, dusid);
			int tmpValue = query.executeUpdate();
			System.out.println("[DeviceUpgradeStatusBean]Result of query " + String.valueOf(tmpValue));
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean] test delete exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	@Override
	public boolean deleteStatusByDevId(String devid) {
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="delete DeviceUpgradeStatus as dus where dus.deviceId=? ";
			Query query=session.createQuery(hql);
			query.setParameter(0, devid);
			int tmpValue = query.executeUpdate();
			System.out.println("[DeviceUpgradeStatusBean][deleteStatusByDevId]Result of query " + String.valueOf(tmpValue));
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][deleteStatusByDevId]test delete exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	@Override
	public boolean deleteStatusByDevIdArray(List<String> devIDArray) {
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="delete DeviceUpgradeStatus as dus where dus.deviceId in (:devIDs)";
			Query query=session.createQuery(hql);
			query.setParameterList("devIDs", devIDArray);
			int tmpValue = query.executeUpdate();
			System.out.println("[DeviceUpgradeStatusBean][deleteStatusByDevIdArray]Result of query " + String.valueOf(tmpValue));
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][deleteStatusByDevIdArray]test delete exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	public boolean updateStatus(DeviceUpgradeStatus stat){
		boolean nRet = false;
		if(stat == null) return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			Date dt = new Date();
			stat.setTsEnd(dt.getTime());
			session.update(stat);
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus] test update exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	@Override
	public List<DeviceUpgradeStatus> getStatusByDevid(String devid) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(null == devid || devid.equals(""))
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId=? order by dus.ts desc")
					.setParameter(0, devid).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getStatusByDevid] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public List<DeviceUpgradeStatus> getStatusByDevidAndPage(String devid, int currentPage, int limit) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(devid == null||devid.equals(""))
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId=? order by dus.ts desc")
					.setParameter(0, devid)
					.setFirstResult(offset)
					.setMaxResults(limit).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getStatusByDevid] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public List<DeviceUpgradeStatus> getStatusByDevidAndPage(String devid, int currentPage, int limit, List<Integer> statusList) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(devid == null||devid.equals("")|| statusList == null )
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId=? and dus.updstatus in (:statusList) order by dus.ts desc")
					.setParameter(0, devid)
					.setParameterList("statusList",statusList)
					.setFirstResult(offset)
					.setMaxResults(limit).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getStatusByDevidAndPage] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public long getStatusCountByDevidAndStatus(String devid, List<Integer> statusList) {
		long ret = -1;
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(devid == null||devid.equals("")) return -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deviceId=? and d.updstatus in (:statusList)";
			Query query=session.createQuery(hql);
			query.setParameter(0, devid);
			query.setParameterList("statusList", statusList);

			ret = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][getStatusCountByDevidAndStatus] exception" + ex.toString());
		}
		session.close();
		return ret;
	}

	@Override
	public long getStatusCountByDevid(String devid) {
		long ret = -1;
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(devid == null||devid.equals("")) return -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deviceId=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, devid);

			ret = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][getStatusCountByDevid] exception" + ex.toString());
		}
		session.close();
		return ret;
	}

	@Override
	public List<DeviceUpgradeStatus> getStatusInGroup(String groupname) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(null == groupname|| groupname.equals(""))
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
					.setParameter("gname", groupname).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public List<DeviceUpgradeStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(null == groupname|| groupname.equals(""))
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
					.setParameter("gname", groupname)
					.setFirstResult(offset)
					.setMaxResults(limit).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getStatusInGroupByPage] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public List<DeviceUpgradeStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit, List<Integer> statusList) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();

		if(null == groupname|| groupname.equals("")|| statusList == null)
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.updstatus in (:statusList) order by dus.ts desc")
					.setParameter("gname", groupname)
					.setParameterList("statusList",statusList)
					.setFirstResult(offset)
					.setMaxResults(limit).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getStatusInGroupByPage] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList) {
		long ret = -1;
		if(null == groupname|| groupname.equals("")|| statusList == null) return -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.updstatus in (:statusList)";
			Query query=session.createQuery(hql);
			query.setParameter("gname", groupname);
			query.setParameterList("statusList", statusList);

			ret = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][getStatusCountByStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return ret;
	}

	@Override
	public long getStatusCountInGroup(String groupname) {
		long ret = -1;
		if(null == groupname|| groupname.equals("") ) return -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
			Query query=session.createQuery(hql);
			query.setParameter("gname", groupname);

			ret = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][getStatusCountInGroup] exception" + ex.toString());
		}
		session.close();
		return ret;
	}


	public boolean updateStatus(String devID, String dpName, String type, String version, int status, int updstatus, int errorcode){
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
			Date dt = new Date();
			Long time = dt.getTime();
        	String hql="update DeviceUpgradeStatus dus set dus.status=?,dus.updstatus=?, dus.errorCode=?, dus.tsEnd=? "
        				+"where dus.deviceId=? and dus.pkgType=? and dus.version=? and dus.deployName=?";
          	Query query=session.createQuery(hql);
          	query.setParameter(0, status);
			query.setParameter(1, updstatus);
			query.setParameter(2, errorcode);
			query.setParameter(3, time);
			query.setParameter(4, devID);
			query.setParameter(5, type);
			query.setParameter(6, version);
			query.setParameter(7, dpName);
          	int ret=query.executeUpdate();
          	if(ret > 0)
          		nRet = true;
          	else nRet = false;
				tx.commit();
      		nRet = true;
        }catch(Exception ex){
        	System.out.println("[DeviceUpgradeStatus] test update exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}
	public boolean updateBeginTs(String devID, String dpName, String type, String version){
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			Date dt = new Date();
			Long time = dt.getTime();
			String hql="update DeviceUpgradeStatus dus set dus.tsBegin=? "
					+"where dus.deviceId=? and dus.pkgType=? and dus.version=? and dus.deployName=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, time);
			query.setParameter(1, devID);
			query.setParameter(2, type);
			query.setParameter(3, version);
			query.setParameter(4, dpName);
			int ret=query.executeUpdate();
			if(ret > 0)
				nRet = true;
			else nRet = false;
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus] test update exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	public DeviceUpgradeStatus[] getStatus(){
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		DeviceUpgradeStatus[] dusArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus　order by dus.ts desc").list();
        	dusArray = (DeviceUpgradeStatus[])list.toArray(new DeviceUpgradeStatus[0]);
        }catch(Exception ex){
        	dusArray = (DeviceUpgradeStatus[])list.toArray(new DeviceUpgradeStatus[0]);
          	System.out.println("[DeviceUpgradeStatus][getDeviceUpgradeStatusAll] exception" + ex.toString());
        }
        session.close();
		return dusArray;
	}
	public DeviceUpgradeStatus getStatus(String devID, String dpName, String pkgType, String version){
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		DeviceUpgradeStatus dus = null;
		if(null == devID || null == pkgType || null == version || null == dpName) return dus;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession(); 
		try{
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId=? and dus.deployName=? and dus.pkgType=? and dus.version=? order by dus.ts desc")
					.setParameter(0, devID).setParameter(1, dpName).setParameter(2,pkgType).setParameter(3,version).list();
			if(list.size() > 0) dus = list.get(0);
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getDeviceUpgradeStatusById] exception" + ex.toString());
		}
		session.close();
		return dus;
	}

	@Override
	public DeviceUpgradeStatus getStatus(String devID, String dpName, String pkgType, String version, String target) {
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		DeviceUpgradeStatus dus = null;
		if(null == devID || null == pkgType || null == version || null == dpName) return dus;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.deviceId=? and dus.deployName=? and dus.pkgType=? and dus.version=? and dus.target=? order by dus.ts desc")
					.setParameter(0, devID)
					.setParameter(1, dpName)
					.setParameter(2,pkgType)
					.setParameter(3,version)
					.setParameter(4, target).list();
			if(list.size() > 0) dus = list.get(0);
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getDeviceUpgradeStatusById] exception" + ex.toString());
		}
		session.close();
		return dus;
	}

	public List<DeviceUpgradeStatus> getStatusByType(String pkgType){
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(null == pkgType || pkgType.equals(""))
			return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<DeviceUpgradeStatus>)session.createQuery("select dus from DeviceUpgradeStatus dus where dus.pkgType=? order by dus.ts desc")
					.setParameter(0, pkgType).list();
			return list;
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatus][getDeviceUpgradeStatusById] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	public boolean isDpnameExistAndFail(String clientEndpoint, String dpName){
		boolean nRet = false;
		if(null == dpName || dpName.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deployName=? and d.deviceId=? and d.updstatus=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, dpName);
			query.setParameter(1, clientEndpoint);
			query.setParameter(2, UPGRADE_IS_FAIL);
			long ret = (Long) query.uniqueResult();
			if(ret > 0)nRet = true;
			System.out.println("[DeviceUpgradeStatusBean][isDpnameExistAndFail] " + String.valueOf(ret));
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][isDpnameExistAndFail] exception" + ex.toString());
		}
		session.close();
		return nRet;
	}

	public boolean isDpnameExist(String dpName){
		boolean nRet = false;
		if(null == dpName || dpName.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deployName=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, dpName);
			long ret = (Long) query.uniqueResult();
			if(ret > 0)nRet = true;
			System.out.println("[DeviceUpgradeStatusBean][isDpnameExist] " + String.valueOf(ret));
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][isDpnameExist] exception" + ex.toString());
		}
		session.close();
		return nRet;
	}

	public boolean isDeployExist(String devID, String pkgType, String version){
		boolean nRet = false;
		if(null == devID || devID.equals("") || null == pkgType || pkgType.equals("") || null == version || version.equals("")) return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deviceId=? and d.pkgType=? and d.version=? and d.updstatus=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, devID);
			query.setParameter(1, pkgType);
			query.setParameter(2, version);
			query.setParameter(3, UPGRADE_IS_RUNNING);

			long ret = (Long) query.uniqueResult();
			if(ret > 0)nRet = true;
			System.out.println("[DeviceUpgradeStatusBean][isDeployExist] " + String.valueOf(ret));
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][isDeployExist] exception" + ex.toString());
		}
		session.close();
		return nRet;
	}

	public boolean isTypedDeployExist(String devID, String pkgType){
		boolean nRet = false;
		if(null == devID || devID.equals("") || null == pkgType || pkgType.equals("")) return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deviceId=? and d.pkgType=? and d.updstatus=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, devID);
			query.setParameter(1, pkgType);
			query.setParameter(2, UPGRADE_IS_RUNNING);

			long ret = (Long) query.uniqueResult();
			if(ret > 0)nRet = true;
			System.out.println("[DeviceUpgradeStatusBean][isTypedDeployExist] " + String.valueOf(ret));
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][isTypedDeployExist] exception" + ex.toString());
		}
		session.close();
		return nRet;
	}

	@Override
	public long getStatusCountByDeployName(String dpName) {
		long ret = -1;
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(null == dpName ) return -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deployName=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, dpName);

			ret = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][isTypedDeployExist] exception" + ex.toString());
		}
		session.close();
		return ret;
	}

	@Override
	public long getStatusCountByDeployName(String dpName, int status) {
		long ret = -1;
		List<DeviceUpgradeStatus> list = new ArrayList<DeviceUpgradeStatus>();
		if(null == dpName ) return -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from DeviceUpgradeStatus as d where d.deployName=? and d.updstatus=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, dpName);
			query.setParameter(1, status);

			ret = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[DeviceUpgradeStatusBean][isTypedDeployExist] exception" + ex.toString());
		}
		session.close();
		return ret;
	}
}
