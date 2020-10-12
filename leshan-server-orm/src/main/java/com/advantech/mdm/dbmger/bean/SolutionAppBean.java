package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.SolutionApp;
import com.advantech.mdm.dbmger.intf.ISolutionAppBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * @date ：Created in 12/3/19 1:42 PM
 * @description：realize function of solutionapp
 */
public class SolutionAppBean implements ISolutionAppBean {

    @Override
    public boolean insertSolutionApp(SolutionApp solutionApp){
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        if(null == solutionApp) return false;
        try{
            session.save(solutionApp);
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
    public boolean updateSolutionApp(SolutionApp solutionApp){
        boolean nRet = false;
        if(solutionApp == null)return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="select count(*) from SolutionApp as s where s.said=?";
            Query query=session.createQuery(hql).setParameter(0, solutionApp.getSaid());
            long ret = (Long) query.uniqueResult();
            if(ret > 0){
                session.update(solutionApp);
                tx.commit();
                nRet = true;
            }else nRet = false;
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][updateSolutionApp] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
            session.close();
            return nRet;
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteSolutionAppByName(String name){
        boolean nRet = false;
        if(null == name || name.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete SolutionApp as d where d.name=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, name);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppBean][deleteSolutionAppByName]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][deleteSolutionAppByName] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
            session.close();
            return nRet;
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteSolutionAppBySaid(Long said) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete SolutionApp as d where d.said=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, said);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppBean][deleteSolutionAppBySaid]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][deleteSolutionAppBySaid] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
            session.close();
            return nRet;
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean deleteSolutionAppAll(){
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="delete from SolutionApp";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[SolutionAppBean][deleteSolutionAppAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][deleteSolutionAppAll] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
            session.close();
            return nRet;
        }
        session.close();
        return nRet;
    }

    @Override
    public SolutionApp[] getSolutionAppAll(){
        List<SolutionApp> list = new ArrayList<SolutionApp>();
        SolutionApp[] solutionAppArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionApp>)session.createQuery("select d from SolutionApp d").list();
            solutionAppArray = (SolutionApp[])list.toArray(new SolutionApp[0]);
        }catch(Exception ex){
            solutionAppArray = (SolutionApp[])list.toArray(new SolutionApp[0]);
            System.out.println("[SolutionAppBean][getSolutionAppAll] exception" + ex.toString());
        }
        session.close();
        return solutionAppArray;
    }
    @Override
    public SolutionApp getSolutionAppByName(String name){
        List<SolutionApp> list = new ArrayList<SolutionApp>();
        SolutionApp solutionApp = null;
        if(null == name || "" == name) return solutionApp;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionApp>)session.createQuery("select d from SolutionApp d where d.name=?").setString(0, name).list();
            if(list.size()>0) solutionApp = list.get(0);
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][getSolutionAppByName] exception" + ex.toString());
        }
        session.close();
        return solutionApp;
    }

    @Override
    public boolean isExistSolutionAppByAppname(String appname) {
        boolean nRet = false;
        if(null == appname || appname.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from SolutionApp as d where d.appname=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, appname);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[SolutionAppBean][isExistSolutionAppByAppname] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][isExistSolutionAppByAppname] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean isExistSolutionAppByName(String name) {
        boolean nRet = false;
        if(null == name || name.equals("")) return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            String hql="select count(*) from SolutionApp as d where d.name=?";
            Query query=session.createQuery(hql);
            query.setParameter(0, name);

            long ret = (Long) query.uniqueResult();
            if(ret > 0)nRet = true;
            System.out.println("[SolutionAppBean][isExistSolutionAppByName] " + String.valueOf(ret));
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][isExistSolutionAppByName] exception" + ex.toString());
        }
        session.close();
        return nRet;
    }

    @Override
    public SolutionApp getSolutionAppBySaid(Long said) {
        List<SolutionApp> list = new ArrayList<SolutionApp>();
        SolutionApp solutionApp = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SolutionApp>)session.createQuery("select d from SolutionApp d where d.said=?").setParameter(0, said).list();
            if(list.size()>0) solutionApp = list.get(0);
        }catch(Exception ex){
            System.out.println("[SolutionAppBean][getSolutionAppBySaid] exception" + ex.toString());
        }
        session.close();
        return solutionApp;
    }
}
