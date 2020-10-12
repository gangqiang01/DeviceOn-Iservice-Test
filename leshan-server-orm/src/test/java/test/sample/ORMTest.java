package test.sample;

import java.util.Date;
import java.util.EnumSet;

import org.junit.*;
import org.junit.Assert.*;

import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.boot.spi.MetadataImplementor;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;
//devicegroup
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;
//
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.IUserBean;
//
//device
import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
public class ORMTest{

	@BeforeClass
    public static void beforeClass(){
        System.out.println("@BeforeClass");
    }
     
    @Before
    public void befor(){
        System.out.println("@Before");
    }
	
	//@Test
	@Ignore
	public void test_clientdevice_01(){
		boolean bRet;
		IClientDeviceBean devBean = new ClientDeviceBean();
		ClientDevice dev = new ClientDevice("jin", "xin");
      	bRet = devBean.insertClientDevice(dev);
      	Assert.assertTrue("insert clientdevice failed", bRet);
	}    

	//@Test
	@Ignore
	public void test_devicegroup_01(){
        boolean bRet;
        IDeviceGroupBean groupBean = new DeviceGroupBean();
        for(long i = 0; i<1 ;i++){
            DeviceGroup group = new DeviceGroup("group"+i);
            // insert 
            bRet = groupBean.insertDeviceGroup(group);
			Assert.assertTrue("insert devicegroup failed", bRet);    
            // select
            DeviceGroup groupCheck = groupBean.getDeviceGroupByName("group"+i);
            Assert.assertNotNull("get devicegroup failed", groupCheck);
			if(groupCheck != null){
                System.out.println("Id: "+groupCheck.getGid());
                System.out.println("Group name: "+groupCheck.getName());
            }
            // delete
            bRet = groupBean.deleteDeviceGroupByName("group"+i);
			Assert.assertTrue("delete devicegroup failed", bRet);
        }

    }
	
	//@Test
    @Ignore
    public void test_user_01(){
        boolean bRet;
        IUserBean userBean = new UserBean();
        for(int i = 0; i<1 ;i++){
            // insert
            User user = new User("admin", "admin");
            bRet = userBean.insertUser(user);
            Assert.assertTrue("insert user failed", bRet);
            // select
            User userCheck = userBean.getUserByUserName("admin");
            Assert.assertNotNull("get user failed", userCheck);
            if(user != null){
                System.out.println("UserId: "+userCheck.getUid());
                System.out.println("UserName: "+userCheck.getName());
            }
            // delete
            bRet = userBean.deleteUserByUserName("admin");
            Assert.assertTrue("delete user failed", bRet);
        }

    }

	//@Test
	@Ignore
	public void test_example_01(){
		IUserBean userBean = new UserBean();
        User user;
        IDeviceGroupBean groupBean = new DeviceGroupBean();
        DeviceGroup group;
        long defaultGid = 1;

        user = new User("admin", "admin");
        group = new DeviceGroup(defaultGid, "default");
        group.setUser(user);
        user.getGroups().add(group);
        userBean.insertUser(user);
        groupBean.insertDeviceGroup(group);
	}	
    @Ignore
    public void ignore(){
        System.out.println("@Ignore");
    }
     
    @After
    public void after(){
        System.out.println("@After");
    }
     
    @AfterClass
    public static void afterClass(){
        System.out.println("@AfterClass");
    }
	
}

