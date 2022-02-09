package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.WorkorderItem;
import com.advantech.mdm.dbmger.intf.IWorkorderItemBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 8/7/19 1:50 PM
 * @description：WorkorderItemBean
 */
public class WorkorderItemBean implements IWorkorderItemBean {
    @Override
    public boolean insertStatus(WorkorderItem stat) {
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        if(null == stat) return false;
        try{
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
    public boolean insertStatus(List<WorkorderItem> stats) {
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        if(null == stats) return false;
        for(WorkorderItem stat: stats){
            try{
                session.save(stat);
                tx.commit();
                session.close();
            }
            catch (Exception e){
                if(tx != null) tx.rollback();
                session.close();
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean deleteStatusByWiid(long wiid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete WorkorderItem as dus where dus.wiid=? ";
            Query query=session.createQuery(hql);
            query.setParameter(0, wiid);
            int tmpValue = query.executeUpdate();
            System.out.println("[WorkorderItemBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderItemBean] test delete exception" + ex.toString());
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
            String hql="delete WorkorderItem as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[WorkorderItemBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderItemBean][deleteStatusAll] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(WorkorderItem stat) {
        boolean nRet = false;
        if(stat == null) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            Date dt = new Date();
            session.update(stat);
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderItemBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public WorkorderItem[] getStatus() {
        List<WorkorderItem> list = new ArrayList<WorkorderItem>();
        WorkorderItem[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderItem>)session.createQuery("select dus from WorkorderItem dus").list();
            dusArray = (WorkorderItem[])list.toArray(new WorkorderItem[0]);
        }catch(Exception ex){
            dusArray = (WorkorderItem[])list.toArray(new WorkorderItem[0]);
            System.out.println("[WorkorderItemAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public List<WorkorderItem> getStatusByWdname(String wdname) {
        List<WorkorderItem> list = new ArrayList<WorkorderItem>();
        WorkorderItem wditem = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderItem>)session.createQuery("select dus from WorkorderItem dus where dus.workorder.name=?")
                    .setParameter(0, wdname ).list();
            if(list.size()>0) wditem = list.get(0);
        }catch(Exception ex){
            System.out.println("[getStatusByWdname] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<WorkorderItem> getStatusByTargetAndWdname( String target, String wdname) {
        List<WorkorderItem> list = new ArrayList<WorkorderItem>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderItem>)session.createQuery("select dus from WorkorderItem dus where dus.target=? and dus.workorder.name=?")
                    .setParameter(0, target )
                    .setParameter(1, wdname).list();
        }catch(Exception ex){
            System.out.println("[getStatusByTargetAndWdname] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public WorkorderItem getStatus(String target, long wid) {
        List<WorkorderItem> list = new ArrayList<WorkorderItem>();
        WorkorderItem wditem = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderItem>)session.createQuery("select dus from WorkorderItem dus where dus.target=? and dus.workorder.wid=?")
                    .setParameter(0, target )
                    .setParameter(1, wid).list();
            if(list.size()>0) wditem = list.get(0);
        }catch(Exception ex){
            System.out.println("[WorkorderItemByTargetAndWid] exception" + ex.toString());
        }
        session.close();
        return wditem;
    }

    @Override
    public WorkorderItem getStatus(String pkgname, String target, long wid) {
        List<WorkorderItem> list = new ArrayList<WorkorderItem>();
        WorkorderItem wditem = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<WorkorderItem>)session.createQuery("select dus from WorkorderItem dus where dus.target=? and dus.pkgname=? and dus.workorder.wid=?")
                    .setParameter(0, target )
                    .setParameter(1, pkgname)
                    .setParameter(2, wid).list();
            if(list.size()>0) wditem = list.get(0);
        }catch(Exception ex){
            System.out.println("[WorkorderItemByTargetAndWid] exception" + ex.toString());
        }
        session.close();
        return wditem;
    }

    @Override
    public boolean isFilenameExitInWd(String filename, String target, long wid) {
        boolean nRet = false;
        if(null == filename || filename.equals("") || null == target || target.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderItem as d where d.filename=? and d.target=? and d.workorder.wid=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, filename);
            query.setParameter(1, target);
            query.setParameter(2, wid);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[WorkorderItemBean][isFilenameExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[WorkorderItemBean][isFilenameExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isTargetExitInWd(String target, long wid) {
        boolean nRet = false;
        if(null == target || target.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderItem as d where d.target=? and d.workorder.wid=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, target);
            query.setParameter(1, wid);
            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[WorkorderItemBean][isResourceExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[WorkorderItemBean][isResourceExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isPkgnameExitInWd(String pkgname, String target, long wid) {
        boolean nRet = false;
        if(null == pkgname || pkgname.equals("") || null == target || target.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from WorkorderItem as d where d.pkgname=? and d.target=?and d.workorder.wid=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, pkgname);
            query.setParameter(1, target);
            query.setParameter(2, wid);
            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[WorkorderItemBean][isPkgnameExitAndFail] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[WorkorderItemBean][isPkgnameExitAndFail] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }
}
