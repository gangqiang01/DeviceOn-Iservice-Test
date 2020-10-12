package com.advantech.mdm.dbmger.bean;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.Workorder;
import com.advantech.mdm.dbmger.entity.Workorder;
import com.advantech.mdm.dbmger.intf.IWorkorderBean;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @date ：Created in 8/7/19 3:58 PM
 * @description：workorder bean
 */
public class WorkorderBean implements IWorkorderBean {
    @Override
    public boolean insertStatus(Workorder stat) {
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
            e.printStackTrace();
            if(tx != null) tx.rollback();
            session.close();
            return false;
        }
        return true;
    }

    @Override
    public boolean deleteStatusByWid(long wid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
            String hql1="delete WorkorderStatus as dus where dus.workorder.wid=?";
            Query query1=session.createQuery(hql1);
            query1.setParameter(0, wid);
            int tmpValue1 = query1.executeUpdate();
            System.out.println("[WorkorderBean][WorkorderStatus]Result of query " + String.valueOf(tmpValue1));

            String hql2="delete WorkorderItem as dus where dus.workorder.wid=?";
            Query query2=session.createQuery(hql2);
            query2.setParameter(0, wid);
            int tmpValue2 = query2.executeUpdate();
            System.out.println("[WorkorderBean][WorkorderItem]Result of query " + String.valueOf(tmpValue2));

            String hql3="delete Workorder as dus where dus.wid=?";
            Query query3=session.createQuery(hql3);
            query3.setParameter(0, wid);
            int tmpValue3 = query3.executeUpdate();
            System.out.println("[WorkorderBean][Workorder]Result of query " + String.valueOf(tmpValue3));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderBean] test delete exception" + ex.toString());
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
            String hql="delete Workorder as dus ";
            Query query=session.createQuery(hql);
            int tmpValue = query.executeUpdate();
            System.out.println("[WorkorderBean][deleteStatusAll]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[WorkorderBean][deleteStatusAll] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public boolean updateStatus(Workorder stat) {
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
            System.out.println("[WorkorderBean] test update exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
    public Workorder[] getStatus() {
        List<Workorder> list = new ArrayList<Workorder>();
        Workorder[] dusArray = null;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<Workorder>)session.createQuery("select dus from Workorder dus order by dus.ts desc").list();
            dusArray = (Workorder[])list.toArray(new Workorder[0]);
        }catch(Exception ex){
            dusArray = (Workorder[])list.toArray(new Workorder[0]);
            System.out.println("[WorkorderAll] exception" + ex.toString());
        }
        session.close();
        return dusArray;
    }

    @Override
    public Workorder getStatusByName(String name) {
        List<Workorder> list = new ArrayList<Workorder>();
        Workorder dus = null;
        if( null == name ) return dus;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        try{
            list = (List<Workorder>)session.createQuery("select dus from Workorder dus where dus.name=? order by dus.ts desc")
                    .setParameter(0, name).list();
            if(list.size() > 0) dus = list.get(0);
        }catch(Exception ex){
            System.out.println("[Workorder][getWorkorderById] exception" + ex.toString());
        }
        session.close();
        return dus;
    }
}
