package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.DeviceInstallAppStatus;
import com.advantech.mdm.dbmger.intf.IDeviceInstallAppStatusBean;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.validator.constraints.URL;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 5/28/19 2:05 PM
 * @description：action db function
 */
public class DeviceInstallAppStatusBean implements IDeviceInstallAppStatusBean {
    final private int UPGRADE_IS_RUNNING = 0;
    final private int UPGRADE_IS_FAIL = 1;
    final private int UPGRADE_IS_SUCCESS = 2;
    @Override
    public boolean insertStatus(DeviceInstallAppStatus stat) {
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
    public boolean deleteStatusByAisid(long aisid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceInstallAppStatus as dus where dus.aisid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, aisid);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean] test delete exception" + ex.toString());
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
            String hql="delete DeviceInstallAppStatus as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusAll] test delete exception" + ex.toString());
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
            String hql="delete DeviceInstallAppStatus as dus where dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusAllByType]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusAllByType] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevId(String devId, String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceInstallAppStatus as dus where dus.deviceId=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devId);
            query.setParameter(1,type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevId]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevId] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevIdArray(List<String> devIDArray, String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceInstallAppStatus as dus where dus.deviceId in (:devIDs) and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameterList("devIDs", devIDArray);
            query.setParameter("type", type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevIdArray]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevIdArray] test delete exception" + ex.toString());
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
            String hql="delete DeviceInstallAppStatus as dus where dus.deviceId=? and dus.taskname=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevIDAndTaskname]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevIDAndTaskname] test delete exception" + ex.toString());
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
            String hql="delete DeviceInstallAppStatus as dus where dus.deviceId=? and dus.taskname=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevIDAndTaskname]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][deleteStatusByDevIDAndTaskname] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(DeviceInstallAppStatus stat) {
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
            System.out.println("[DeviceInstallAppStatusBean] test update exception" + ex.toString());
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
            String hql="update DeviceInstallAppStatus dus set dus.status=?"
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
            System.out.println("[DeviceInstallAppStatus] test update exception" + ex.toString());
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
            String hql="update DeviceInstallAppStatus dus set dus.tsBegin=?"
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
            System.out.println("[DeviceInstallAppStatus][updateBeginTs] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public DeviceInstallAppStatus[] getStatus() {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        DeviceInstallAppStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus order by dus.ts desc").list();
            dusArray = (DeviceInstallAppStatus[])list.toArray(new DeviceInstallAppStatus[0]);
        }catch(Exception ex){
            dusArray = (DeviceInstallAppStatus[])list.toArray(new DeviceInstallAppStatus[0]);
            System.out.println("[DeviceInstallAppStatusAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public DeviceInstallAppStatus[] getStatus(String type) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        DeviceInstallAppStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus  where dus.type=? order by dus.ts desc")
                    .setParameter(0, type).list();
            dusArray = (DeviceInstallAppStatus[])list.toArray(new DeviceInstallAppStatus[0]);
        }catch(Exception ex){
            dusArray = (DeviceInstallAppStatus[])list.toArray(new DeviceInstallAppStatus[0]);
            System.out.println("[DeviceInstallAppStatus][getDeviceUpgradeStatusByType] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public DeviceInstallAppStatus getStatus(String devID, String taskname, String pkgName, String version) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        DeviceInstallAppStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=? and dus.taskname=? and dus.pkgname=? and dus.versionname=? order by dus.ts desc")
                    .setParameter(0, devID).setParameter(1, taskname).setParameter(2, pkgName).setParameter(3, version).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceUpgradeStatus][getDeviceUpgradeStatusById] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public DeviceInstallAppStatus getStatus(String devID, String taskname, String pkgName, String version, String target) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        DeviceInstallAppStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            if(StringUtils.isBlank(version)){
                list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=? and dus.taskname=? and dus.pkgname=? and dus.target=?")
                        .setParameter(0, devID)
                        .setParameter(1, taskname)
                        .setParameter(2, pkgName)
                        .setParameter(3, target).list();
            }else{
                list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=? and dus.taskname=? and dus.pkgname=? and dus.versionname=? and dus.target=?")
                        .setParameter(0, devID)
                        .setParameter(1, taskname)
                        .setParameter(2, pkgName)
                        .setParameter(3, version)
                        .setParameter(4, target).list();
            }

            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceUpgradeStatus][getStatus] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public DeviceInstallAppStatus getStatus(String devID, String taskname, String target) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        DeviceInstallAppStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=? and dus.taskname=? and dus.target=? order by dus.ts desc")
                    .setParameter(0, devID)
                    .setParameter(1, taskname)
                    .setParameter(2, target).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceUpgradeStatus][getDeviceUpgradeStatusById] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusByTaskname(String taskname) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == taskname || taskname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.taskname=? order by dus.ts desc")
                    .setParameter(0, taskname).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getDeviceInstallAppStatusById] exception" + ex.toString());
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
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=? and d.taskname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isInstallTaskExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isInstallTaskExist] exception" + ex.toString());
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
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevExist] exception" + ex.toString());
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
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=? and d.type=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1,type);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevAndTypeAndPkgnameExist(String devID, String type, String pkgName) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=? and d.type=? and d.pkgname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1,type);
            query.setParameter(2, pkgName);
            query.setParameter(3, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevExitAndFail(String devID, String taskname) {
        boolean nRet = false;
        if(null == devID || devID.equals("")||
                null == taskname || taskname.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=? and d.taskname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, UPGRADE_IS_FAIL);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevExitAndFail(String devID, String taskname, String target) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ||
                null == taskname || taskname.equals("")||
                target == null || target.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=? and d.taskname=? and d.target=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2,target);
            query.setParameter(3, UPGRADE_IS_FAIL);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isInstallDevExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusByDevid(String devid, String type) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == devid || devid.equals("") || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=? and dus.type=? order by dus.ts desc")
                    .setParameter(0, devid)
                    .setParameter(1, type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getStatusByDevid] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == devid|| devid.equals("")|| type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=:devid and dus.type=:type order by dus.ts desc")
                    .setParameter("devid", devid)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getStatusByDevidAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit, List<Integer> statusList) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == devid|| devid.equals("") || type == null || type.equals("")||statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId=(:devid) and dus.type=:type and dus.status in (:statusList) order by dus.ts desc")
                    .setParameter("devid", devid)
                    .setParameter("type", type)
                    .setParameterList("statusList", statusList)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getStatusByDevidAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getStatusCountByDevidAndStatus(String devid, List<Integer> statusList, String type) {
        long ret = -1;
        if(null == type || type.equals("")|| devid == null||devid.equals("")|| statusList == null ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as dus where dus.deviceId=(:devid) and dus.type=:type and dus.status in (:statusList) ";
            Query query=session.createQuery(hql);
            query.setParameter("devid", devid);
            query.setParameter("type", type);
            query.setParameterList("statusList",statusList);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByDevidAndStatus] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByDevid(String devid, String type) {
        long ret = -1;
        if(null == type || type.equals("")|| devid == null||devid.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId=(:devid) and d.type=:type";
            Query query=session.createQuery(hql);
            query.setParameter("devid", devid);
            query.setParameter("type",type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByDevid] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusInDevIDArray(List<String> devIDArray, String type) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == devIDArray || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId in (:devIDs) and dus.type=:type order by dus.ts desc")
                    .setParameterList("devIDs", devIDArray)
                    .setParameter("type", type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getStatusInDevIDArray] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusInGroupByPage(String groupname, String type, int currentPage, int limit) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == groupname || type == null || groupname.equals("")|| type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getStatusInGroupByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceInstallAppStatus> getStatusInGroupByPage(String groupname, String type, int currentPage, int limit, List<Integer> statusList) {
        List<DeviceInstallAppStatus> list = new ArrayList<DeviceInstallAppStatus>();
        if(null == groupname || groupname.equals("")|| type == null || type.equals("")||statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<DeviceInstallAppStatus>)session.createQuery("select dus from DeviceInstallAppStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type and dus.status in (:statusList) order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setParameterList("statusList", statusList)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatus][getStatusInGroupByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type) {
        long ret = -1;
        if(null == type || type.equals("")|| groupname == null|| groupname.equals("")|| statusList == null ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type and dus.status in (:statusList) ";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type", type);
            query.setParameterList("statusList",statusList);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByStatusInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountInGroup(String groupname, String type) {
        long ret = -1;
        if(null == type || type.equals("")|| groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.type=:type";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type",type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }


    @Override
    public long getStatusCountByTaskname(String taskname) {
        long ret = -1;
        if(null == taskname || taskname.equals("") ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.taskname=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByTaskname] exception" + ex.toString());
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
            String hql="select count(*) from DeviceInstallAppStatus as d where d.taskname=? and d.status=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByTaskname] exception"+ status+":" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByTasknameAndType(String taskname, int status, String type) {
        long ret = -1;
        if(null == taskname || taskname.equals("")||
                type == null || type.equals("") ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.taskname=? and d.status=? and d.type=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);
            query.setParameter(2, type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByTasknameAndType] exception"+ status+":" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByTasknameAndType(String taskname, String type) {
        long ret = -1;
        if(null == taskname || taskname.equals("")||
        type == null || type.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceInstallAppStatus as d where d.taskname=? and d.type=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][getStatusCountByTasknameAndType] exception"+ taskname+":" + ex.toString());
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
            String hql="select count(*) from DeviceInstallAppStatus as d where d.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isDeployNameExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isDeployNameExist] exception" + ex.toString());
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
            String hql="select count(*) from DeviceInstallAppStatus as d where d.taskname=? and d.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, type);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceInstallAppStatusBean][isDeployNameAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceInstallAppStatusBean][isDeployNameAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }
}
