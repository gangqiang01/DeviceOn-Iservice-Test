package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.SystemConfig;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.ISystemConfigBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * @date ：Created in 11/26/21 11:05 AM
 * @description：system config bean
 */
public class SystemConfigBean implements ISystemConfigBean {

    @Override
    public boolean add(SystemConfig systemConfig) {
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        if(systemConfig == null) return false;
        try{
            session.save(systemConfig);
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
    public boolean update(SystemConfig systemConfig){
        boolean nRet = false;
        if(systemConfig == null)return nRet;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql="select count(*) from SystemConfig as s where s.id=?";
            Query query=session.createQuery(hql).setParameter(0, systemConfig.getId());
            long ret = (Long) query.uniqueResult();
            if(ret > 0){
                session.update(systemConfig);
                tx.commit();
                nRet = true;
            }else nRet = false;
        }catch(Exception ex){
            System.out.println("[SystemConfigBean] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }


    @Override
    public List<SystemConfig> getAll() {
        List<SystemConfig> list = new ArrayList<SystemConfig>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SystemConfig>)session.createQuery("select s from SystemConfig s").list();
        }catch(Exception ex){
            System.out.println("[SystemConfigBean][getAll] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public List<SystemConfig> getSystemConfigByType(String type) {
        List<SystemConfig> list = new ArrayList<SystemConfig>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SystemConfig>)session.createQuery("select s from SystemConfig s where s.type=?")
                    .setParameter(0, type).list();
        }catch(Exception ex){
            System.out.println("[SystemConfigBean][getSystemConfigByType] exception" + ex.toString());
        }
        session.close();
        return list;
    }

    @Override
    public SystemConfig getSystemConfigById(int id) {
        List<SystemConfig> list = new ArrayList<SystemConfig>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SystemConfig>)session.createQuery("select s from SystemConfig s where s.id=?")
                    .setParameter(0, id).list();
            if(list.size() >0){
                return list.get(0);
            }
        }catch(Exception ex){
            System.out.println("[SystemConfigBean][getSystemConfigById] exception" + ex.toString());
        }

        session.close();
        return null;
    }

    @Override
    public SystemConfig getSystemConfigByTypeAndUsername(String type, String username) {
        List<SystemConfig> list = new ArrayList<SystemConfig>();
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<SystemConfig>)session.createQuery("select s from SystemConfig s where s.type=? and s.username=?")
                    .setParameter(0, type)
                    .setParameter(1, username).list();
            if (list.size() > 0) {
                return list.get(0);
            }
        }catch(Exception ex){
            System.out.println("[SystemConfigBean][getSystemConfigByTypeAndUsername] exception" + ex.toString());
        }

        session.close();
        return null;
    }
    @Override
    public boolean deleteById(long id){
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql3="delete SystemConfig as s where s.id=?";
            Query query3=session.createQuery(hql3);
            query3.setParameter(0, id);
            int tmpValue3 = query3.executeUpdate();
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[deleteById] exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }
}
