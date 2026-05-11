package com.advantech.mdm.dbmger.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.advantech.mdm.dbmger.entity.DeviceGroup;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import org.hibernate.resource.transaction.spi.TransactionStatus;

public class ClientDeviceBean implements IClientDeviceBean{
	@Override
	public boolean insertClientDevice(ClientDevice dev) {
		if (dev == null) {
			return false;
		}

		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = null;
		Transaction tx = null;

		try {
			session = sessionFactory.openSession();
			tx = session.beginTransaction();

			session.save(dev);
			tx.commit();
			return true;

		} catch (Exception e) {
			if (tx != null) {
				try {
					tx.rollback();
				} catch (Exception ignored) {

				}
			}
			throw e;
		} finally {
			if (session != null && session.isOpen()) {
				session.close();
			}
		}
	}

	@Override
	public boolean isOnlineClientDeviceByEp(String endpoint) {
		boolean nRet = false;
		if(endpoint == null|| endpoint.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="select count(*) from ClientDevice as d where d.endpoint=? and d.isOnline=?";
			Query query=session.createQuery(hql)
					.setParameter(0, endpoint)
					.setParameter(1, true);
			long ret = (Long) query.uniqueResult();
			if(ret > 0) nRet = true;

		}catch(Exception ex){
			nRet = false;
			System.out.println("[ClientDeviceBean] test delete exception" + ex.toString());
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	@Override
	public boolean isExistClientDeviceByEp(String endpoint) {
		boolean nRet = false;
		if(endpoint == null|| endpoint.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="select count(*) from ClientDevice as d where d.endpoint=?";
			Query query=session.createQuery(hql)
					.setParameter(0, endpoint);
			long ret = (Long) query.uniqueResult();
			if(ret > 0) nRet = true;

		}catch(Exception ex){
			nRet = false;
			System.out.println("[ClientDeviceBean][isExistClientDeviceByEp] exception" + ex.toString());
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}

	@Override
	public boolean setOnlineClientDeviceByEp(String endpoint) {
		if (endpoint == null || endpoint.isEmpty()) {
			return false;
		}

		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = null;
		Transaction tx = null;

		try {
			session = sessionFactory.openSession();
			tx = session.beginTransaction();

			String hql =
					"update ClientDevice d set d.isOnline = :online where d.endpoint = :ep";

			int ret = session.createQuery(hql)
					.setParameter("online", true)
					.setParameter("ep", endpoint)
					.executeUpdate();

			tx.commit();          // ✅ 必须提交
			return ret > 0;

		} catch (Exception ex) {
			if (tx != null) {
				try {
					tx.rollback();
				} catch (Exception ignored) {
					// ignore rollback exception
				}
			}
			throw ex;              // ✅ 让上层感知失败

		} finally {
			if (session != null && session.isOpen()) {
				session.close();   // ✅ 保证连接归还
			}
		}
	}


	@Override
	public boolean setClientDeviceOnlineByEp(String endpoint, boolean isOnline) {
		if (endpoint == null || endpoint.isEmpty()) {
			return false;
		}

		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = null;
		Transaction tx = null;

		try {
			session = sessionFactory.openSession();
			tx = session.beginTransaction();

			String hql =
					"update ClientDevice d set d.isOnline = :online where d.endpoint = :ep";

			int ret = session.createQuery(hql)
					.setParameter("online", isOnline)
					.setParameter("ep", endpoint)
					.executeUpdate();

			tx.commit();
			return ret > 0;

		} catch (Exception ex) {
			if (tx != null) {
				try {
					if (tx.getStatus() != TransactionStatus.COMMITTED
							&& tx.getStatus() != TransactionStatus.ROLLED_BACK) {
						tx.rollback();
					}
				} catch (Exception rollbackEx) {
					// 忽略 rollback 异常
				}
			}
			throw ex;

		} finally {
			if (session != null && session.isOpen()) {
				session.close();
			}
		}
	}

	@Override
	public boolean deleteClientDeviceByEp(String endpoint){
		boolean nRet = false;
		if(null == endpoint || endpoint.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
        	String hql="delete ClientDevice as d where d.endpoint=?";
        	Query query=session.createQuery(hql);
        	query.setParameter(0, endpoint);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[ClientDeviceBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
        	System.out.println("[ClientDeviceBean] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}
	@Override
	public boolean deleteClientDeviceByReqID(String registrationId){
		boolean nRet = false;
		if(null == registrationId || registrationId.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="delete ClientDevice as d where d.registrationId=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, registrationId);
			int tmpValue = query.executeUpdate();
			System.out.println("[ClientDeviceBean]Result of query " + String.valueOf(tmpValue));
			tx.commit();
			nRet = true;
		}catch(Exception ex){
			nRet = false;
			System.out.println("[ClientDeviceBean] test delete exception" + ex.toString());
			if(tx != null) tx.rollback();
		}
		session.close();
		return nRet;
	}
	@Override
	public boolean deleteClientDeviceAll(){
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
        	String hql="delete from ClientDevice";
        	Query query=session.createQuery(hql);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[ClientDeviceBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
			nRet = false;
        	System.out.println("[ClientDeviceBean] test delete exception" + ex.toString());
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}
	@Override
	public boolean updateClientDevice(ClientDevice dev){
		boolean nRet = false;
		if(dev == null)return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
          	String hql="select count(*) from ClientDevice as d where d.cdid=?";
          	Query query=session.createQuery(hql).setParameter(0, dev.getCdid());
          	long ret = (Long) query.uniqueResult();
          	if(ret > 0){
          		session.update(dev);
          		tx.commit();
          		nRet = true;
          	}else nRet = false;
        }catch(Exception ex){
			nRet = false;
        	System.out.println("[ClientDeviceBean] test delete exception" + ex.toString());
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}

	@Override
	public List<DeviceGroup> getGroupsByEndpoint(String endpoint) {
		List<DeviceGroup> list = null;
		if(endpoint == null|| endpoint.equals("")) return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		try{
			String hql="select d.deviceGroups from ClientDevice as d where d.endpoint=?";
			Query query=session.createQuery(hql).setParameter(0, endpoint);
			list = query.list();

		}catch(Exception ex){
			System.out.println("[getGnameByEndpoint] test delete exception" + ex.toString());
			if(tx != null) tx.rollback();
		}
		session.close();
		return list;
	}

	@Override
	public ClientDevice[] getClientDeviceAll(){
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d order by d.registrationDate desc").list();
        	devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
        }catch(Exception ex){
        	devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
          	System.out.println("[ClientDeviceBean][getClientDeviceAll] exception" + ex.toString());
        }
        session.close();
		return devArray;
	}

    @Override
    public List<Object[]> getClientDeviceFieldAll() {
        List<Object[]> list = new ArrayList<Object[]>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = session.createQuery("select d.endpoint, d.devName, d.isOnline from ClientDevice d ").list();
        }catch(Exception ex){

            System.out.println("[ClientDeviceBean][getClientDeviceFieldAll] exception" + ex.toString());
        }
        session.close();
        return list;
    }

	@Override
	public List<Object[]> getClientDeviceFieldAllByGroup(String groupname) {
		List<Object[]> list = new ArrayList<Object[]>();
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = session.createQuery("select d.endpoint, d.devName, d.isOnline, d.os from ClientDevice d JOIN d.deviceGroups g where g.name=?")
					.setParameter(0, groupname).list();
		}catch(Exception ex){

			System.out.println("[ClientDeviceBean][getClientDeviceFieldAllByGroup] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
	public List<Object[]> getClientDeviceFieldAllByGroupAndOs(String gname, String os) {
		List<Object[]> list = new ArrayList<Object[]>();
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = session.createQuery("select d.endpoint, d.devName, d.isOnline, d.os from ClientDevice d JOIN d.deviceGroups g where g.name=? and d.os=?")
					.setParameter(0, gname)
					.setParameter(1, os).list();
		}catch(Exception ex){

			System.out.println("[ClientDeviceBean][getClientDeviceFieldAllByGroupAndOs] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
    public ClientDevice[] getClientDeviceAliveAll(){
        List<ClientDevice> list = new ArrayList<ClientDevice>();
        ClientDevice[] devArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.isOnline=? order by d.registrationDate desc").setBoolean(0, true).list();
            devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
        }catch(Exception ex){
            devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
            System.out.println("[ClientDeviceBean][getClientDeviceAll] exception" + ex.toString());
        }
        session.close();
        return devArray;
    }

	@Override
	public ClientDevice[] getClientDeviceAliveAllByGroup(String  gname) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		if(null == gname || "" == gname)return devArray;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where d.isOnline=? and g.name=? order by d.registrationDate desc")
					.setBoolean(0, true)
					.setParameter(1, gname).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
			System.out.println("[ClientDeviceBean][getClientDeviceAliveAllByGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public ClientDevice[] getClientDeviceAliveAllByGroupAndOs(String gname, String os) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		if(null == gname || "" == gname)return devArray;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where d.isOnline=? and g.name=? and d.os=? order by d.registrationDate desc")
					.setBoolean(0, true)
					.setParameter(1, gname)
					.setParameter(2, os).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
			System.out.println("[ClientDeviceBean][getClientDeviceAliveAllByGroupAndOs] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceAliveAllCountByGroup(String gname){
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice d JOIN d.deviceGroups g where d.isOnline=? and g.name=?";
			Query query=session.createQuery(hql)
					.setParameter(0, true)
					.setParameter(1, gname);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			ex.printStackTrace();
		}
		session.close();
		return resCnt;
	}

	@Override
	public long getDeviceStatusCountByGroup(String gname, long devicestatus){
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice d JOIN d.deviceGroups g where d.isOnline=? and g.name=? and d.deviceStatus=?";
			Query query=session.createQuery(hql)
					.setParameter(0, true)
					.setParameter(1, gname)
					.setParameter(2, devicestatus);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			ex.printStackTrace();
		}
		session.close();
		return resCnt;
	}

	@Override
	public List<ClientDevice> getClientDeviceAllByGroup(String gname) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		if(null == gname || "" == gname)return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.name=?")
					.setParameter(0, gname).list();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAllByGroup] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
	public List<ClientDevice> getClientDeviceAllByIthingsEnable(String ithingsEnable) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		if(null == ithingsEnable || "" == ithingsEnable)return list;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d  where  d.ithingsEnable=?")
					.setParameter(0, ithingsEnable).list();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAllByIthingsEnable] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
	public List<ClientDevice> getClientDeviceAllByIthingsEnableAndGroup(String ithingsEnable, String deviceGroup) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		if(null == ithingsEnable || "" == ithingsEnable)return list;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where d.ithingsEnable=? and g.name=?")
					.setParameter(0, ithingsEnable)
					.setParameter(1, deviceGroup).list();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAllByIthingsEnable] exception" + ex.toString());
		}
		session.close();
		return list;
	}

	@Override
	public long getClientDeviceAllCountByGroup(String gname){
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.name=?";
			Query query=session.createQuery(hql).setParameter(0, gname);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			ex.printStackTrace();
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice getClientDeviceByEp(String endpoint){
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice dev = null;
		if(null == endpoint || "" == endpoint)return dev;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.endpoint=?").setString(0, endpoint).list();
        	if(list.size()>0) dev = list.get(0);
        }catch(Exception ex){
          	System.out.println("[ClientDeviceBean][getClientDeviceByEp] exception" + ex.toString());
        }
        session.close();
		return dev;
	}

	@Override
	public ClientDevice getClientDeviceByIBmcId(String ibmcId) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice dev = null;
		if(null == ibmcId || "" == ibmcId)return dev;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.ibmcId=?").setString(0, ibmcId).list();
			if(list.size()>0) dev = list.get(0);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByIBmcId] exception" + ex.toString());
		}
		session.close();
		return dev;
	}

	@Override
	public ClientDevice getClientDeviceByEpWithException(String endpoint) throws Exception {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice dev = null;
		if(null == endpoint || "" == endpoint)return dev;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.endpoint=?").setString(0, endpoint).list();
		if(list.size()>0) dev = list.get(0);
		session.close();
		return dev;
	}

	@Override
	public ClientDevice getClientDeviceByRegID(String registrationId){
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice dev = null;
		if(null == registrationId || "" == registrationId)return dev;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.registrationId=?").setString(0, registrationId).list();
			if(list.size()>0) dev = list.get(0);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAll] exception" + ex.toString());
		}
		session.close();
		return dev;
	}

	@Override
	public ClientDevice getClientDeviceByDevname(String devname) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice dev = null;
		if(null == devname || "" == devname)return dev;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.devName=?")
					.setString(0, devname).list();
			if(list.size()>0) dev = list.get(0);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByDevname] exception" + ex.toString());
		}
		session.close();
		return dev;
	}

	@Override
	public ClientDevice[] getClientDeviceLikeName(String devname) {
		devname = devname.replaceAll("_", "\\\\_");
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		if(null == devname || "" == devname)return devArray;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.devName like ? order by d.registrationDate desc").setString(0, "%"+devname+"%").list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAll] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public ClientDevice[] getClientDeviceLikeNameInGroup(long gid, String devname) {
		devname = devname.replaceAll("_", "\\\\_");
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		if(null == devname || "" == devname)return devArray;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid=? and d.devName like ? order by d.registrationDate desc")
					.setParameter(0,gid )
					.setString(1, "%"+devname+"%").list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAll] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public ClientDevice[] getClientDeviceByStatus(boolean status) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.isOnline=? order by d.registrationDate desc")
					.setBoolean(0, status).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByStatus] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public ClientDevice[] getClientDeviceAll(String ordType, String ordSeq, int firstRes, int maxCnt){
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	ordType = ordType.toLowerCase();
        	ordSeq = ordSeq.toLowerCase();
        	if(ordType.equals("device_id"))
        		ordType = "deviceId";
        	String hql = "select d from ClientDevice d order by d."+ordType+" " + ordSeq;
          	//Query query = session.createQuery("select e from Event e where e.ts>=? order by e.ts asc").setParameter(0, ts);	
        	Query query = session.createQuery(hql);
        	if(maxCnt > 0){
        		query.setFirstResult(firstRes);
        		query.setMaxResults(maxCnt);
        	}
        	list = (List<ClientDevice>)query.list();
        	//list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d").list();
        	devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
        }catch(Exception ex){
        	devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
          	System.out.println("[ClientDeviceBean][getClientDeviceAll] exception" + ex.toString());
        }
        session.close();
		return devArray;
	}

	@Override
	public long getOnlineClientDeviceCount() {
		// TODO Auto-generated method stub
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
			String hql="select count(*) from ClientDevice as d where d.isOnline=?";
          	Query query=session.createQuery(hql).setParameter(0, true);
          	resCnt = (Long) query.uniqueResult();	
        }catch(Exception ex){
        }
        session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageInGroup(long gid, int currentPage, int limit) {

		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid = ? order by d.registrationDate desc")
					.setParameter(0, gid)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;

	}

	@Override
	public long getClientDeviceCountInGroup(long gid) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid = ?";
			Query query=session.createQuery(hql)
					.setParameter(0, gid);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
            System.out.println("[ClientDeviceBean][getClientDeviceCountInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndStatusInGroup(long gid, int currentPage, int limit, List<Boolean> statusList) {

		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid = ? and d.isOnline in (:statusList) order by d.registrationDate desc")
					.setParameter(0, gid)
					.setParameterList("statusList", statusList)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndKeywordsInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByStatusInGroup(long gid, List<Boolean> statusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid = ? and d.isOnline in (:statusList)";
			Query query=session.createQuery(hql)
					.setParameter(0, gid)
					.setParameterList("statusList",statusList);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
            System.out.println("[ClientDeviceBean][getClientDeviceCountByStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPage(int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d order by d.registrationDate desc")
			.setFirstResult(offset)//开始位置
			.setMaxResults(limit).list();//pagesize.list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPage] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCount() {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d";
			Query query=session.createQuery(hql);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
            System.out.println("[ClientDeviceBean][getClientDeviceCount] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public long getOnlineClientDeviceCountInGroup(long gid) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where d.isOnline=:isOnline and g.gid =:gid";
			Query query=session.createQuery(hql)
					.setBoolean("isOnline", true)
					.setParameter("gid", gid);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getOnlineClientDeviceCountInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public long getOnlineClientDeviceAbnormalStatusCount(long devicestatus) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.deviceStatus = ? and d.isOnline = ?";
			Query query=session.createQuery(hql)
					.setParameter(0, devicestatus)
					.setParameter(1, true);
			resCnt = (Long) query.uniqueResult();
//			System.out.print("count:"+resCnt);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceAbnormalCount] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public long getClientDevicesOsCount(String deviceos) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.os = ? ";
			Query query=session.createQuery(hql)
					.setParameter(0, deviceos);
			resCnt = (Long) query.uniqueResult();
//			System.out.print("count:"+resCnt);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDevicesOsCount] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndStatus(int currentPage, int limit, List<Boolean> statusList) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.isOnline in (:statusList) order by d.registrationDate desc")
					.setParameterList("statusList", statusList)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();//pagesize.list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndStatus] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByStatus(List<Boolean> statusList){
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.isOnline in (:statusList)";
			Query query=session.createQuery(hql).setParameterList("statusList", statusList);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
            System.out.println("[ClientDeviceBean][getClientDeviceCountByStatus] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndKeywords(String keywords, int currentPage, int limit) {
		keywords = keywords.replaceAll("_", "\\\\_");
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.devName like ? order by d.registrationDate desc")
					.setParameter(0, "%"+keywords+"%")
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndKeywords] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByKeywords(String keywords) {
        keywords = keywords.replaceAll("_", "\\\\_");
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.devName like ?";
			Query query=session.createQuery(hql).setParameter(0, "%"+keywords+"%");
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
            System.out.println("[ClientDeviceBean][getClientDeviceCountByKeywords] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndKeywordsInGroup(long gid, String keywords, int currentPage, int limit) {
		keywords = keywords.replaceAll("_", "\\\\_");
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where d.devName like ? and g.gid = ? order by d.registrationDate desc")
					.setParameter(0, "%"+keywords+"%")
					.setParameter(1, gid)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndKeywordsInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByKeywordsInGroup(long gid, String keywords) {
		long resCnt = 0;
        keywords = keywords.replaceAll("_", "\\\\_");
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where d.devName like ? and g.gid = ?";
			Query query=session.createQuery(hql)
					.setParameter(0, "%"+keywords+"%")
					.setParameter(1, gid);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
            System.out.println("[ClientDeviceBean][getClientDeviceCountByKeywordsInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public String getDevnameByDevId(String endpointId) {
		String devname = null;
		List<String> list = null;
		if(null == endpointId || "" == endpointId) return null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = session.createQuery("select d.devName from ClientDevice d where d.endpoint=?").setString(0, endpointId).list();
			devname = list.get(0);
			return devname;
		}catch(Exception ex){
			System.out.println("[DeviceGroupBean][getDevnameByDevId] exception" + ex.toString());
		}
		session.close();
		return null;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndOsInGroup(long gid, String os, int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid = ? and d.os=? order by d.registrationDate desc")
					.setParameter(0, gid)
					.setParameter(1, os)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndOsInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByOsInGroup(long gid, String os) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid = ? and d.os=?";
			Query query=session.createQuery(hql)
					.setParameter(0, gid)
					.setParameter(1, os);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByOsInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndOsAndStatusInGroup(long gid, String os, List<Boolean> statusList, int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid =:gid and d.isOnline in (:statusList) and d.os=:os order by d.registrationDate desc")
					.setParameter("gid", gid)
					.setParameterList("statusList", statusList)
					.setParameter("os", os)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndOsAndStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByOsAndStatusInGroup(long gid, String os, List<Boolean> statusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid =:gid and d.isOnline in (:statusList) and d.os=:os";
			Query query=session.createQuery(hql)
					.setParameter("gid", gid)
					.setParameterList("statusList",statusList)
					.setParameter("os", os);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByOsAndStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndOs(String os, int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.os=? order by d.registrationDate desc")
					.setParameter(0, os)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();//pagesize.list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndOs] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByOs(String os) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.os=?";
			Query query=session.createQuery(hql)
					.setParameter(0, os);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByOs] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndOsAndStatus(String os, List<Boolean> statusList, int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.isOnline in (:statusList) and d.os=:os order by d.registrationDate desc")
					.setParameterList("statusList", statusList)
					.setParameter("os", os)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();//pagesize.list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndOsAndStatus] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByOsAndStatus(String os, List<Boolean> statusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.isOnline in (:statusList) and d.os=:os ";
			Query query=session.createQuery(hql)
					.setParameterList("statusList", statusList)
					.setParameter("os", os);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByOsAndStatus] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}
@Override
	public ClientDevice[] getClientDeviceByPageAndHardwareStatusInGroup(long gid, int currentPage, int limit, List<Long> statusList) {

		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid = ? and d.hardwarestatus in (:statusList) and d.isOnline=:isOnline order by d.registrationDate desc")
					.setParameter(0, gid)
					.setParameterList("statusList", statusList)
					.setParameter("isOnline", true)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndHardwareStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByHardwareStatusInGroup(long gid, List<Long> statusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid = ? and d.isOnline=:isOnline and d.hardwarestatus in (:statusList)";
			Query query=session.createQuery(hql)
					.setParameter(0, gid)
					.setParameter("isOnline", true)
					.setParameterList("statusList",statusList);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByHardwareStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndSoftwareStatusInGroup(long gid, int currentPage, int limit, List<Long> statusList) {

		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid = ? and d.softwarestatus in (:statusList) and d.isOnline=:isOnline order by d.registrationDate desc")
					.setParameter(0, gid)
					.setParameterList("statusList", statusList)
					.setParameter("isOnline", true)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndSoftwareStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountBySoftwareStatusInGroup(long gid, List<Long> statusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid = ? and d.isOnline=:isOnline and d.softwarestatus in (:statusList)";
			Query query=session.createQuery(hql)
					.setParameter(0, gid)
					.setParameter("isOnline", true)
					.setParameterList("statusList",statusList);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountBySoftwareStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndOsAndBindStatusInGroup(long gid, String os, List<Boolean> bindStatusList, int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid =:gid and d.isBind in (:bindStatusList) and d.os=:os order by d.registrationDate desc")
					.setParameter("gid", gid)
					.setParameterList("bindStatusList", bindStatusList)
					.setParameter("os", os)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndOsAndBindStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByOsAndBindStatusInGroup(long gid, String os, List<Boolean> bindStatusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid =:gid and d.isBind in (:bindStatusList) and d.os=:os";
			Query query=session.createQuery(hql)
					.setParameter("gid", gid)
					.setParameterList("bindStatusList",bindStatusList)
					.setParameter("os", os);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByOsAndBindStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndOsAndBindStatus(String os, List<Boolean> bindStatusList, int currentPage, int limit) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.isBind in (:bindStatusList) and d.os=:os order by d.registrationDate desc")
					.setParameterList("bindStatusList", bindStatusList)
					.setParameter("os", os)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();//pagesize.list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndOsAndBindStatus] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByOsAndBindStatus(String os, List<Boolean> bindStatusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.isOnline in (:statusList) and d.os=:os ";
			Query query=session.createQuery(hql)
					.setParameterList("bindStatusList", bindStatusList)
					.setParameter("os", os);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByOsAndBindStatus] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}

	@Override
	public ClientDevice[] getClientDeviceByPageAndBindStatusInGroup(long gid, int currentPage, int limit, List<Boolean> bindStatusList) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		int offset = limit*(currentPage-1);
		try{
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d JOIN d.deviceGroups g where g.gid = ? and d.isBind in (:bindStatusList) order by d.registrationDate desc")
					.setParameter(0, gid)
					.setParameterList("bindStatusList", bindStatusList)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndBindStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByBindStatusInGroup(long gid, List<Boolean> bindStatusList) {
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d JOIN d.deviceGroups g where g.gid = ? and d.isBind in (:bindStatusList)";
			Query query=session.createQuery(hql)
					.setParameter(0, gid)
					.setParameterList("bindStatusList",bindStatusList);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByBindStatusInGroup] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}


	@Override
	public ClientDevice[] getClientDeviceByPageAndBindStatus(int currentPage, int limit, List<Boolean> bindStatusList) {
		List<ClientDevice> list = new ArrayList<ClientDevice>();
		ClientDevice[] devArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			int offset = limit*(currentPage-1);
			list = (List<ClientDevice>)session.createQuery("select d from ClientDevice d where d.isBind in (:bindStatusList) order by d.registrationDate desc")
					.setParameterList("bindStatusList", bindStatusList)
					.setFirstResult(offset)//开始位置
					.setMaxResults(limit).list();//pagesize.list();
			devArray = (ClientDevice[])list.toArray(new ClientDevice[0]);
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceByPageAndBindStatus] exception" + ex.toString());
		}
		session.close();
		return devArray;
	}

	@Override
	public long getClientDeviceCountByBindStatus(List<Boolean> bindStatusList){
		long resCnt = 0;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			String hql="select count(*) from ClientDevice as d where d.isBind in (:bindStatusList)";
			Query query=session.createQuery(hql).setParameterList("bindStatusList", bindStatusList);
			resCnt = (Long) query.uniqueResult();
		}catch(Exception ex){
			System.out.println("[ClientDeviceBean][getClientDeviceCountByBindStatus] exception" + ex.toString());
		}
		session.close();
		return resCnt;
	}
}
