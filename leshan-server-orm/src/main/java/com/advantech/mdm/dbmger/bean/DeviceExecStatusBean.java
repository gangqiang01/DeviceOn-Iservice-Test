package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.DeviceExecStatus;
import com.advantech.mdm.dbmger.intf.IDeviceExecStatusBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 5/28/19 2:05 PM
 * @description：action db function
 */
public class DeviceExecStatusBean implements IDeviceExecStatusBean {
    final private int UPGRADE_IS_RUNNING = 0;
    final private int UPGRADE_IS_FAIL = 1;
    final private int UPGRADE_IS_SUCCESS = 2;
    @Override
    public boolean insertStatus(DeviceExecStatus stat) {
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        if(null == stat) return false;
        try{
            Date dt = new Date();
            stat.setTs(dt.getTime());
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

    @Override
    public boolean deleteStatusByAeid(long aeid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceExecStatus as dus where dus.aeid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, aeid);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean] test delete exception" + ex.toString());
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
            String hql="delete DeviceExecStatus as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][deleteStatusAll] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusAllByType(String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceExecStatus as dus where dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0,type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean][deleteStatusAllByType]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][deleteStatusAllByType] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceExecStatus as dus where dus.deviceId=? and dus.taskname=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname, String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceExecStatus as dus where dus.deviceId=? and dus.taskname=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevId(String devid, String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceExecStatus as dus where dus.deviceId=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devid);
            query.setParameter(1, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean][deleteStatusByDevId]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][deleteStatusByDevId] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevIdArray(List<String> devArray, String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceExecStatus as dus where dus.deviceId in (:devIDs) and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameterList("devIDs", devArray);
            query.setParameter("type", type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceExecStatusBean][deleteStatusByDevIdArray]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][deleteStatusByDevIdArray]test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(DeviceExecStatus stat) {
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
            System.out.println("[DeviceExecStatusBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(String devID, String taskname, int status) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            Long time = dt.getTime();
            String hql="update DeviceExecStatus dus set dus.status=?"
                    +"where dus.deviceId=? and dus.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, status);
            query.setParameter(1, devID);
            query.setParameter(2, taskname);
            int ret=query.executeUpdate();
            if(ret > 0)
                nRet = true;
            else nRet = false;
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateBeginTs(String devID, String taskname) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            Long time = dt.getTime();
            String hql="update DeviceExecStatus dus set dus.tsBegin=?"
                    +"where dus.deviceId=? and dus.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, time);
            query.setParameter(1, devID);
            query.setParameter(2, taskname);
            int ret=query.executeUpdate();
            if(ret > 0)
                nRet = true;
            else nRet = false;
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][updateBeginTs] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public DeviceExecStatus[] getStatus() {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        DeviceExecStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus order by dus.ts desc").list();
            dusArray = (DeviceExecStatus[])list.toArray(new DeviceExecStatus[0]);
        }catch(Exception ex){
            dusArray = (DeviceExecStatus[])list.toArray(new DeviceExecStatus[0]);
            System.out.println("[DeviceExecStatusAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public DeviceExecStatus[] getStatus(String type) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        DeviceExecStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus  where dus.type=? order by dus.ts desc")
                    .setParameter(0, type).list();
            dusArray = (DeviceExecStatus[])list.toArray(new DeviceExecStatus[0]);
        }catch(Exception ex){
            dusArray = (DeviceExecStatus[])list.toArray(new DeviceExecStatus[0]);
            System.out.println("[DeviceExecStatus][getDeviceExecStatusByType] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public DeviceExecStatus getStatus(String devID, String taskname) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        DeviceExecStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.deviceId=? and dus.taskname=? order by dus.ts desc")
                    .setParameter(0, devID).setParameter(1, taskname).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getStatusByDevIDAndTaskname] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public DeviceExecStatus getStatus(String devID, String taskname, String target) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        DeviceExecStatus dus = null;
        if(null == devID || null == taskname|| target == null) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.deviceId=? and dus.taskname=? and dus.target=? order by dus.ts desc")
                    .setParameter(0, devID)
                    .setParameter(1, taskname)
                    .setParameter(2, target).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getStatusByDevIDAndTasknameAndTarget] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public List<DeviceExecStatus> getStatusByTaskname(String taskname) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        if(null == taskname || taskname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.taskname=? order by dus.ts desc")
                    .setParameter(0, taskname).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getDeviceExecStatusById] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public boolean isInstallTaskExist(String devID, String taskname) {
        boolean nRet = false;
        if(null == devID || devID.equals("") || null == taskname || taskname.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId=? and d.taskname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isInstallTaskExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isInstallTaskExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevExist(String devID) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isInstallDevExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isInstallDevExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevAndTypeExist(String devID, String type) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId=? and d.type=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, type);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isInstallDevAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isInstallDevAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevAndTypeAndTargetExist(String devID, String type, String target) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId=? and d.type=? and d.target=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, type);
            query.setParameter(2, target);
            query.setParameter(3, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isInstallDevAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isInstallDevAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }


    @Override
    public boolean isInstallDevExitAndFail(String devID, String taskname) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        if(null == taskname || taskname.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId=? and d.taskname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, UPGRADE_IS_FAIL);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isInstallDevExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isInstallDevExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<DeviceExecStatus> getStatusByDevid(String devid, String type) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        if(null == devid || devid.equals("") || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.deviceId=? and dus.type=? order by dus.ts desc")
                    .setParameter(0, devid)
                    .setParameter(1, type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getStatusByDevid] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceExecStatus> getStatusInDevIDArray(List<String> devIDArray, String type) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        if(null == devIDArray || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.deviceId in (:devIDs) and dus.type=:type order by dus.ts desc")
                    .setParameterList("devIDs", devIDArray)
                    .setParameter("type", type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getStatusInDevIDArray] exception" + ex.toString());
        }
        session.close();
        return null;
    }


    @Override
    public long getStatusCountByTaskname(String taskname, String type) {
        long ret = -1;
        if(null == taskname || taskname.equals("") ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.taskname=? and d.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][getStatusCountByTaskname] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByTaskname(String taskname, int status) {
        long ret = -1;
        if(null == taskname || taskname.equals("") ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.taskname=? and d.status=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][getStatusCountByTaskname] exception"+ status+":" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByTasknameAndType(String taskname, int status, String type) {
        long ret = -1;
        if(null == taskname || taskname.equals("") ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.taskname=? and d.status=? and d.type=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);
            query.setParameter(2, type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][getStatusCountByTasknameAndType] exception"+ status+":" + ex.toString());
        }
        session.close();
        return ret;
    }


    @Override
    public boolean isDeployNameExist(String taskname) {
        boolean nRet = false;
        if(null == taskname || taskname.equals(""))  return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isDeployNameExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isDeployNameExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isDeployNameAndTypeExist(String taskname, String type) {
        boolean nRet = false;
        if(null == taskname || taskname.equals(""))  return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.taskname=? and d.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, type);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceExecStatusBean][isDeployNameAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][isDeployNameAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<DeviceExecStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, String type) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        if(null == groupname || groupname.equals("")|| type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getStatusByPageInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceExecStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, List<Integer> statusList, String type) {
        List<DeviceExecStatus> list = new ArrayList<DeviceExecStatus>();
        if(null == groupname || groupname.equals("")|| type == null || type.equals("")|| statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<DeviceExecStatus>)session.createQuery("select dus from DeviceExecStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.status in (:statusList) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameterList("statusList", statusList)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceExecStatus][getStatusByPageInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type) {
        long ret = -1;
        if(null == groupname || groupname.equals("")|| type == null || type.equals("")|| statusList == null)
            return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.status in (:statusList) and d.type=(:type) ";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameterList("statusList", statusList);
            query.setParameter("type", type);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][getStatusCountByStatusInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountInGroup(String groupname, String type) {
        long ret = -1;
        if(null == groupname || groupname.equals("")|| type == null || type.equals(""))
            return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceExecStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.type=(:type)";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type",type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceExecStatusBean][getStatusCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }
}
