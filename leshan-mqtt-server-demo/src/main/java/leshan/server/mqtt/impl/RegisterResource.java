package leshan.server.mqtt.impl;

import java.io.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Date;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceRecordBean;
import com.advantech.mdm.dbmger.bean.UserBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceRecord;
import com.advantech.mdm.dbmger.entity.User;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.advantech.mdm.dbmger.intf.IDeviceRecordBean;
import com.advantech.mdm.dbmger.intf.IUserBean;
import net.sf.json.JSONObject;
import org.eclipse.jetty.util.StringUtil;
import org.eclipse.leshan.LinkObject;
import org.eclipse.leshan.standalone.heartBeat.Maintain;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.util.RandomStringUtils;

import org.eclipse.leshan.core.request.BindingMode;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.client.ClientRegistry;
import org.eclipse.leshan.server.client.ClientUpdate;

import org.eclipse.leshan.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mqttv3.binding.MQTTExchange;
import com.ibm.mqttv3.binding.MQTTResource;
import com.ibm.mqttv3.binding.Request;
import com.ibm.mqttv3.binding.Resource;
import com.ibm.mqttv3.binding.ResponseCode;

/**
 * A {@link Resource} in charge of handling clients registration requests.
 * <p>
 * This resource is the entry point of the Resource Directory ("/rd"). Each new client is added to the
 * {@link ClientRegistry}.
 * </p>
 */
public class RegisterResource extends MQTTResource {

    private static final String QUERY_PARAM_ENDPOINT = "ep=";

    private static final String QUERY_PARAM_IPADDRESS = "ip=";

    private static final String QUERY_PARAM_BINDING_MODE = "b=";

    private static final String QUERY_PARAM_LWM2M_VERSION = "lwm2m=";

    private static final String QUERY_PARAM_SMS = "sms=";

    private static final String QUERY_PARAM_LIFETIME = "lt=";

    private static final String QUERY_PARAM_BOARDNAME = "bdnm=";
    private static final String QUERY_PARAM_DEVICENAME = "devnm=";
    private static final String QUERY_PARAM_OS = "os=";
    private static final String QUERY_PARAM_UID = "uid=";
    private static final String QUERY_PARAM_ISBIND = "isbind=";
    private static final String QUERY_PARAM_TZ = "tz=";
    private static final String QUERY_PARAM_TC = "tc=";
    private static final String QUERY_PARAM_IOTKEY = "iotkey=";
    private static final String QUERY_PARAM_LOCATION = "location=";
    private static final String QUERY_PARAM_MODE = "mode=";
    private static final String QUERY_PARAM_TENANTID = "tenantId=";
    private static final String QUERY_PARAM_ITSENABLE = "its_en=";
    private static final String QUERY_PARAM_BATTERY = "bat=";
    private static final String QUERY_PARAM_RESOURCE = "src=";

    private static final String QUERY_PARAM_AGENT_VERSION = "agent_ver=";
    private static final String QUERY_PARAM_AGENT_SIGN = "signInfo=";
    private static final String QUERY_BATTERY_SDK = "peripheralsdkinfo=";

    private static final String QUERY_PARAM_MENUFACTURER = "manuf=";
    private static final String QUERY_PARAM_SNUMBER = "sn=";
    private static final String QUERY_PARAM_CPUMODE = "cpuMode=";
    private static final String QUERY_PARAM_BIOS = "bios=";
    private static final String QUERY_PARAM_OSINFO = "osInfo=";

    private static final String QUERY_PARAM_SPSVERSION = "sps_ver=";
    private static final String QUERY_PARAM_BSPPROP = "bsp_prop=";
    private static final String LNG = "lng=";
    private static final String LAT = "lat=";

    private static final String QUERY_PARAM_CONN_TYPE = "conn_type=";
    private static final String QUERY_PARAM_DEVICE_OWNER = "sps_do=";
    private static final String QUERY_PARAM_MAC = "mac=";
    private static final String QUERY_PARAM_OS_VERSION = "os_version=";
    private static final String QUERY_AUTO_REGISTER = "auto_register=";
    private static final String QUERY_PARAM_IP_TYPE = "ip_type=";
    private static final String QUERY_PARAM_IBMC_ID = "ibmc_id=";
    private static final String QUERY_PARAM_IBMC_IP = "ibmc_ip=";
    private static final String QUERY_PARAM_IBMC_IP_TYPE = "ibmc_ip_type=";
    private static final String QUERY_PARAM_IBMC_VERSION = "ibmc_version=";
    private static final String QUERY_PARAM_IBMC_MODULE_NAME = "ibmc_module_name=";
    private static final String QUERY_PARAM_IBMC_CONTROLLER = "ibmc_controller=";
    private static final String QUERY_PARAM_IBMC_STATUS = "ibmc_status=";
    private static final String QUERY_PARAM_IBMC_MAC = "ibmc_mac=";
//    private static final String QUERY_PARAM_IBMC_MAIN_BOARD_MAC = "ibmc_main_board_mac=";
    private static final Logger LOG = LoggerFactory.getLogger(RegisterResource.class);
//    { LWM/S/adv/56781/ei-server/POST/rd [3 C4:00:AD:9E:5C:A3 ei-device ep=C4:00:AD:9E:5C:A3&ip=172.22.132.144&devnm=DESKTOP-07IABBO&os=windows&bdnm=POC-421-11B00D-CA&lt=86400&isbind=false&tc=1693216687494&tz=UTC+08:00&iotkey=XXXXXX&location=XXXXXX&its_en=false&lng=&lat=&tenantId=XXXXXX&mode=XXXXXX&bat=false&src=conf&agent_ver=1.5.0&signInfo=windows&batsdkinfo={"batsdkname":"IPS540H","batsdkversion":"1.0.6"}
    public static final String RESOURCE_NAME = "rd";


    private final ClientRegistry clientRegistry;

    public RegisterResource(ClientRegistry clientRegistry) {
        super(RESOURCE_NAME);

        this.clientRegistry = clientRegistry;
    }

    private boolean createAndWriteVnctoken(String endpoint){
        Writer writer = null;
        String ipAddress = null;
        String path = System.getProperty("user.dir") + "/vnctoken/";

        File dfile = new File(path);
        if(!dfile.exists()){
            dfile.mkdirs();
        }

        String content = null;
        String mac = null;
        boolean ret = false;
        mac = endpoint.replace(":", "");
        ipAddress = "127.0.0.1";
        content = mac + ": " + ipAddress + ":5901";
        path = path + mac;
        try{
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(path), "utf-8"));
            writer.write(content);
            return true;
        } catch (IOException e){
            e.printStackTrace();
        }
        finally {
            try {
                writer.close();
            } catch (Exception e){
                e.printStackTrace();
            }
        }
        return false;
    }
    private boolean deleteVnctoken(String endpoint){
        String path = System.getProperty("user.dir") + "/vnctoken/";
        String mac = null;
        boolean ret = false;
        mac = endpoint.replace(":", "");
        path = path + mac;
        try{
            File file = new File(path);
            if(file.delete()){
                return true;
            }
            else{
                return false;
            }
        } catch(Exception e){
            ;
        }
        return false;
    }
    @Override
    public void handlePOST(MQTTExchange exchange) {
        Request request = exchange.getRequest();
        boolean ret = false;

//        LOG.debug("POST received : {}", request);

        String endpoint = null;
        Long lifetime = null;
        String smsNumber = null;
        String lwVersion = null;
        BindingMode binding = null;
        LinkObject[] objectLinks = null;
        String ipAddress = null;
        InetAddress address = null;
        String boardName = null;
        String devname = null;
        String os = null;
        String uid = null, iotKey = null, location = null, mode = null, tenentId = null;
        String isbind = null, tc = null, tz = null;
        String ithingsEnable = null, battery = null, resource = null, agentVersion = null, sign = null,
                batsdkinfo = null, lng = null, lat = null, menufacturer=null, snumber=null, cpuMode=null, bios=null,
                osInfo=null, spsVer=null, bspProp = null, connType=null, deviceOwner = null, mac=null, autoRegister=null, osVersion=null,
                ibmcId= null,
                ibmcVersion=null,
                ipType=null,
                ibmcIp=null,
                ibmcIpType=null,
                ibmcModuleName = null,
                ibmcController = null,
                ibmcStatus = null,
                ibmcMac=null;
        try {

            for (String param : getParameters(request)) {
                if (param.startsWith(QUERY_PARAM_ENDPOINT)) {
                    endpoint = param.substring(3);
                } else if(param.startsWith(QUERY_BATTERY_SDK)){
                    //电池sdk信息
                    batsdkinfo = param.substring(18);
                }else if (param.startsWith(QUERY_PARAM_LIFETIME)) {
                    lifetime = Long.valueOf(param.substring(3));
                } else if (param.startsWith(QUERY_PARAM_SMS)) {
                    smsNumber = param.substring(4);
                } else if (param.startsWith(QUERY_PARAM_LWM2M_VERSION)) {
                    lwVersion = param.substring(6);
                } else if (param.startsWith(QUERY_PARAM_BINDING_MODE)) {
                    binding = BindingMode.valueOf(param.substring(2));
                } else if (param.startsWith(QUERY_PARAM_BOARDNAME)) {
                    boardName = param.substring(5);
                } else if (param.startsWith(QUERY_PARAM_IPADDRESS)) {
                    ipAddress = param.substring(3);
                    try{
                        address = InetAddress.getByName(ipAddress);
//                        LOG.info("client address: " + ipAddress);
                    }catch (UnknownHostException e){
                        e.printStackTrace();
                    }
                }else if(param.startsWith(QUERY_PARAM_DEVICENAME)){
                    devname = param.substring(6);
                }else if(param.startsWith(QUERY_PARAM_OS)){
                    os = param.substring(3);
                }else if(param.startsWith(QUERY_PARAM_UID)){
                    uid = param.substring(4);
                }else if(param.startsWith(QUERY_PARAM_ISBIND)){
                    isbind = param.substring(7);
                }else if(param.startsWith(QUERY_PARAM_TC)){
                    tc = param.substring(3);
                }else if(param.startsWith(QUERY_PARAM_TZ)){
                    tz = param.substring(3);
                }
                else if(param.startsWith(QUERY_PARAM_IOTKEY)){
                    iotKey = param.substring(7);
                }
                else if(param.startsWith(QUERY_PARAM_LOCATION)){
                    location = param.substring(9);
                }else if(param.startsWith(QUERY_PARAM_ITSENABLE)){
                    ithingsEnable = param.substring(7);
                }else if(param.startsWith(QUERY_PARAM_TENANTID)){
                    tenentId = param.substring(9);
                }else if(param.startsWith(QUERY_PARAM_MODE)){
                    mode = param.substring(5);
                }else if(param.startsWith(QUERY_PARAM_BATTERY)){
                    battery = param.substring(4);
                }else if(param.startsWith(QUERY_PARAM_RESOURCE)){
                    resource = param.substring(4);
                }else if(param.startsWith(QUERY_PARAM_AGENT_VERSION)){
                    agentVersion  = param.substring(10);
                }else if(param.startsWith(QUERY_PARAM_AGENT_SIGN)){
                    //客户端的签名信息
                    sign = param.substring(9);
                }else if(param.startsWith(QUERY_PARAM_MENUFACTURER)){
                    menufacturer = param.substring(6);
                }else if(param.startsWith(QUERY_PARAM_SNUMBER)){
                    snumber = param.substring(3);
                }else if(param.startsWith(QUERY_PARAM_CPUMODE)){
                    cpuMode = param.substring(8);
                }else if(param.startsWith(QUERY_PARAM_BIOS)){
                    bios = param.substring(5);
                }else if(param.startsWith(QUERY_PARAM_OSINFO)){
                    osInfo = param.substring(7);
                }else if(param.startsWith(QUERY_PARAM_SPSVERSION)){
                    spsVer = param.substring(8);
                }else if(param.startsWith(QUERY_PARAM_BSPPROP)){
                    bspProp = param.substring(9);
                }else if(param.startsWith(QUERY_PARAM_CONN_TYPE)){
                    connType = param.substring(10);
                }else if(param.startsWith(LNG)){
                    lng = param.substring(4);
                }else if(param.startsWith(LAT)){
                    lat = param.substring(4);
                }else if(param.startsWith(QUERY_PARAM_DEVICE_OWNER)){
                    deviceOwner = param.substring(7);
                }else if(param.startsWith(QUERY_PARAM_MAC)){
                    mac = param.substring(4);
                }else if(param.startsWith(QUERY_AUTO_REGISTER)){
                    autoRegister = param.substring(14);
                }else if(param.startsWith(QUERY_PARAM_OS_VERSION)){
                    osVersion = param.substring(11);
                }else if(param.startsWith(QUERY_PARAM_IP_TYPE)){
                    ipType = param.substring(8);
                }else if(param.startsWith(QUERY_PARAM_IBMC_ID)){
                    ibmcId = param.substring(8);
                }else if(param.startsWith(QUERY_PARAM_IBMC_IP)){
                    ibmcIp = param.substring(8);
                }else if(param.startsWith(QUERY_PARAM_IBMC_VERSION)){
                    ibmcVersion = param.substring(13);
                }else if(param.startsWith(QUERY_PARAM_IBMC_IP_TYPE)){
                    ibmcIpType = param.substring(13);
                }else if(param.startsWith(QUERY_PARAM_IBMC_MODULE_NAME)){
                    ibmcModuleName = param.substring(17);
                }else if(param.startsWith(QUERY_PARAM_IBMC_CONTROLLER)){
                    ibmcController = param.substring(16);
                }else if(param.startsWith(QUERY_PARAM_IBMC_STATUS)){
                    ibmcStatus = param.substring(12);
                }else if(param.startsWith(QUERY_PARAM_IBMC_MAC)){
                    ibmcMac = param.substring(9);
                }
            }

//            System.out.println("uid:"+uid);

            if (endpoint == null || endpoint.isEmpty()) {
                exchange.respond(ResponseCode.BAD_REQUEST, "Client must specify an endpoint identifier");
            } else {
                IClientDeviceBean devBean = new ClientDeviceBean();
                ClientDevice device = null;
                try {
                    device  = devBean.getClientDeviceByEpWithException(endpoint);
                }catch (Exception e){
                    LOG.error("Device register error:"+ e.getMessage());
                    exchange.respond(ResponseCode.BAD_REQUEST, "Sql error");
                    return;
                }
                if(resource!= null&& resource.equals("conf")){
                    if(device == null){
                        IDeviceRecordBean deviceRecordBean = new DeviceRecordBean();
                        DeviceRecord deviceRecord = deviceRecordBean.getRecordByDeviceId(endpoint);
                        if(deviceRecord != null){
                            exchange.respond(ResponseCode.UNAUTHORIZED, "clear config");
                            deviceRecordBean.deleteByDeviceId(endpoint);
                            return;
                        }
                    }
                }
                // register
                String registrationId = RegisterResource.createRegistrationId();
                byte[] objects = getObjects(request);
                if (objects != null) {
                    objectLinks = LinkObject.parse(objects);
                }

                Client client = new Client(registrationId, endpoint, address, 0,
                        lwVersion, lifetime, smsNumber, binding, objectLinks, null);
//                client.setDevName(devname);
                if(ithingsEnable!= null&&ithingsEnable.equals("true")){
                    client.setIthingEnable("true");
                }
                client.setApplicationID(request.getRequestorApplicationID());
                client.setOrganizationID(request.getOrganizationID());
                client.setIsOnline(true);
                client.setBoardName(boardName);
                client.setDevicestatus(0);
                client.setHardwarestatus(0);
                client.setSoftwarestatus(0);
                client.setResurce(resource);
                if(StringUtil.isBlank(mac)){
                    mac = endpoint;
                }
                client.setMac(mac);
                if(isbind!= null&& isbind.equals("true")){
                    client.setIsBind(true);
                }else{
                    client.setIsBind(false);
                }
                if(autoRegister!= null&& isbind.equals("true")){
                    client.setAutoRegister(true);
                }else{
                    client.setAutoRegister(false);
                }
                client.setTc(tc);
                client.setTz(tz);
                client.setIotKey(iotKey);
                client.setLocation(location);
                client.setMode(mode);
                client.setTenantId(tenentId);
                if(os != null){
                    client.setOs(os);
                }else{
                    client.setOs("android");
                }
                if(!StringUtil.isBlank(lat)){
                    client.setLat(lat);
                }
                if(!StringUtil.isBlank(lng)){
                    client.setLng(lng);
                }
                client.setBattery(battery);
                client.setOsVersion(osVersion);
                client.setAgentVersion(agentVersion);
                client.setSign(sign);
                client.setBatsdkinfo(batsdkinfo);
                client.setManufacturer(menufacturer);
                client.setSerialNumber(snumber);
                client.setCpuMode(cpuMode);
                client.setBios(bios);
                client.setOsInfo(osInfo);
                client.setSpsVersion(spsVer);
                client.setBspProp(bspProp);
                client.setConnType(connType);
                client.setDeviceOwner(deviceOwner);
//                LOG.info("New registered client: {}", client);
                if(!StringUtils.isEmpty(ibmcId)){
                    client.setIbmcId(ibmcId);
                }
                if(!StringUtils.isEmpty(ibmcVersion)){
                    client.setIbmcVersion(ibmcVersion);
                }
                if(!StringUtils.isEmpty(ibmcIp)){
                    client.setIbmcIp(ibmcIp);
                }
                if(!StringUtils.isEmpty(ibmcIpType)){
                    client.setIbmcIpType(ibmcIpType);
                }
                if(!StringUtils.isEmpty(ipType)){
                    client.setIpType(ipType);
                }
                if (!StringUtils.isEmpty(ibmcModuleName)) {
                    client.setIbmcModuleName(ibmcModuleName);
                }

                if (!StringUtils.isEmpty(ibmcController)) {
                    client.setIbmcController(ibmcController);
                }

                if (!StringUtils.isEmpty(ibmcStatus)) {
                    Integer ibStatus = 0;
                    try {
                        ibStatus = Integer.valueOf(ibmcStatus);
                    }catch (Exception e){
                        LOG.error("Parse ibmcStatus error: "+e.getMessage());
                    }
                    client.setIbmcStatus(ibStatus);
                }

                if (!StringUtils.isEmpty(ibmcMac)) {
                    client.setIbmcMac(ibmcMac);
                }

                ret = clientRegistry.registerClient(client);

                if(ret == true) {
                    //register device add heartbeat map
                    Maintain maintain =  Maintain.getInstance(clientRegistry);
                    ConcurrentHashMap<String, String> hbMaintainMap =  maintain.getMaintainMap();
                    Long temp = new Date().getTime();
//                    LOG.info("[heartbeat]add MaintainMap, enpoint="+client.getEndpoint());
                    hbMaintainMap.put(endpoint, String.valueOf(temp));

//                    createAndWriteVnctoken(endpoint);

                    if(device != null){
                        String devName = "";
                        if(!StringUtils.isEmpty(device.getDevName())){
                            devName = device.getDevName();
                        }
                        String signInfo = "";
                        if(!StringUtils.isEmpty(device.getSignInfo())){
                            signInfo = device.getSignInfo();
                        }
                        if (device.getRunningStatus() != null&& device.getRunningStatus().equals(StatusType.DEVICE_STATUS_SLEEP)){
                            exchange.respond(ResponseCode.CREATED, RESOURCE_NAME + "/" + client.getRegistrationId()+"&deactivated&devname="+devName+"&sign="+signInfo);
                            return;
                        }else if(device.getRunningStatus() != null&& device.getRunningStatus().equals(StatusType.DEVICE_STATUS_AWAKEN)){
                            exchange.respond(ResponseCode.CREATED, RESOURCE_NAME + "/" + client.getRegistrationId()+"&activate&devname="+devName+"&sign="+signInfo);
                            return;
                        }else{
                            exchange.respond(ResponseCode.CREATED, RESOURCE_NAME + "/" + client.getRegistrationId()+"&devname="+devName+"&sign="+signInfo);
                            return;
                        }
                    }
                    exchange.respond(ResponseCode.CREATED, RESOURCE_NAME);
                    return;
                } else {
                    exchange.respond(ResponseCode.BAD_REQUEST, "quantity in excess of permit");
                }
            }
        } catch (NumberFormatException e) {
            exchange.respond(ResponseCode.BAD_REQUEST, "Lifetime parameter must be a valid number");
        }
    }

    private byte[] getObjects(Request request) {
    	String content = request.getPayloadText();
    	/*
    	 * Content will have following 2 parameters delimited by space,
    	 * list of registeration parameters delimited by &
    	 * list of objects supported by client 
    	 * 
    	 */
    	String[] parameters = content.split(" ", 2);
    	if(parameters.length >= 2 )
    		return parameters[1].getBytes();
    	else
    		return null;
	}

	private List<String> getParameters(Request request) {
    	String content = request.getPayloadText();
    	/*
    	 * Content will have following 2 parameters delimited by space,
    	 * list of registeration parameters delimited by &
    	 * list of objects supported by client 
    	 * 
    	 */
//    	String[] parameters = content.split(" ", 2);
//    	return Request.getParameters(parameters[0]);
        return Request.getParameters(content);
	}

	/**
     * Updates an existing Client registration.
     *
     * @param exchange the CoAP request containing the updated regsitration properties
     */
    @Override
    public void handlePUT(MQTTExchange exchange) {
        Request request = exchange.getRequest();

        LOG.debug("UPDATE received : {}", request);
        
        List<String> uri = request.getURIPaths();
        if (uri == null || uri.size() != 2 || !RESOURCE_NAME.equals(uri.get(0))) {
            exchange.respond(ResponseCode.NOT_FOUND);
            return;
        }

        String registrationId = uri.get(1);

        Long lifetime = null;
        String smsNumber = null;
        BindingMode binding = null;
        LinkObject[] objectLinks = null;

        for (String param : getParameters(request)) {
            if (param.startsWith(QUERY_PARAM_LIFETIME)) {
                lifetime = Long.valueOf(param.substring(3));
            } else if (param.startsWith(QUERY_PARAM_SMS)) {
                smsNumber = param.substring(4);
            } else if (param.startsWith(QUERY_PARAM_BINDING_MODE)) {
                binding = BindingMode.valueOf(param.substring(2));
            }
        }

        byte[] objects = getObjects(request);
        if (objects != null) {
            objectLinks = LinkObject.parse(objects);
        }
       
        ClientUpdate client = new ClientUpdate(registrationId, null, 0, lifetime,
                smsNumber, binding, objectLinks);

        /* try */{
            Client c = clientRegistry.updateClient(client);
            if (c == null) {
                exchange.respond(ResponseCode.NOT_FOUND);
            } else {
                exchange.respond(ResponseCode.CHANGED);
            }
        } /* catch (ClientRegistrationException e) {
            LOG.debug("Registration update failed: " + client, e);
            exchange.respond(ResponseCode.BAD_REQUEST);
        } */

    }

    @Override
    public void handleDELETE(MQTTExchange exchange) {
//        LOG.info("DELETE received : {}", exchange.getRequest());

        Client unregistered = null;
        String endPoint = exchange.getRequest().getRequestorEndpointID();
        List<String> uri = exchange.getRequest().getURIPaths();

        /* try */{
            // support LWM/S/eclipse/56783/leshan-server/DELETE/rd/SBiQ7SbGpY and
            //         LWM/S/eclipse/56783/leshan-server/DELETE/rd/willmessage
            if (uri != null && uri.size() == 2 && RESOURCE_NAME.equals(uri.get(0))) {
                if(uri.get(1).equals("willmessage")){

//                    LOG.info("recv willmessage: endpointId = " + endPoint);
                    unregistered = clientRegistry.deregisterClientByEp(endPoint);
                }
                else {
//                    LOG.info("normal quit: registrationId = " + uri.get(1));
                    unregistered = clientRegistry.deregisterClient(uri.get(1));
                }
            }

            if (unregistered != null) {
                //deregister device add heartbeat map
                Maintain maintain =  Maintain.getInstance(clientRegistry);
                ConcurrentHashMap<String, String> hbMaintainMap =  maintain.getMaintainMap();
                Long temp = new Date().getTime();
                if(hbMaintainMap.containsKey(endPoint)){
                    hbMaintainMap.remove(endPoint);
//                    LOG.info("[unregistered]delete hbMaintainMap endpoint="+endPoint);
                }

//                deleteVnctoken(endPoint);
                exchange.respond(ResponseCode.DELETED);
            } else {
                LOG.debug("Invalid deregistration");
//                exchange.respond(ResponseCode.NOT_FOUND);
                //fix agent register fail bug
                exchange.respond(ResponseCode.DELETED);
            }

        } /*catch (ClientRegistrationException e) {
            LOG.debug("Deregistration failed", e);
            exchange.respond(ResponseCode.BAD_REQUEST);
        } */
    }

    /*
     * Override the default behavior so that requests to sub resources (typically /rd/{client-reg-id}) are handled by
     * /rd resource.
     */
    @Override
    public Resource getChild(String name) {
        return this;
    }

    private static String createRegistrationId() {
        return RandomStringUtils.random(10, true, true);
    }

}
