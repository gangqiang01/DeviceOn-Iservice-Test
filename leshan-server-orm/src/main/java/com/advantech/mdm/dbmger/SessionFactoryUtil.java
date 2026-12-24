package com.advantech.mdm.dbmger;

import com.advantech.mdm.dbmger.entity.*;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.boot.MetadataSources;  
import org.hibernate.boot.registry.StandardServiceRegistry;  
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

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
			String postgresUrl =  "jdbc:postgresql://" +  PostgreSQLHost + ":" + PostgreSQLPort + "/postgres?tcpKeepAlive=true";
			initPostgresDB(postgresUrl, PostgreSQLUser, PostgreSQLPasssword, PostgreSQLDatabase);
			String JdbcPostgresURI = "jdbc:postgresql://" +  PostgreSQLHost + ":" + PostgreSQLPort + "/" + PostgreSQLDatabase + "?tcpKeepAlive=true";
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
						.addAnnotatedClass(SolutionApp.class)
						.addAnnotatedClass(SolutionAppStatus.class)
						.addAnnotatedClass(PluginsStatus.class)
						.addAnnotatedClass(SystemConfig.class)
						.addAnnotatedClass(DeviceRecord.class)
						//db connect property
						.setProperty("hibernate.bytecode.use_reflection_optimizer", "false")
						.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver")
						.setProperty("hibernate.connection.url", JdbcPostgresURI)
						.setProperty("hibernate.connection.username", PostgreSQLUser)
						.setProperty("hibernate.connection.password", PostgreSQLPasssword)
						.setProperty("hibernate.connection.release_mode", "auto")
						.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
						.setProperty("hibernate.jdbc.batch_size", "30")
						.setProperty("hibernate.jdbc.fetch_size", "50")
						.setProperty("hibernate.hbm2ddl.auto", "update")
						.setProperty("hibernate.search.autoregister_listeners", "false")
						.setProperty("hibernate.validator.apply_to_ddl", "false")
						.setProperty("hibernate.id.new_generator_mappings", "false")
						// c3p0 connection pool: replaces Hibernate's built-in non-validating
						// DriverManagerConnectionProvider, which hands out connections that died
						// while idle (killed by the Azure PG gateway / network idle timeout).
						// c3p0 validates & evicts stale connections -> fixes
						// "This connection has been closed" / SQLState 08006/08003.
						// (testConnectionOnCheckout / preferredTestQuery / maxConnectionAge are
						// set in src/main/resources/c3p0-config.xml.)
						.setProperty("hibernate.connection.provider_class", "org.hibernate.c3p0.internal.C3P0ConnectionProvider")
						.setProperty("hibernate.c3p0.min_size", "5")
						.setProperty("hibernate.c3p0.max_size", "20")
						.setProperty("hibernate.c3p0.timeout", "300")
						.setProperty("hibernate.c3p0.max_statements", "0")
						.setProperty("hibernate.c3p0.idle_test_period", "60");
				m_SessionFactory = conf.buildSessionFactory();
				//first init postgresql permissions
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
	private void createSchema(String url, String username, String password, String psqlDb){
		try {
			Connection conn = getConn(url, username, password);
			Statement stmt = conn.createStatement();
			String database = "\"" + psqlDb + "\"";
			String schemaName = "g_apphub";
			String sql = String.format("create schema if not exists %s;"
					+"ALTER SCHEMA %s OWNER TO %s;", schemaName, schemaName, database);
			System.out.print("createSchema:"+ sql);
			stmt.execute(sql);
			stmt.close();
			conn.close();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	private Connection getConn(String url, String username, String password) {
		String driver = "org.postgresql.Driver";
		Connection conn = null;
		try {
			Class.forName(driver);
			conn = (Connection) DriverManager.getConnection(url, username, password);
		} catch (ClassNotFoundException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		} catch (SQLException e) {
			System.out.println(e.getMessage());
			e.printStackTrace();
		}
		return conn;
	}

	private boolean initPostgresDB(String url, String username, String password, String psqlDb) {
		try {
			Connection conn = null;
			while (true){
				conn = getConn(url, username, password);
				if(conn != null){
					break;
				}
				try {
					Thread.sleep(1000*5);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			Statement stmt = conn.createStatement();
			String sql = String.format("CREATE DATABASE %s", psqlDb);
			System.out.print("initPostgresDB SQL: "+sql);
			stmt.execute(sql);
			stmt.close();
			conn.close();
			return true;
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return false;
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
