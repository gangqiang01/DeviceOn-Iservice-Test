package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.PluginsStatus;
import com.advantech.mdm.dbmger.intf.IPluginsStatusBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PluginsStatusBean implements IPluginsStatusBean {
    final private int SETUP_IS_RUNNING = 0;
    final private int SETUP_IS_FAIL = 1;
    final private int SETUP_IS_SUCCESS = 2;

    @Override
    public boolean insertPluginsStatus(PluginsStatus stat){
        boolean nRet = false;
        if(null == stat) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            session.save(stat);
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
    public PluginsStatus getStatus(String endpoint, String taskname) {
        List<PluginsStatus> list = new ArrayList<PluginsStatus>();
        PluginsStatus ps = null;
        if(null == endpoint || null == taskname) return ps;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<PluginsStatus>)session.createQuery("select ps from PluginsStatus ps where ps.endpoint=? and ps.taskname=? order by ps.ts desc")
                    .setParameter(0, endpoint)
                    .setParameter(1, taskname).list();
            if(list.size() > 0) ps = list.get(0);
        }catch(Exception ex){
            System.out.println("[PluginsStatusBean][getStatusByEndpointAndTaskname] exception" + ex.toString());
        }
        session.close();
        return ps;
    }

    @Override
    public boolean updateStatus(PluginsStatus stat) {
        boolean nRet = false;
        if(stat == null) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            stat.setTs(dt.getTime());
            session.update(stat);
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[PluginsStatusBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public List<PluginsStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit, String type) {
        List<PluginsStatus> list = new ArrayList<PluginsStatus>();
        if(null == groupname || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<PluginsStatus>)session.createQuery("select dus from PluginsStatus dus where dus.endpoint in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type",type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[PluginsStatus][getStatusInGroupByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<PluginsStatus> getStatusInGroupByPage(String groupname, int currentPage, int limit, List<Integer> statusList, String type) {
        List<PluginsStatus> list = new ArrayList<PluginsStatus>();
        if(null == groupname || groupname.equals("") || statusList == null)
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<PluginsStatus>)session.createQuery("select dus from PluginsStatus dus where dus.endpoint in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type and dus.status in (:statusList) order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameterList("statusList", statusList)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[PluginsStatus][getStatusInGroupByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getStatusCountInGroup(String groupname, String type) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from PluginsStatus as d where d.endpoint in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)and d.type=:type";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type", type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[PluginsStatus][getStatusCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public boolean deleteStatusByDevIdArray(List<String> devIDArray, String type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete PluginsStatus as dus where dus.endpoint in (:devIDs) and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameterList("devIDs", devIDArray);
            query.setParameter("type", type);
            int tmpValue = query.executeUpdate();
            System.out.println("[PluginsStatusBean][deleteStatusByDevIdArray]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[PluginsStatusBean][deleteStatusByDevIdArray] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteStatusByPsid(long psid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete PluginsStatus as dus where dus.psid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, psid);
            int tmpValue = query.executeUpdate();
            System.out.println("[PluginsStatusBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[PluginsStatusBean] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public long getStatusCountByStatusInGroup(String groupname, List<Integer> statusList, String type) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")|| statusList == null ) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from PluginsStatus as dus where dus.endpoint in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.status in (:statusList) and dus.type=:type ";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameterList("statusList",statusList);
            query.setParameter("type", type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[PluginsStatusBean][getStatusCountByStatusInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getStatusCountByTaskname(String taskname, int status) {
        long ret = -1;
        if(null == taskname || taskname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from PluginsStatus as d where d.taskname=? and d.status=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);
            query.setParameter(1, status);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("PluginsStatusBean][getStatusCountByTaskname] exception"+ status+":" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public boolean isExistByTaskname(String taskname, String type) {
        boolean nRet = false;
        if(taskname == null|| taskname.equals(""))return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="select count(*) from PluginsStatus as d where d.taskname=? and d.type=?";
            Query query=session.createQuery(hql)
                    .setParameter(0, taskname)
                    .setParameter(1, type);
            long ret = (Long) query.uniqueResult();
            if(ret > 0) nRet = true;

        }catch(Exception ex){
            nRet = false;
            System.out.println("[PluginsStatusBean][isExistByTaskname] exception" + ex.toString());
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public long getStatusCountByTaskname(String taskname) {
        long ret = -1;
        if(null == taskname || taskname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from PluginsStatus as d where d.taskname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, taskname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[PluginsStatusBean][getStatusCountByTaskname] exception"+ taskname+":" + ex.toString());
        }
        session.close();
        return ret;
    }

}
