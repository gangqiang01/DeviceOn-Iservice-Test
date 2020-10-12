package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.SolutionAppStatus;
import com.advantech.mdm.dbmger.intf.ISolutionAppStatusBean;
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
public class SolutionAppStatusBean implements ISolutionAppStatusBean {
    final private int UPGRADE_IS_RUNNING = 0;
    final private int UPGRADE_IS_FAIL = 1;
    final private int UPGRADE_IS_SUCCESS = 2;
    @Override
    public boolean insertStatus(SolutionAppStatus stat) {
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
    public boolean deleteStatusBySasid(long sasid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete SolutionAppStatus as dus where dus.sasid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, sasid);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean] test delete exception" + ex.toString());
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
            String hql="delete SolutionAppStatus as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppStatusBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][deleteStatusAll] test delete exception" + ex.toString());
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
            String hql="delete SolutionAppStatus as dus where dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0,type);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppStatusBean][deleteStatusAllByType]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][deleteStatusAllByType] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByDevIDAndTaskname(String devID, String taskname, String type, String funcId, String target) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete SolutionAppStatus as dus where dus.deviceId=? and dus.taskname=? and dus.type=? and dus.funcId=? and dus.target=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, type);
            query.setParameter(3, funcId);
            query.setParameter(4, target);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean] test delete exception" + ex.toString());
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
            String hql="delete SolutionAppStatus as dus where dus.deviceId=? and dus.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devid);
            query.setParameter(1, type);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppStatusBean][deleteStatusByDevId]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][deleteStatusByDevId] test delete exception" + ex.toString());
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
            String hql="delete SolutionAppStatus as dus where dus.deviceId in (:devIDs) and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameterList("devIDs", devArray);
            query.setParameter("type", type);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppStatusBean][deleteStatusByDevIdArray]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][deleteStatusByDevIdArray]test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(SolutionAppStatus stat) {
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
            System.out.println("[SolutionAppStatusBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public SolutionAppStatus[] getStatus() {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        SolutionAppStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus order by dus.ts desc").list();
            dusArray = (SolutionAppStatus[])list.toArray(new SolutionAppStatus[0]);
        }catch(Exception ex){
            dusArray = (SolutionAppStatus[])list.toArray(new SolutionAppStatus[0]);
            System.out.println("[SolutionAppStatusAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public SolutionAppStatus[] getStatus(String type) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        SolutionAppStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus  where dus.type=? order by dus.ts desc")
                    .setParameter(0, type).list();
            dusArray = (SolutionAppStatus[])list.toArray(new SolutionAppStatus[0]);
        }catch(Exception ex){
            dusArray = (SolutionAppStatus[])list.toArray(new SolutionAppStatus[0]);
            System.out.println("[SolutionAppStatus][getSolutionAppStatusByType] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public SolutionAppStatus getStatus(String devID, String taskname, String target, String type, String funcId) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        SolutionAppStatus dus = null;
        if(null == devID || null == taskname|| target == null) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus where dus.deviceId=? and dus.taskname=? and dus.target=? and dus.type=? and dus.funcId=?")
                    .setParameter(0, devID)
                    .setParameter(1, taskname)
                    .setParameter(2, target)
                    .setParameter(3, type)
                    .setParameter(4, funcId).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[SolutionAppStatus][getStatusByDevIDAndTasknameAndTarget] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public List<SolutionAppStatus> getStatusByTaskname(String taskname) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        if(null == taskname || taskname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus where dus.taskname=? order by dus.ts desc")
                    .setParameter(0, taskname).list();
            return list;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatus][getSolutionAppStatusById] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public boolean isDevAndTypeExistAndRunning(String devID, String type) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from SolutionAppStatus as d where d.deviceId=? and d.type=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, type);
            query.setParameter(2, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;

        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][isInstallDevAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isInstallDevExitAndFail(String devID, String taskname, String type, String funcId, String target) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        if(null == taskname || taskname.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from SolutionAppStatus as d where d.deviceId=? and d.taskname=? and d.type=? and d.funcId=? and d.target=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, taskname);
            query.setParameter(2, type);
            query.setParameter(3, funcId);
            query.setParameter(4, target);
            query.setParameter(5, UPGRADE_IS_FAIL);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[SolutionAppStatusBean][isInstallDevExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][isInstallDevExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<SolutionAppStatus> getStatusByDevid(String devid, String type) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        if(null == devid || devid.equals("") || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus where dus.deviceId=? and dus.type=? order by dus.ts desc")
                    .setParameter(0, devid)
                    .setParameter(1, type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatus][getStatusByDevid] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<SolutionAppStatus> getStatusInDevIDArray(List<String> devIDArray, String type) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        if(null == devIDArray || type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus where dus.deviceId in (:devIDs) and dus.type=:type order by dus.ts desc")
                    .setParameterList("devIDs", devIDArray)
                    .setParameter("type", type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatus][getStatusInDevIDArray] exception" + ex.toString());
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
            String hql="select count(*) from SolutionAppStatus as d where d.taskname=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][getStatusCountByTaskname] exception" + ex.toString());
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
            String hql="select count(*) from SolutionAppStatus as d where d.taskname=? and d.status=? and d.type=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);
            query.setParameter(2, type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][getStatusCountByTasknameAndType] exception"+ status+":" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public boolean isDeployNameAndTypeExist(String taskname, String type) {
        boolean nRet = false;
        if(null == taskname || taskname.equals(""))  return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from SolutionAppStatus as d where d.taskname=? and d.type=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, type);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[SolutionAppStatusBean][isDeployNameAndTypeExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][isDeployNameAndTypeExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public List<SolutionAppStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, String type) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        if(null == groupname || groupname.equals("")|| type == null || type.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatus][getStatusByPageInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<SolutionAppStatus> getStatusByPageInGroup(String groupname, int currentPage, int limit, List<Integer> statusList, String type) {
        List<SolutionAppStatus> list = new ArrayList<SolutionAppStatus>();
        if(null == groupname || groupname.equals("")|| type == null || type.equals("")|| statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<SolutionAppStatus>)session.createQuery("select dus from SolutionAppStatus dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.status in (:statusList) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameterList("statusList", statusList)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[SolutionAppStatus][getStatusByPageInGroup] exception" + ex.toString());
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
            String hql="select count(*) from SolutionAppStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.status in (:statusList) and d.type=(:type) ";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameterList("statusList", statusList);
            query.setParameter("type", type);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][getStatusCountByStatusInGroup] exception" + ex.toString());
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
            String hql="select count(*) from SolutionAppStatus as d where d.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and d.type=(:type)";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type",type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[SolutionAppStatusBean][getStatusCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }
}
