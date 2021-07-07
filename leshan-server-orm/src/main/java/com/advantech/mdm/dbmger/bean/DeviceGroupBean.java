package com.advantech.mdm.dbmger.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.advantech.mdm.dbmger.entity.ClientDevice;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;

public class DeviceGroupBean implements IDeviceGroupBean{
	@Override
	public boolean insertDeviceGroup(DeviceGroup group){
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		if(null == group) return false;
		try{
			Date dt = new Date();
			group.setTs(dt.getTime());
	        session.save(group);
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

	@Override
	public boolean updateDeviceGroup(DeviceGroup deviceGroup){
		boolean nRet = false;
		if(deviceGroup == null)return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="select count(*) from DeviceGroup as g where g.gid=?";
			Query query=session.createQuery(hql).setParameter(0, deviceGroup.getGid());
			long ret = (Long) query.uniqueResult();
			if(ret > 0){
				session.update(deviceGroup);
				tx.commit();
				nRet = true;
			}else nRet = false;
		}catch(Exception ex){
			System.out.println("[DeviceGroupBean][updateDeviceGroup] test update exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
			session.close();
			return nRet;
		}
		session.close();
		return nRet;
	}

	@Override
	public List<DeviceGroup> getDeviceGroupByType(String type) {
		List<DeviceGroup> list = new ArrayList<DeviceGroup>();
		if(null == type || "" == type) return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<DeviceGroup>)session.createQuery("select d from DeviceGroup d where d.type=?")
					.setString(0, type).list();

		}catch(Exception ex){
			System.out.println("[DeviceGroupBean][getDeviceGroupByType] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
	public List<DeviceGroup> getDeviceGroupByTypeList(List<String>  types) {
		List<DeviceGroup> list = new ArrayList<DeviceGroup>();
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<DeviceGroup>)session.createQuery("select d from DeviceGroup d where d.type in (:types)")
					.setParameterList("types", types).list();

		}catch(Exception ex){
			System.out.println("[getDeviceGroup][getDeviceGroupByTypeList] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
	public boolean deleteDeviceGroupByName(String name){
		boolean nRet = false;
		if(null == name || name.equals("")) return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
        	String hql="delete DeviceGroup as d where d.name=?";
        	Query query=session.createQuery(hql);
        	query.setParameter(0, name);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[DeviceGroupBean][deleteDeviceGroupByName]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
        	System.out.println("[DeviceGroupBean][deleteDeviceGroupByName] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        	session.close();
        	return nRet;
        }
        session.close();
		return nRet;
	}
	@Override
	public boolean deleteDeviceGroupAll(){
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
        	String hql="delete from DeviceGroup";
        	Query query=session.createQuery(hql);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[DeviceGroupBean][deleteDeviceGroupAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
        	System.out.println("[DeviceGroupBean][deleteDeviceGroupAll] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        	session.close();
			return nRet;
        }
        session.close();
		return nRet;
	}
	
	@Override
	public DeviceGroup[] getDeviceGroupAll(){
		List<DeviceGroup> list = new ArrayList<DeviceGroup>();
		DeviceGroup[] groupArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<DeviceGroup>)session.createQuery("select d from DeviceGroup d").list();
        	groupArray = (DeviceGroup[])list.toArray(new DeviceGroup[0]);
        }catch(Exception ex){
        	groupArray = (DeviceGroup[])list.toArray(new DeviceGroup[0]);
          	System.out.println("[DeviceGroupBean][getDeviceGroupAll] exception" + ex.toString());
        }
        session.close();
		return groupArray;
	}
	@Override
	public DeviceGroup getDeviceGroupByName(String name){
		List<DeviceGroup> list = new ArrayList<DeviceGroup>();
		DeviceGroup group = null;
		if(null == name || "" == name) return group;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<DeviceGroup>)session.createQuery("select d from DeviceGroup d where d.name=?").setString(0, name).list();
        	if(list.size()>0) group = list.get(0);
        }catch(Exception ex){
          	System.out.println("[DeviceGroupBean][getDeviceGroupByName] exception" + ex.toString());
        }
        session.close();
		return group;
	}

	@Override
	public DeviceGroup getDeviceGroupFieldsByName(String name) {
		List<Object[]> list = null;
		DeviceGroup group = null;
		if(null == name || "" == name) return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = session.createQuery("select d.gid, d.name, d.description from DeviceGroup d where d.name=?").setString(0, name).list();
			Object[] groupInfo = list.get(0);
			if(groupInfo.length == 0){
				return null;
			}
			group = new DeviceGroup(Long.valueOf(String.valueOf(groupInfo[0])), String.valueOf(groupInfo[1]));
			group.setDescription(String.valueOf(groupInfo[2]));
		}catch(Exception ex){
			System.out.println("[DeviceGroupBean][getDeviceGroupFieldsByName] exception" + ex.toString());
		}
		session.close();
		return group;
	}
}
