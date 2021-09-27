package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.DeviceDeployFileStatus;
import com.advantech.mdm.dbmger.intf.IDeviceDeployFileStatusBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 11/27/19 4:52 PM
 * @description：device deploy file status
 */
public class DeviceDeployFileStatusBean implements IDeviceDeployFileStatusBean {
    final private int UPGRADE_IS_RUNNING = 0;
    final private int UPGRADE_IS_FAIL = 1;
    final private int UPGRADE_IS_SUCCESS = 2;
    @Override
    public boolean insertStatus(DeviceDeployFileStatus stat) {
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
    public boolean deleteStatusByDfid(long dfid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete DeviceDeployFileStatus as dus where dus.dfid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, dfid);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean] test delete exception" + ex.toString());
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
            String hql="delete DeviceDeployFileStatus as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusAll] test delete exception" + ex.toString());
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
            String hql="delete DeviceDeployFileStatus as dus where dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0,type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusAllByType]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusAllByType] test delete exception" + ex.toString());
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
            String hql="delete DeviceDeployFileStatus as dus where dus.deviceId=? and dus.taskname=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean] test delete exception" + ex.toString());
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
            String hql="delete DeviceDeployFileStatus as dus where dus.deviceId=? and dus.taskname=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean] test delete exception" + ex.toString());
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
            String hql="delete DeviceDeployFileStatus as dus where dus.deviceId=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devid);
            query.setParameter(1, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusByDevId]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusByDevId] test delete exception" + ex.toString());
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
            String hql="delete DeviceDeployFileStatus as dus where dus.deviceId in (:devIDs) and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameterList("devIDs", devArray);
            query.setParameter("type", type);
            int tmpValue = query.executeUpdate();
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusByDevIdArray]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][deleteStatusByDevIdArray]test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(DeviceDeployFileStatus stat) {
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
            System.out.println("[DeviceDeployFileStatusBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(String devID, String taskname, String filename, int status) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            Long time = dt.getTime();
            String hql="update DeviceDeployFileStatus dus set dus.status=?"
                    +"where dus.deviceId=? and dus.taskname=? and dus.filename=?";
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
            System.out.println("[DeviceDeployFileStatus] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateBeginTs(String devID, String taskname, String filename) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            Long time = dt.getTime();
            String hql="update DeviceDeployFileStatus dus set dus.tsBegin=?"
                    +"where dus.deviceId=? and dus.taskname=? and dus.filename=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, time);
            query.setParameter(1, devID);
            query.setParameter(2, taskname);
            query.setParameter(3, filename);
            int ret=query.executeUpdate();
            if(ret > 0)
                nRet = true;
            else nRet = false;
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][updateBeginTs] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public DeviceDeployFileStatus[] getStatus() {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        DeviceDeployFileStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus order by dus.ts desc").list();
            dusArray = (DeviceDeployFileStatus[])list.toArray(new DeviceDeployFileStatus[0]);
        }catch(Exception ex){
            dusArray = (DeviceDeployFileStatus[])list.toArray(new DeviceDeployFileStatus[0]);
            System.out.println("[DeviceDeployFileStatusAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public DeviceDeployFileStatus[] getStatus(String type) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        DeviceDeployFileStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus  where dus.type=? order by dus.ts desc")
                    .setParameter(0, type).list();
            dusArray = (DeviceDeployFileStatus[])list.toArray(new DeviceDeployFileStatus[0]);
        }catch(Exception ex){
            dusArray = (DeviceDeployFileStatus[])list.toArray(new DeviceDeployFileStatus[0]);
            System.out.println("[DeviceDeployFileStatus][getDeviceDeployFileStatusByType] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public DeviceDeployFileStatus getStatus(String devID, String taskname) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        DeviceDeployFileStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId=? and dus.taskname=? order by dus.ts desc")
                    .setParameter(0, devID).setParameter(1, taskname).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByDevIDAndTaskname] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public DeviceDeployFileStatus getStatus(String devID, String taskname, String target, String filename) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        DeviceDeployFileStatus dus = null;
        if(null == devID || null == taskname|| target == null) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId=? and dus.taskname=? and dus.target=? and dus.filename=? order by dus.ts desc")
                    .setParameter(0, devID)
                    .setParameter(1, taskname)
                    .setParameter(2, target)
                    .setParameter(3, filename).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByDevIDAndTasknameAndTarget] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusByTaskname(String taskname) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == taskname || taskname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.taskname=? order by dus.ts desc")
                    .setParameter(0, taskname).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getDeviceDeployFileStatusById] exception" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=? and d.taskname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isInstallTaskExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isInstallTaskExist] exception" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevExist] exception" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=? and d.type=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, type);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevAndTypeAndFilenameExist(String devID, String type, String filename) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=? and d.target=? and d.filename=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, type);
            query.setParameter(2, filename);
            query.setParameter(3, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevAndTypeAndFilenameExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevAndTypeAndFilenameExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isDeployDevAndTargetExist(String devID, String target) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=? and d.target=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, target);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isDeployDevAndTargetExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isDeployDevAndTargetExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevExitAndFail(String devID, String taskname, String filename) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        if(null == taskname || taskname.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=? and d.taskname=? and d.status=? and d.filename=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, UPGRADE_IS_FAIL);
            query.setParameter(3, filename);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isInstallDevExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusByDevid(String devid, String type) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == devid || devid.equals("") || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId=? and dus.type=? order by dus.ts desc")
                    .setParameter(0, devid)
                    .setParameter(1, type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByDevid] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusInGroup(String groupname, String type) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == groupname||groupname.equals("") || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }


    @Override
    public long getStatusCountByTaskname(String taskname) {
        long ret = -1;
        if(null == taskname || taskname.equals("") ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.taskname=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountByTaskname] exception" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.taskname=? and d.status=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountByTaskname] exception"+ status+":" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.taskname=? and d.status=? and d.type=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);
            query.setParameter(2, type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountByTasknameAndType] exception"+ status+":" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isDeployNameExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isDeployNameExist] exception" + ex.toString());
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
            String hql="select count(*) from DeviceDeployFileStatus as d where d.taskname=? and d.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, type);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[DeviceDeployFileStatusBean][isDeployNameAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][isDeployNameAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, String type) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == groupname||groupname.equals("") || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByPageInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, List<Integer> statusList, String type) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == groupname||groupname.equals("") || type == null || type.equals("")|| statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.status in (:statusList) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameterList("statusList", statusList)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByPageInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type) {
        long ret = -1;
        if(null == groupname||groupname.equals("") || type == null || type.equals("")|| statusList == null)
            return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.status in (:statusList) and d.type=(:type) ";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameterList("statusList", statusList);
            query.setParameter("type", type);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountByStatusInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountInGroup(String groupname, String type) {
        long ret = -1;
        if(null == groupname||groupname.equals("") || type == null || type.equals(""))
            return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.type=(:type)";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type",type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == devid|| devid.equals("")|| type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId=(:devid) and dus.type=:type order by dus.ts desc")
                    .setParameter("devid", devid)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByDevidAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<DeviceDeployFileStatus> getStatusByDevidAndPage(String devid, String type, int currentPage, int limit, List<Integer> statusList) {
        List<DeviceDeployFileStatus> list = new ArrayList<DeviceDeployFileStatus>();
        if(null == devid|| devid.equals("") || type == null || type.equals("")|| statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<DeviceDeployFileStatus>)session.createQuery("select dus from DeviceDeployFileStatus dus where dus.deviceId=(:devid) and dus.type=:type  and dus.status in (:statusList) order by dus.ts desc")
                    .setParameter("devid", devid)
                    .setParameterList("statusList", statusList)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatus][getStatusByDevidAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getStatusCountByDevidAndStatus(String devid, List<Integer> statusList, String type) {
        long ret = -1;
        if(null == devid|| devid.equals("") || type == null || type.equals("")|| statusList == null)
            return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=(:devid) and d.status in (:statusList) and d.type=(:type) ";
            Query query=session.createQuery(hql);
            query.setParameter("devid", devid);
            query.setParameterList("statusList", statusList);
            query.setParameter("type", type);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountByDevidAndStatus] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByDevid(String devid, String type) {
        long ret = -1;
        if(null == devid|| devid.equals("") || type == null || type.equals(""))
            return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from DeviceDeployFileStatus as d where d.deviceId=(:devid) and d.type=(:type)";
            Query query=session.createQuery(hql);
            query.setParameter("devid", devid);
            query.setParameter("type",type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[DeviceDeployFileStatusBean][getStatusCountByDevid] exception" + ex.toString());
        }
        session.close();
        return ret;
    }
}
