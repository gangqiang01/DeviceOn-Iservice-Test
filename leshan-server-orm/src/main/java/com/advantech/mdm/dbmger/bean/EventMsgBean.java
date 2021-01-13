package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.EventMsg;
import com.advantech.mdm.dbmger.intf.IEventMsgBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 1/15/20 5:23 PM
 * @description：realize api to operate db
 */
public class EventMsgBean implements IEventMsgBean {
    @Override
    public boolean insertEvent(EventMsg eventMsg) {
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        if(null == eventMsg) return false;
        try{
            Date dt = new Date();
            eventMsg.setTs(dt.getTime());
            session.save(eventMsg);
            tx.commit();
            session.close();
        }
        catch (Exception e){
            e.printStackTrace();
            if(tx != null) tx.rollback();
            session.close();
            return false;
        }
        return true;
    }

    @Override
    public boolean deleteEventByEid(long eid){
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.eid=?";
            Query query3=session.createQuery(hql3);
            query3.setParameter(0, eid);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventByEid] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteEventAll() {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus";
            Query query3=session.createQuery(hql3);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventAll] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteEventByType(int type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.type=?";
            Query query3=session.createQuery(hql3);
            query3.setParameter(0, type);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventByType] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteEventByTypeList(List<Integer> typeList) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.type in (:typeList)";
            Query query3=session.createQuery(hql3);
            query3.setParameterList("typeList", typeList);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventByTypeList] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteEventAllInGroup(String groupname) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query3=session.createQuery(hql3);
            query3.setParameter("gname", groupname);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventAllInGroup] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteEventAllInGroupAndType(String groupname, int type) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=(:type)";
            Query query3=session.createQuery(hql3);
            query3.setParameter("gname", groupname)
            .setParameter("type", type);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventAllInGroupAndType] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteEventAllInGroupAndTypeList(String groupname, List<Integer> typeList) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.type in (:typeList) and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query3=session.createQuery(hql3);
            query3.setParameterList("typeList", typeList)
            .setParameter("gname", groupname);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventAllInGroupAndTypeList] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public List<EventMsg> getEvent() {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus order by dus.ts desc").list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEvent] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<EventMsg> getEventByType(int type) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type=? order by dus.ts desc")
                    .setParameter(0, type).list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByType] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<EventMsg> getEventByPage(int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus order by dus.ts desc")
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCount() {
        long ret = -1;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus";
            Query query=session.createQuery(hql);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCount] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByPageFromDate(long beginTime, long endTime, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.ts between :startTime and :endTime order by dus.ts desc")
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountFromDate(long beginTime, long endTime) {
        long ret = -1;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.ts between :startTime and :endTime";
            Query query=session.createQuery(hql)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCount] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByTypeListAndPage(List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeListAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByTypeList(List<Integer> typeList) {
        long ret = -1;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList)";
            Query query=session.createQuery(hql).setParameterList("typeList", typeList);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountByTypeList] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByTypeListAndPageFromDate(long beginTime, long endTime, List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) and dus.ts between :startTime and :endTime order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeListAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByTypeListFromDate(long beginTime, long endTime, List<Integer> typeList) {
        long ret = -1;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList) and dus.ts between :startTime and :endTime";
            Query query=session.createQuery(hql)
                    .setParameterList("typeList", typeList)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountByTypeList] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByTypeAndPage(int type, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type=? order by dus.ts desc")
                    .setParameter(0, type)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByType(int type) {
        long ret = -1;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type=?";
            Query query=session.createQuery(hql).setParameter(0, type);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountByType] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventInGroupByAllAndPage(String groupname,  int type, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        if(null == groupname || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{

            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventInGroupByAllAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountInGroupByAll(String groupname,  int type) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type", type);
            query.setParameter("type", type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroupByAll] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventInGroupByTypeAndPage(String groupname,  int type, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        if(null == groupname || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{

            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("type", type)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventInGroupByTypeAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<EventMsg> getEventInGroupByTypeListAndPage(String groupname,  List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        if(null == groupname || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{

            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type in (:typeList) order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameterList("typeList", typeList)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventInGroupByTypeAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountInGroupByType(String groupname, int type) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type=:type";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameter("type", type);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroupByType] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public long getEventCountInGroupByTypeList(String groupname, List<Integer> typeList) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type in (:typeList)";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameterList("typeList", typeList);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroupByTypeList] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventInGroupByTypeListAndPageFromDate(long beginTime, long endTime, String groupname, List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        if(null == groupname || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{

            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type in (:typeList) and dus.ts between :startTime and :endTime order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameterList("typeList", typeList)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventInGroupByTypeAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountInGroupByTypeListFromDate(long beginTime, long endTime, String groupname, List<Integer> typeList) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.type in (:typeList) and dus.ts between :startTime and :endTime";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);
            query.setParameterList("typeList", typeList);
            query.setParameter("startTime", beginTime);
            query.setParameter("endTime", endTime);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroupByTypeList] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventInGroupByPage(String groupname, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        if(null == groupname  || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{

            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventInGroupByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountInGroup(String groupname) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventInGroupByPageFromDate(long beginTime, long endTime, String groupname, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        if(null == groupname  || groupname.equals(""))
            return null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{

            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.deviceId in "+
                    "(select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.ts between :startTime and :endTime order by dus.ts desc")
                    .setParameter("gname", groupname)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime)
                    .setFirstResult(offset)
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventInGroupByPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountInGroupFromDate(long beginTime, long endTime, String groupname) {
        long ret = -1;
        if(groupname == null|| groupname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.ts between :startTime and :endTime";
            Query query=session.createQuery(hql);
            query.setParameter("gname", groupname)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime);


            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByPageAndKeywords(List<Integer> typeList, String keywords, int currentPage, int limit) {
        if(null == keywords  || keywords.equals(""))
            return null;
        keywords = keywords.replaceAll("_", "\\\\_");
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<EventMsg>)session.createQuery("select d from EventMsg d where d.type in (:typeList) and d.devname like (:devname) order by d.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("devname", "%"+keywords+"%")
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventByPageAndKeywords] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByKeywords(List<Integer> typeList, String keywords) {
        if(null == keywords  || keywords.equals(""))
            return -1;
        keywords = keywords.replaceAll("_", "\\\\_");
        long resCnt = 0;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as d where d.type in (:typeList) and d.devname like (:devname)";
            Query query=session.createQuery(hql)
                    .setParameterList("typeList", typeList)
                    .setParameter("devname", "%"+keywords+"%");
            resCnt = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountByKeywords] exception" + ex.toString());
        }
        session.close();
        return resCnt;
    }

    @Override
    public List<EventMsg> getEventByPageAndKeywordsInGroup(String groupname, List<Integer> typeList, String keywords, int currentPage, int limit) {
        if(null == keywords  || keywords.equals("")|| null == groupname  || groupname.equals(""))
            return null;
        keywords = keywords.replaceAll("_", "\\\\_");
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) and dus.devname like (:devname) and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("devname", "%"+keywords+"%")
                    .setParameter("gname", groupname)
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventByPageAndKeywordsInGroup] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByKeywordsInGroup(String groupname, List<Integer> typeList, String keywords) {
        if(null == keywords  || keywords.equals("")|| null == groupname  || groupname.equals(""))
            return -1;
        keywords = keywords.replaceAll("_", "\\\\_");
        long resCnt = 0;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList) and dus.devname like (:devname) and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query=session.createQuery(hql)
                    .setParameterList("typeList", typeList)
                    .setParameter("devname", "%"+keywords+"%")
                    .setParameter("gname", groupname);
            resCnt = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountByKeywordsInGroup] exception" + ex.toString());
        }
        session.close();
        return resCnt;
    }
    // solution app get event msg

    @Override
    public List<EventMsg> getEventByPageAndTypeAndPkgname(int type, String pkgname, int currentPage, int limit) {
        if(null == pkgname  || pkgname.equals(""))
            return null;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type=? and dus.pkgname=? order by dus.ts desc")
                    .setParameter(0, type)
                    .setParameter(1, pkgname)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByPageAndTypeAndPkgname] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<EventMsg> getEventTypeAndPkgname(int type, String pkgname) {
        if(null == pkgname  || pkgname.equals(""))
            return null;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type=? and dus.pkgname=? order by dus.ts desc")
                    .setParameter(0, type)
                    .setParameter(1, pkgname)
                    .list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventTypeAndPkgname] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByTypeAndPkgname(int type, String pkgname) {
        long ret = -1;
        if(null == pkgname  || pkgname.equals(""))
            return -1;
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type=? and dus.pkgname=?";
            Query query=session.createQuery(hql)
                    .setParameter(0, type)
                    .setParameter(1, pkgname);
            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventByTypeAndPkgname] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByPageAndTypeAndPkgnameAndKeywords(int type, String pkgname, String keywords, int currentPage, int limit) {
        if(null == pkgname  || pkgname.equals("")|| keywords == null|| keywords.equals(""))
            return null;
        keywords = keywords.replaceAll("_", "\\\\_");
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        int offset = limit*(currentPage-1);
        try{
            list = (List<EventMsg>)session.createQuery("select d from EventMsg d where d.devname like ? and d.pkgname=? and d.type=? order by d.ts desc")
                    .setParameter(0, "%"+keywords+"%")
                    .setParameter(1, pkgname)
                    .setParameter(2, type)
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventByPageAndTypeAndPkgnameAndKeywords] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public List<EventMsg> getEventByTypeAndPkgnameAndKeywords(int type, String pkgname, String keywords) {
        if(null == pkgname  || pkgname.equals("")|| keywords == null|| keywords.equals(""))
            return null;
        keywords = keywords.replaceAll("_", "\\\\_");
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();

        try{
            list = (List<EventMsg>)session.createQuery("select d from EventMsg d where d.devname like ? and d.pkgname=? and d.type=? order by d.ts desc")
                    .setParameter(0, "%"+keywords+"%")
                    .setParameter(1, pkgname)
                    .setParameter(2, type);
            return list;
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventByTypeAndPkgnameAndKeywords] exception" + ex.toString());
        }
        session.close();
        return null;
    }

    @Override
    public long getEventCountByTypeAndAndPkgnameAndKeywords(int type, String pkgname, String keywords) {
        if(null == pkgname  || pkgname.equals(""))
            return -1;
        keywords = keywords.replaceAll("_", "\\\\_");
        long resCnt = 0;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as d where d.devname like ? and d.type=? and d.pkgname=?";
            Query query=session.createQuery(hql)
                    .setParameter(0, "%"+keywords+"%")
                    .setParameter(1, type)
                    .setParameter(2, pkgname);
            resCnt = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountByTypeAndAndPkgnameAndKeywords] exception" + ex.toString());
        }
        session.close();
        return resCnt;
    }

    @Override
    public boolean deleteEventAllByPkgnameAndType(int type, String pkgname) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete EventMsg as dus where dus.type=? and pkgname=?";
            Query query3=session.createQuery(hql3);
            query3.setParameter(0, type)
            .setParameter(1, pkgname);
            query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteEventAllByPkgnameAndType] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }
    @Override
    public List<EventMsg> getEventByTypeListAndPageAndPkgname(String pkgname, List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) and dus.pkgname = :pkgname order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("pkgname", pkgname)
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeListAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }
    @Override
    public long getEventCountByTypeListAndPageAndPkgname(String pkgname, List<Integer> typeList) {
        long ret = -1;
        if(pkgname == null|| pkgname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList) and dus.pkgname = :pkgname";
            Query query=session.createQuery(hql);
            query.setParameter("pkgname", pkgname)
                    .setParameterList("typeList", typeList);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByTypeListAndPageAndPkgnameFromDate(String pkgname, long beginTime, long endTime, List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) and dus.pkgname = :pkgname and dus.ts between :startTime and :endTime order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("pkgname", pkgname)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime)
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeListAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }
    @Override
    public long getEventCountByTypeListAndPageAndPkgnameFromDate(String pkgname, long beginTime, long endTime, List<Integer> typeList) {
        long ret = -1;
        if(pkgname == null|| pkgname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList) and dus.pkgname = :pkgname and dus.ts between :startTime and :endTime";
            Query query=session.createQuery(hql);
            query.setParameter("pkgname", pkgname)
                    .setParameterList("typeList", typeList)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByTypeListAndPageAndPkgnameInGroupFromDate(String groupname, String pkgname, long beginTime, long endTime, List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) and dus.pkgname = :pkgname and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.ts between :startTime and :endTime order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("pkgname", pkgname)
                    .setParameter("gname", groupname)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime)
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeListAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }
    @Override
    public long getEventCountByTypeListAndPageAndPkgnameInGroupFromDate(String groupname, String pkgname, long beginTime, long endTime, List<Integer> typeList) {
        long ret = -1;
        if(pkgname == null|| pkgname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList) and dus.pkgname = :pkgname and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) and dus.ts between :startTime and :endTime";
            Query query=session.createQuery(hql);
            query.setParameter("pkgname", pkgname)
                    .setParameterList("typeList", typeList)
                    .setParameter("gname", groupname)
                    .setParameter("startTime", beginTime)
                    .setParameter("endTime", endTime);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

    @Override
    public List<EventMsg> getEventByTypeListAndPageAndPkgnameInGroup(String groupname, String pkgname, List<Integer> typeList, int currentPage, int limit) {
        List<EventMsg> list = new ArrayList<EventMsg>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            int offset = limit*(currentPage-1);
            list = (List<EventMsg>)session.createQuery("select dus from EventMsg dus where dus.type in (:typeList) and dus.pkgname = :pkgname and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname) order by dus.ts desc")
                    .setParameterList("typeList", typeList)
                    .setParameter("pkgname", pkgname)
                    .setParameter("gname", groupname)
                    .setFirstResult(offset)//开始位置
                    .setMaxResults(limit).list();
            return list;
        }catch(Exception ex){
            System.out.println("[getEventByTypeListAndPage] exception" + ex.toString());
        }
        session.close();
        return null;
    }
    @Override
    public long getEventCountByTypeListAndPageAndPkgnameInGroup(String groupname, String pkgname, List<Integer> typeList) {
        long ret = -1;
        if(pkgname == null|| pkgname.equals("")) return -1;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from EventMsg as dus where dus.type in (:typeList) and dus.pkgname = :pkgname and dus.deviceId in (select d.endpoint from ClientDevice as d JOIN d.deviceGroups g where g.name=:gname)";
            Query query=session.createQuery(hql);
            query.setParameter("pkgname", pkgname)
                    .setParameterList("typeList", typeList)
                    .setParameter("gname", groupname);

            ret = (Long) query.uniqueResult();
        }catch(Exception ex){
            System.out.println("[EventMsgBean][getEventCountInGroup] exception" + ex.toString());
        }
        session.close();
        return ret;
    }

}
