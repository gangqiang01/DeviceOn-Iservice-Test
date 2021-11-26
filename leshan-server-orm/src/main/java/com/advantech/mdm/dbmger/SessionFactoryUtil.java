package com.advantech.mdm.dbmger;

import com.advantech.mdm.dbmger.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionFactoryUtil {
	private volatile static SessionFactoryUtil m_UtilInstance = null;
	private static SessionFactory m_SessionFactory= null;
	private SessionFactoryUtil(){

		//get db info from env
		String PostgreSQLDatabase = System.getenv("POSTGRES_DB") == null?
				"aimlink": System.getenv("POSTGRES_DB");
		String PostgreSQLHost = System.getenv("POSTGRES_HOST") == null?
				"127.0.0.1": System.getenv("POSTGRES_HOST");
		int PostgreSQLPort = System.getenv("POSTGRES_PORT") == null?
				 5432: Integer.valueOf(System.getenv("POSTGRES_PORT"));
		String PostgreSQLUser = System.getenv("POSTGRES_USER") == null?
				"postgres": System.getenv("POSTGRES_USER");
		String PostgreSQLPasssword = System.getenv("POSTGRES_PASSWORD") == null?
				"advantech1990": System.getenv("POSTGRES_PASSWORD");
        String JdbcPostgresURI = "jdbc:postgresql://" +  PostgreSQLHost + ":" + PostgreSQLPort + "/" + PostgreSQLDatabase;
        System.out.println("url: " + JdbcPostgresURI);
        System.out.println("username: " + PostgreSQLUser);
        System.out.println("passwd: " + PostgreSQLPasssword);
        try{
            Configuration conf = new Configuration()
					//map db to class
                    .addAnnotatedClass(User.class)
                    .addAnnotatedClass(ClientDevice.class)
                    .addAnnotatedClass(DeviceInstallAppStatus.class)
                    .addAnnotatedClass(DeviceGroup.class)
                    .addAnnotatedClass(DeviceUpgradeStatus.class)
                    .addAnnotatedClass(DeviceExecStatus.class)
                    .addAnnotatedClass(Workorder.class)
                    .addAnnotatedClass(WorkorderItem.class)
                    .addAnnotatedClass(WorkorderStatus.class)
					.addAnnotatedClass(DeviceDeployFileStatus.class)
					.addAnnotatedClass(EventMsg.class)
					.addAnnotatedClass(SolutionApp.class)
					.addAnnotatedClass(SolutionAppStatus.class)
					.addAnnotatedClass(PluginsStatus.class)
					.addAnnotatedClass(SystemConfig.class)
					//db connect property
                    .setProperty("hibernate.bytecode.use_reflection_optimizer", "false")
                    .setProperty("hibernate.connection.driver_class", "org.postgresql.Driver")
                    .setProperty("hibernate.connection.url", JdbcPostgresURI)
                    .setProperty("hibernate.connection.username", PostgreSQLUser)
                    .setProperty("hibernate.connection.password", PostgreSQLPasssword)
                    .setProperty("hibernate.connection.release_mode", "after_transaction")
                    .setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                    .setProperty("hibernate.jdbc.batch_size", "30")
                    .setProperty("hibernate.jdbc.fetch_size", "50")
                    .setProperty("hibernate.hbm2ddl.auto", "update")
                    .setProperty("hibernate.search.autoregister_listeners", "false")
                    .setProperty("hibernate.validator.apply_to_ddl", "false")
                    .setProperty("hibernate.id.new_generator_mappings", "false");
            m_SessionFactory = conf.buildSessionFactory();
        }catch(Exception e){
            e.printStackTrace();
        }


	}
	public static SessionFactoryUtil getInstance(){
		if(m_UtilInstance == null){
			synchronized(SessionFactoryUtil.class){
				if(m_SessionFactory == null){
					m_UtilInstance = new SessionFactoryUtil();
				}
			}
		}
		return m_UtilInstance;
	}
	
	public SessionFactory getSessionFactory(){
		return m_SessionFactory;
	}
	
	public static void closeSessionFactory(){
		if(m_SessionFactory != null){
			m_SessionFactory.close();
			m_SessionFactory = null;
			m_UtilInstance = null;
		}
	}
}
