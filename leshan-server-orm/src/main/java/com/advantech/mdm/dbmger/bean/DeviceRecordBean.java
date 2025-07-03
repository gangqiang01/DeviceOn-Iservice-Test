package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.DeviceRecord;
import com.advantech.mdm.dbmger.intf.IDeviceRecordBean;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class DeviceRecordBean implements IDeviceRecordBean {
	@Override
	public boolean insertRecord(DeviceRecord dev){
		if(null == dev) return false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
	        session.save(dev);
	        tx.commit();
	        session.close();
			return true;
		}
		catch (Exception e){
			System.out.println(e.getMessage());
            e.printStackTrace();
			if(tx != null) tx.rollback();
			session.close();
			return false;
		}
	}
	@Override
	public boolean updateRecord(DeviceRecord dev){
		boolean nRet = false;
		if(dev == null)return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="select count(*) from DeviceRecord as d where d.id=:id";
			Query query=session.createQuery(hql).setParameter("id", dev.getId());
			long ret = (Long) query.uniqueResult();
			if(ret > 0){
				session.update(dev);
				tx.commit();
				nRet = true;
			}else nRet = false;
		}catch(Exception ex){
			nRet = false;
			System.out.println("[DeviceRecordBean][updateRecord] exception" + ex.toString());
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}
	@Override
	public DeviceRecord getRecordByDeviceId(String deviceId){
		List<DeviceRecord> list = new ArrayList<DeviceRecord>();
		DeviceRecord dev = null;
		if(StringUtils.isEmpty(deviceId))return dev;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<DeviceRecord>)session.createQuery("select d from DeviceRecord d where d.deviceId= :deviceId")
					.setParameter("deviceId", deviceId).list();
        	if(list.size()>0) dev = list.get(0);
        }catch(Exception ex){
          	System.out.println("[DeviceRecordBean][getRecordByDeviceId] exception" + ex.toString());
        }
        session.close();
		return dev;
	}

	@Override
	public boolean deleteByDeviceId(String deviceId){
		boolean nRet = false;
		if(null == deviceId || deviceId.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="delete DeviceRecord as d where d.deviceId=:deviceId";
			Query query=session.createQuery(hql);
			query.setParameter("deviceId", deviceId);
			int tmpValue = query.executeUpdate();
			System.out.println("[DeviceRecordBean]Result of query " + String.valueOf(tmpValue));
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			System.out.println("[DeviceRecordBean][deleteByDeviceId] test delete exception" + ex.toString());
			nRet = false;
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}
}
