package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.WorkorderStatus;
import com.advantech.mdm.dbmger.intf.IWorkorderStatusBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 8/7/19 1:51 PM
 * @description：WorkorderStatusBean
 */
public class WorkorderStatusBean implements IWorkorderStatusBean {
    final private int UPGRADE_IS_RUNNING = 0;
    final private int UPGRADE_IS_FAIL = 1;
    final private int UPGRADE_IS_SUCCESS = 2;
    final private int UPGRADE_IS_WAITING = 3;
    @Override
    public boolean insertStatus(WorkorderStatus stat) {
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
    public boolean deleteStatusByWsid(long wsid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete WorkorderStatus as dus where dus.wsid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, wsid);
            int tmpValue = query.executeUpdate();
//            System.out.println("[WorkorderStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByWid(long wid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete WorkorderStatus as dus where dus.workorder.wid=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid);
            int tmpValue = query.executeUpdate();
//            System.out.println("[WorkorderStatusBean][deleteStatusByWdname]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][deleteStatusByWdname] delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;

    }

    @Override
    public boolean deleteStatusByWidAndDevId(long wid, String devId) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete WorkorderStatus as dus where dus.workorder.wid=? and dus.deviceId=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid)
                    .setParameter(1,devId);
            int tmpValue = query.executeUpdate();
//            System.out.println("[WorkorderStatusBean][deleteStatusByWidAndDevId]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][deleteStatusByWidAndDevId] delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByWidAndDevIdArray(long wid, List<String> devIDArray) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete WorkorderStatus as dus where dus.workorder.wid=? and dus.deviceId in (:devIDs)";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid)
                    .setParameterList("devIDs",devIDArray);
            int tmpValue = query.executeUpdate();
//            System.out.println("[WorkorderStatusBean][deleteStatusByWidAndDevIdArray]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][deleteStatusByWidAndDevIdArray] delete exception" + ex.toString());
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
            String hql="delete WorkorderStatus as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
//            System.out.println("[WorkorderStatusBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][deleteStatusAll] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(WorkorderStatus stat) {
        boolean nRet = false;
        if(stat == null) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            session.update(stat);
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateBeginTs(String devID, String taskname, String pkgname, String version, String target) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            Long time = dt.getTime();
            String hql="update WorkorderStatus dus set dus.tsBegin=?"
                    +"where dus.deviceId=? and dus.taskname=? and dus.pkgname=? and dus.versionname=? and dus.target=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, time);
            query.setParameter(1, devID);
            query.setParameter(2, taskname);
            query.setParameter(3, pkgname);
            query.setParameter(4, version);
            query.setParameter(5, target);
            int ret=query.executeUpdate();
            if(ret > 0)
                nRet = true;
            else nRet = false;
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][updateBeginTs] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateBeginTs(String devID, String taskname, String target) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            Long time = dt.getTime();
            String hql="update WorkorderStatus dus set dus.tsBegin=?"
                    +"where dus.deviceId=? and dus.taskname=? and  dus.target=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, time);
            query.setParameter(1, devID);
            query.setParameter(2, taskname);
            query.setParameter(3, target);
            int ret=query.executeUpdate();
            if(ret > 0)
                nRet = true;
            else nRet = false;
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][updateBeginTs] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public WorkorderStatus[] getStatus() {
        List<WorkorderStatus> list = new ArrayList<WorkorderStatus>();
        WorkorderStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus order by dus.ts desc").list();
            dusArray = (WorkorderStatus[])list.toArray(new WorkorderStatus[0]);
        }catch(Exception ex){
            dusArray = (WorkorderStatus[])list.toArray(new WorkorderStatus[0]);
            System.out.println("[WorkorderStatusAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public WorkorderStatus getStatusByWsid(long wsid) {
        List<WorkorderStatus> list = new ArrayList<WorkorderStatus>();
        WorkorderStatus dus = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.wsid=? order by dus.ts desc")
                    .setParameter(0, wsid).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByWsid] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public List<WorkorderStatus> getStatusByWid(long wid) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? order by dus.ts desc")
                    .setParameter(0, wid).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByWid] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderStatus> getStatusByWdname(String wdname) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.name=?")
                    .setParameter(0, wdname).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByWdname] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderStatus> getStatusByWidAndPage(long wid, int currentPage, int limit) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? order by dus.ts desc")
                    .setParameter(0, wid)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByWid] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderStatus> getStatusByWidAndPage(long wid, int currentPage, int limit, List<Integer> statusList) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? and dus.status in (:statusList) order by dus.ts desc")
                    .setParameter(0, wid)
                    .setParameterList("statusList",statusList)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByWid] exception" + ex.toString());
        }
        session.close();
        return list;
    }

@Override
    public List<WorkorderStatus> getStatusByPageInWidAndDevId(long wid, String devId, int currentPage, int limit) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? and dus.deviceId=? order by dus.ts desc")
                    .setParameter(0, wid)
                    .setParameter(1, devId)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByPageInWidAndDevId] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderStatus> getStatusByStatusAndPageInWidAndDevId(long wid, String devId, int currentPage, int limit, List<Integer> statusList) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? and dus.deviceId=? and dus.status in (:statusList) order by dus.ts desc")
                    .setParameter(0, wid)
                    .setParameter(1, devId)
                    .setParameterList("statusList",statusList)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByStatusAndPageInWidAndDevId] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderStatus> getStatusByPageInWidAndGroup(long wid, String groupname, int currentPage, int limit) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? and dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
                    .setParameter(0, wid)
                    .setParameter("gname", groupname)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByPageInWidAndDevIdArray] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderStatus> getStatusByStatusAndPageInWidAndGroup(long wid, String groupname, int currentPage, int limit, List<Integer> statusList) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.workorder.wid=? and dus.status in (:statusList) and dus.deviceId in " +
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
                    .setParameter(0, wid)
                    .setParameterList("statusList",statusList)
                    .setParameter("gname", groupname)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByStatusAndPageInWidAndDevIdArray] exception" + ex.toString());
        }
        session.close();
        return list;
    }


    @Override
    public WorkorderStatus[] getRuningStatus() {
        List<WorkorderStatus> list = new ArrayList<WorkorderStatus>();
        WorkorderStatus[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.status=?")
                    .setParameter(0, UPGRADE_IS_RUNNING).list();
            dusArray = (WorkorderStatus[])list.toArray(new WorkorderStatus[0]);
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getRuningStatus] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public boolean isDeployDevExist(String devID) {
        boolean nRet = false;
        if(null == devID || devID.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.deviceId=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, devID);
            query.setParameter(1, UPGRADE_IS_RUNNING);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[[WorkorderStatusBean][isInstallDevExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[[WorkorderStatusBean][isInstallDevExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isTasknameExist(String taskname) {
        boolean nRet = false;
        if(null == taskname || taskname.equals("") ) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[[WorkorderStatusBean][isTasknameExist] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[[WorkorderStatusBean][isTasknameExist] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public WorkorderStatus getStatus(String devID, String taskname, String pkgName, String version, String target) {
        List<WorkorderStatus> list = new ArrayList<WorkorderStatus>();
        WorkorderStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.deviceId=? and dus.taskname=? and dus.pkgname=? and dus.versionname=? and dus.target=? order by dus.ts desc")
                    .setParameter(0, devID)
                    .setParameter(1, taskname)
                    .setParameter(2, pkgName)
                    .setParameter(3, version)
                    .setParameter(4, target).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatus] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public WorkorderStatus getStatus(String devID, String taskname, String target) {
        List<WorkorderStatus> list = new ArrayList<WorkorderStatus>();
        WorkorderStatus dus = null;
        if(null == devID || null == taskname ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.deviceId=? and dus.taskname=? and dus.target=? order by dus.ts desc")
                    .setParameter(0, devID)
                    .setParameter(1, taskname)
                    .setParameter(2, target).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatus] exception" + ex.toString());
        }
        session.close();
        return dus;
    }

    @Override
    public long getStatusCountByStatusInWd(long wid, List<Integer> statusList) {
        long ret = -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.workorder.wid=? and d.status in (:statusList)";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid);
            query.setParameterList("statusList", statusList);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][getStatusCountByStatusInWD] exception"+ ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountInWd(long wid) {
        long ret = -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.workorder.wid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][getStatusCountInWd] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByPageInWidAndDevId(long wid, String devId) {
        long ret = -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.workorder.wid=? and d.deviceId=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid);
            query.setParameter(1,devId);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][getStatusCountByPageInWidAndDevId] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByStatusAndPageInWidAndDevId(long wid, String devId, List<Integer> statusList) {
        long ret = -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.workorder.wid=? and d.deviceId=? and d.status in (:statusList) ";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid);
            query.setParameter(1,devId);
            query.setParameterList("statusList", statusList);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][getStatusCountByStatusAndPageInWidAndDevId] exception"+ ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByPageInWidAndGroup(long wid, String groupname) {
        long ret = -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.workorder.wid=? and d.deviceId in" +
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid)
            .setParameter("gname", groupname);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][getStatusCountByPageInWidAndGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByStatusAndPageInWidAndGroup(long wid, String groupname, List<Integer> statusList) {
        long ret = -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderStatus as d where d.workorder.wid=? and d.status in (:statusList) and d.deviceId in"+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query=session.createQuery(hql);
            query.setParameter(0, wid)
            .setParameterList("statusList", statusList)
            .setParameter("gname", groupname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[WorkorderStatusBean][getStatusCountByStatusAndPageInWidAndGroup] exception"+ ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<WorkorderStatus> getStatusByDevIdAndIsSupOffline(String clientEndpoint,int status, int errorcode) {
        List<WorkorderStatus> list = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{

            list = (List<WorkorderStatus>)session.createQuery("select dus from WorkorderStatus dus where dus.deviceId=? and dus.status=? and dus.errorCode=? order by dus.ts asc")
                    .setParameter(0, clientEndpoint)
                    .setParameter(1, status)
                    .setParameter(2, errorcode).list();
        }catch(Exception ex){
            System.out.println("[WorkorderStatus][getStatusByDevIdAndIsSupOffline] exception" + ex.toString());
        }
        session.close();
        return list;
    }

}
