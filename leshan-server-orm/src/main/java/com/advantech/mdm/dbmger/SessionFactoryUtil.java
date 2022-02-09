package com.advantech.mdm.dbmger;

import com.advantech.mdm.dbmger.entity.*;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.MetadataSources;  
import org.hibernate.boot.registry.StandardServiceRegistry;  
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import java.io.File;

public class SessionFactoryUtil {
	private volatile static SessionFactoryUtil m_UtilInstance = null;
	private static SessionFactory m_SessionFactory= null;
  	public final String CONFIG_FILE = "hibernate2.cfg.xml";
	private SessionFactoryUtil(){

		//get db info from env
		if(!StringUtils.isBlank(System.getenv("POSTGRES_PASSWORD"))){
			String PostgreSQLDatabase = System.getenv("POSTGRES_DB") == null?
					"aimlink": System.getenv("POSTGRES_DB");
			String PostgreSQLHost = System.getenv("POSTGRES_HOST") == null?
					"m2m-postgresSQL": System.getenv("POSTGRES_HOST");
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
		}else{
			try{
				//String rcPath = this.getClass().getClassLoader().getResource("./").getPath();
				String rcPath = System.getProperty("user.dir") + "/conf";
				//String rcPath = "/app/web/m2m-core/conf";
				//String path = String.format("%1$s/%2$s", System.getProperty("user.dir"), CONFIG_FILE);
				String path = String.format("%1$s/%2$s", rcPath, CONFIG_FILE);
				File file = new File(path);
				StandardServiceRegistry  serviceRegistry = null;
				if(file.exists()){
					serviceRegistry=new StandardServiceRegistryBuilder().configure(file).build();
				}else
					serviceRegistry=new StandardServiceRegistryBuilder().configure().build();
				m_SessionFactory=new MetadataSources(serviceRegistry).buildMetadata().buildSessionFactory();
			}catch(Exception e){
				e.printStackTrace();
			}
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
