package com.advantech.mdm.dbmger.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import com.advantech.mdm.dbmger.SessionFactoryUtil;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.IUserBean;

public class UserBean implements IUserBean{
	@Override
	public boolean insertUser(User user){
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		Transaction tx = session.beginTransaction();
		if(null == user) return false;
		try{
			Date dt = new Date();
			user.setTs(dt.getTime());
	        session.save(user);
	        tx.commit();
	        session.close();
		}
		catch (Exception e){
			System.out.println(e.getMessage()); 
            System.out.printf("===========================\n");  
            e.printStackTrace();
			if(tx != null) tx.rollback();
			session.close();
			return false;
		}
        return true;
	}
	@Override
	public boolean deleteUserByUserName(String name){
		boolean nRet = false;
		if(null == name || name.equals(""))return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{

			String hql="delete User as d where d.name=?";
			Query query=session.createQuery(hql);
			query.setParameter(0, name);
			int tmpValue = query.executeUpdate();
			System.out.println("[deleteUserByUserName]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
        	System.out.println("[UserBean] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}

    @Override
    public boolean deleteUserAndDepend(long uid) {
        boolean nRet = false;
        SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try{
        	String hql="delete DeviceGroup as dus where dus.user.uid=?";
        	Query query=session.createQuery(hql);
        	query.setParameter(0, uid);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[deleteUserByUserName][group]Result of query " + String.valueOf(tmpValue));
            String hql1="delete Workorder as w where w.user.uid=?";
            Query query1=session.createQuery(hql1);
            query1.setParameter(0, uid);
            int tmpValue1 = query1.executeUpdate();
            System.out.println("[deleteUserByUserName][workorder]Result of query " + String.valueOf(tmpValue1));
			String hql2="delete SolutionApp as s where s.user.uid=?";
			Query query2=session.createQuery(hql2);
			query2.setParameter(0, uid);
			int tmpValue2 = query2.executeUpdate();
			System.out.println("[deleteUserByUserName][solutionapp]Result of query " + String.valueOf(tmpValue2));
			String hql3="delete User as d where d.uid=?";
			Query query3=session.createQuery(hql3);
			query3.setParameter(0, uid);
			int tmpValue3 = query3.executeUpdate();
			System.out.println("[deleteUserByUserName]Result of query " + String.valueOf(tmpValue3));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
            System.out.println("[UserBean] test delete exception" + ex.toString());
            nRet = false;
            if(tx != null) tx.rollback();
        }
        session.close();
        return nRet;
    }

    @Override
	public boolean deleteUserAll(){
		boolean nRet = false;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
        	String hql="delete from User";
        	Query query=session.createQuery(hql);
        	int tmpValue = query.executeUpdate();
        	System.out.println("[UserBean]Result of query " + String.valueOf(tmpValue));
            tx.commit();
            nRet = true;
        }catch(Exception ex){
        	System.out.println("[UserBean] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}
	@Override
	public boolean updateUser(User user){
		boolean nRet = false;
		if(user == null)return nRet;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        Transaction tx = session.beginTransaction();  
        try{
          	String hql="select count(*) from User as d where d.uid=?";
          	Query query=session.createQuery(hql).setParameter(0, user.getUid());
          	long ret = (Long) query.uniqueResult();
          	if(ret > 0){
          		session.update(user);
          		tx.commit();
          		nRet = true;
          	}else nRet = false;
        }catch(Exception ex){
        	System.out.println("[UserBean] test delete exception" + ex.toString());
        	nRet = false;
        	if(tx != null) tx.rollback();
        }
        session.close();
		return nRet;
	}
	@Override
	public User[] getUserAll(){
		List<User> list = new ArrayList<User>();
		User[] userArray = null;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<User>)session.createQuery("select d from User d order by d.ts desc").list();
        	userArray = (User[])list.toArray(new User[0]);
        }catch(Exception ex){
        	userArray = (User[])list.toArray(new User[0]);
          	System.out.println("[UserBean][getUserAll] exception" + ex.toString());
        }
        session.close();
		return userArray;
	}

	@Override
	public List<User> getUserByRole(int role) {
		List<User> list = new ArrayList<User>();
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<User>)session.createQuery("select d from User d where d.role=?").setInteger(0, role).list();
		}catch(Exception ex){
			System.out.println("[UserBean][getUserByRole] exception" + ex.toString());
			return null;
		}
		session.close();
		return list;
	}

	@Override
	public User[] getUserAllByPage(int currentPage, int limit) {
		List<User> list = new ArrayList<User>();
		User[] userArray = null;
		int offset = limit*(currentPage-1);
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<User>)session.createQuery("select d from User d order by d.ts desc")
					.setFirstResult(offset)
					.setMaxResults(limit).list();

			userArray = (User[])list.toArray(new User[0]);
		}catch(Exception ex){
			System.out.println("[UserBean][getUserAllByPage] exception" + ex.toString());
		}
		session.close();
		return userArray;
	}

	@Override
	public long getUserCount() {
		long res = -1;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			res = (Long)session.createQuery("select count(*) from User d").uniqueResult();
		}catch(Exception ex){
			System.out.println("[UserBean][getUserAllByPage] exception" + ex.toString());
		}
		session.close();
		return res;
	}


	@Override
	public User getUserByUserName(String name){
		List<User> list = new ArrayList<User>();
		User user = null;
		if(null == name || "" == name)return user;
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
        Session session = sessionFactory.openSession(); 
        try{
        	list = (List<User>)session.createQuery("select d from User d where d.name=?").setString(0, name).list();
        	if(list.size()>0) user = list.get(0);
        }catch(Exception ex){
          	System.out.println("[UserBean][getUserAll] exception" + ex.toString());
        }
        session.close();
		return user;
	}

	@Override
	public User[] getUserByPageAndKeywords(String keywords, int currentPage, int limit) {
		List<User> list = new ArrayList<User>();
		User[] userArray = null;
		if(keywords == null|| keywords.equals("")){
			return userArray;
		}
		int offset = limit*(currentPage-1);
		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			list = (List<User>)session.createQuery("select d from User d where d.name like :name order by d.ts desc")
					.setParameter("name", "%"+keywords+"%")
					.setFirstResult(offset)
					.setMaxResults(limit).list();

			userArray = (User[])list.toArray(new User[0]);
		}catch(Exception ex){
			System.out.println("[UserBean][getUserByPageAndKeywords] exception" + ex.toString());
		}
		session.close();
		return userArray;
	}

	@Override
	public long getUserCountByKeywords(String keywords) {
		long res = -1;

		if(keywords == null|| keywords.equals("")){
			return res;
		}

		SessionFactory sessionFactory = SessionFactoryUtil.getInstance().getSessionFactory();
		Session session = sessionFactory.openSession();
		try{
			res = (Long)session.createQuery("select count(*) from User d where d.name=:name")
					.setParameter("name", "%"+keywords+"%").uniqueResult();

		}catch(Exception ex){
			System.out.println("[UserBean][getUserCountByKeywords] exception" + ex.toString());
		}
		session.close();
		return res;
	}
}
