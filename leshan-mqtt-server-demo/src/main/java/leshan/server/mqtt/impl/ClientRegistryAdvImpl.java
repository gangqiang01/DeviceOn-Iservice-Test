/* by jin.xin */
package leshan.server.mqtt.impl;

import java.util.*;
import java.util.concurrent.*;

import com.advantech.mdm.dbmger.bean.EventMsgBean;
import com.advantech.mdm.dbmger.bean.WorkorderStatusBean;
import com.advantech.mdm.dbmger.entity.EventMsg;
import com.advantech.mdm.dbmger.entity.WorkorderStatus;
import com.advantech.mdm.dbmger.intf.IEventMsgBean;
import leshan.server.mqtt.LeshanServer;
import org.eclipse.leshan.LinkObject;
import org.eclipse.leshan.core.request.BindingMode;
import org.eclipse.leshan.server.Startable;
import org.eclipse.leshan.server.Stoppable;
import org.eclipse.leshan.server.client.Client;
import org.eclipse.leshan.server.client.ClientRegistry;
import org.eclipse.leshan.server.client.ClientRegistryListener;
import org.eclipse.leshan.server.client.ClientUpdate;
import org.eclipse.leshan.standalone.servlet.constant.EventMsgType;
import org.eclipse.leshan.standalone.servlet.constant.StatusType;
import org.eclipse.leshan.standalone.utils.OtaCode;
import org.eclipse.leshan.standalone.utils.WebsocketRegistry;
import org.eclipse.leshan.standalone.utils.WorkorderContext;
import org.eclipse.leshan.util.Validate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.DeviceGroupBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.DeviceGroup;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import com.advantech.mdm.dbmger.intf.IDeviceGroupBean;

import com.google.gson.Gson;

import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpEventMsg;
import static org.eclipse.leshan.standalone.deviceonChannel.AMQPSender.sendEmqpRegistryMsg;

/**
 * In memory client registry
 */
public class ClientRegistryAdvImpl implements ClientRegistry, Startable, Stoppable {
    public static ExecutorService threadPool = new ThreadPoolExecutor(
            1,
            2,
            10,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(10000),
            Executors.defaultThreadFactory(),
            new ThreadPoolExecutor.DiscardPolicy());
    private static final Logger LOG = LoggerFactory.getLogger(ClientRegistryAdvImpl.class);

    private final List<ClientRegistryListener> listeners = new CopyOnWriteArrayList<>();
    private WebsocketRegistry websocketRegistry = AutoReportResource.getWebsocketRegistry();

    private static int maxAgent = 30000;

    public static void setMaxAgent(int max){
        maxAgent = max;
    }
    public static int getMaxAgent(){
        return maxAgent;
    }
    private int bindModeToInt(BindingMode bMode) {
        int iMode = -1;
        switch (bMode){
            case U:
                iMode = 0;
                break;
            case UQ:
                iMode = 1;
                break;
            case S:
                iMode = 2;
                break;
            case SQ:
                iMode = 3;
                break;
            case US:
                iMode = 4;
                break;
            case UQS:
                iMode = 5;
                break;
            default:
                break;
        }
        return iMode;
    }
    private BindingMode bindModeToEnum(int iMode){
        BindingMode bMode = BindingMode.U;
        switch (iMode){
            case 0:
                bMode = BindingMode.U;
                break;
            case 1:
                bMode = BindingMode.UQ;
                break;
            case 2:
                bMode = BindingMode.S;
                break;
            case 3:
                bMode = BindingMode.SQ;
                break;
            case 4:
                bMode = BindingMode.US;
                break;
            case 5:
                bMode = BindingMode.UQS;
                break;
            default:
                break;
        }
        return bMode;
    }
    public Client device2Client(ClientDevice device){
        // entire object copy
        LinkObject[] objectLinks = null;
        Gson gson = new Gson();
        String strObjLinks = device.getObjectLinks();
        int intBindMode = device.getBindingMode();
        String boardName = device.getBoardName();
        objectLinks = gson.fromJson(strObjLinks, LinkObject[].class);
        BindingMode bindingMode = bindModeToEnum(intBindMode);

        Client client = new Client(device.getRegistrationId(), device.getEndpoint(), device.getAddress(), device.getPort(), device.getLwM2mVersion(),
                device.getLifeTimeInSec(), device.getSmsNumber(), bindingMode, objectLinks,
                device.getRegistrationEndpointAddress(), device.getRegistrationDate(), device.getLastUpdate(), device.getDevName());
        client.setApplicationID(device.getApplicationID());
        client.setOrganizationID(device.getOrganizationID());
        client.setIsOnline(device.getIsOnline());
        client.setBoardName(boardName);
        client.setOs(device.getOs());
        client.setTz(device.getTz());

        return client;
    }
    private ClientDevice client2Device(Client client){
        // entire object copy
        String  objectLinks = null;
        int bindingMode = bindModeToInt(client.getBindingMode());;
        Gson gson = new Gson();
        objectLinks = gson.toJson(client.getObjectLinks());

        ClientDevice device = new ClientDevice(client.getRegistrationId(), client.getEndpoint());
        device.setRegistrationDate(client.getRegistrationDate());
        device.setAddress(client.getAddress());
        device.setPort(client.getPort());
        device.setRegistrationEndpointAddress(client.getRegistrationEndpointAddress());
        device.setLifeTimeInSec(client.getLifeTimeInSec());
        device.setSmsNumber(client.getSmsNumber());
        device.setLwM2mVersion(client.getLwM2mVersion());
        device.setBindingMode(bindingMode);
        device.setObjectLinks(objectLinks);
        device.setRootPath(client.getRootPath());
        device.setLastUpdate(client.getLastUpdate());
        device.setOrganizationID(client.getOrganizationID());
        device.setApplicationID(client.getApplicationID());
        device.setIsOnline(client.getIsOnline());
        device.setDevName(client.getDevName());
        device.setBoardName(client.getBoardName());
        device.setOs(client.getOs());
        device.setIsBind(client.getIsBind());
        device.setTz(client.getTz());
        return device;
    }

    @Override
    public void addListener(ClientRegistryListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(ClientRegistryListener listener) {
        listeners.remove(listener);
    }

    @Override
    public Collection<Client> allClients() {
        Collection<Client> clients = new ArrayList<Client>();
        Client client;
        ClientDevice[] devices;
        IClientDeviceBean devBean = new ClientDeviceBean();
        devices = devBean.getClientDeviceAll();
        for(ClientDevice dev: devices){
            client = device2Client(dev);
            clients.add(client);
        }
        return Collections.unmodifiableCollection(clients);
    }

    @Override
    public Client get(String endpoint) {
        Client result = null;
        if(endpoint != null) {
            IClientDeviceBean devBean = new ClientDeviceBean();
            ClientDevice deviceCheck;
            deviceCheck = devBean.getClientDeviceByEp(endpoint);
            if(deviceCheck != null){
                result = this.device2Client(deviceCheck);
            }
        }
        return result;
    }

    @Override
    public boolean registerClient(final Client client) {
        Validate.notNull(client);

        LOG.info("Registering new client: {}", client);

        final String endpoint = client.getEndpoint();
        final String pkgname = "connect";
        final String funcid = "register";
        long count = 0;
        boolean isExist = false;
        IClientDeviceBean devBean = new ClientDeviceBean();
        final ClientDevice deviceCheck, deviceUpdate;
        IDeviceGroupBean groupBean = new DeviceGroupBean();
        DeviceGroup group = null;

        //license check
        count = devBean.getOnlineClientDeviceCount();
        if(count >= getMaxAgent()){
            LOG.error("quantity in excess of permit");
            return false;
        }

        deviceCheck = devBean.getClientDeviceByEp(endpoint);
        if(deviceCheck != null){
            String  objectLinks = null;
            int bindingMode = bindModeToInt(client.getBindingMode());
            Gson gson = new Gson();
            objectLinks = gson.toJson(client.getObjectLinks());
            // need update
            deviceCheck.setRegistrationDate(client.getRegistrationDate());
            deviceCheck.setAddress(client.getAddress());
            deviceCheck.setPort(client.getPort());
            deviceCheck.setRegistrationEndpointAddress(client.getRegistrationEndpointAddress());
            deviceCheck.setLifeTimeInSec(client.getLifeTimeInSec());
            deviceCheck.setSmsNumber(client.getSmsNumber());
            deviceCheck.setLwM2mVersion(client.getLwM2mVersion());
            deviceCheck.setBindingMode(bindingMode);
            deviceCheck.setObjectLinks(objectLinks);
            deviceCheck.setRootPath(client.getRootPath());
            deviceCheck.setLastUpdate(client.getLastUpdate());
            deviceCheck.setOrganizationID(client.getOrganizationID());
            deviceCheck.setApplicationID(client.getApplicationID());
            deviceCheck.setIsOnline(client.getIsOnline());
            deviceCheck.setRegistrationId(client.getRegistrationId());
            deviceCheck.setBoardName(client.getBoardName());
            deviceCheck.setDevName(client.getDevName());
            deviceCheck.setOs(client.getOs());
            deviceCheck.setHardwarestatus(client.getHardwarestatus());
            deviceCheck.setDeviceStatus(client.getDevicestatus());
            deviceCheck.setSoftwarestatus(client.getSoftwarestatus());
            deviceCheck.setIsBind(client.getIsBind());
            deviceCheck.setTz(client.getTz());
            // should not update: name and endpoint
            // deviceCheck.setDevName(client.getEndpoint());
            devBean.updateClientDevice(deviceCheck);
            //support offline deploy wordorder
            threadPool.execute(new Runnable() {
                @Override
                public void run() {
                    WorkorderStatusBean workorderStatusBean = new WorkorderStatusBean();
                    List<WorkorderStatus> workorderStatus = workorderStatusBean.getStatusByDevIdAndIsSupOffline(endpoint, OtaCode.OTA_UPDATE_STATUS_WAITING, OtaCode.ERROR_DEVICE_OFFLINE);
                    if(workorderStatus != null){
                        List<WorkorderContext> wdInstallContextList = new CopyOnWriteArrayList<>();
                        List<WorkorderContext> wdKioskContextList = new CopyOnWriteArrayList<>();
                        List<WorkorderContext> wdBootanimationContextList = new CopyOnWriteArrayList<>();
                        for(WorkorderStatus workorderStatus1: workorderStatus){

                            WorkorderContext workorderContext = new WorkorderContext(workorderStatus1.getAddress());
                            workorderContext.setEndpoint(workorderStatus1.getDeviceId());
                            workorderContext.setVersionCode(workorderStatus1.getVersioncode());
                            workorderContext.setTaskName(workorderStatus1.getTaskname());
                            workorderContext.setTarget(workorderStatus1.getTarget());
                            workorderContext.setPkgName(workorderStatus1.getPkgname());
                            workorderContext.setVersionName(workorderStatus1.getVersionname());
                            String tg = workorderStatus1.getTarget();
                            if(tg.equals(StatusType.INSTALL_WD_TARGET)){
                                wdInstallContextList.add(workorderContext);
                            }else if(tg.equals(StatusType.KIOSK_WD_TARGET)){
                                wdKioskContextList.add(workorderContext);
                            }else{
                                wdBootanimationContextList.add(workorderContext);
                            }
                        }
                        if(wdKioskContextList.size() > 0)
                            wdInstallContextList.addAll(wdKioskContextList);
                        if(wdBootanimationContextList.size() > 0)
                            wdInstallContextList.addAll(wdBootanimationContextList);
                        boolean installRet = LeshanServer.workorderQueue.offer(wdInstallContextList);
                        if (installRet == false ) {
                            LOG.error("wd batch deploy error: queue offer() fail, clientId=" + endpoint);
                            //isChecked = false;
                        }
                    }
                }
            });

        } else{
            // add device
            group = groupBean.getDeviceGroupByName("default");
            deviceUpdate = this.client2Device(client);
            Set<DeviceGroup> deviceGroups = deviceUpdate.getDeviceGroups();
            deviceGroups.add(group);
            deviceUpdate.setDeviceGroups(deviceGroups);
            devBean.insertClientDevice(deviceUpdate);
        }

        //add event msg

        final Client client1 = client;
        threadPool.execute(new Runnable() {
            @Override
            public void run() {
                EventMsg eventMsg = new EventMsg();
                IEventMsgBean eventMsgBean = new EventMsgBean();
                eventMsg.setDeviceId(endpoint);
                eventMsg.setType(EventMsgType.REGISTRATION.ordinal());
                eventMsg.setDevname(client1.getDevName());
                eventMsg.setContent("connect");
                eventMsg.setPkgname(pkgname);
                eventMsg.setFuncId(funcid);
                boolean res = eventMsgBean.insertEvent(eventMsg);
                if(res == false){
                    LOG.error("[insert register eventMsg] failed,endpoint="+endpoint);
                }
                for (ClientRegistryListener l : listeners) {
                    l.registered(client1);
                }
                websocketRegistry.reportData(endpoint, client1.getDevName(), "register", "register", "connect", 0);

                //report deviceon
                if(deviceCheck == null){
//                    register
                    sendEmqpRegistryMsg(endpoint, client.getDevName(), client.getAddress().getHostAddress(), client.getBoardName(),client.getOs(), client.getTz(), client.getTc(), client.getIotKey(), client.getLocation());
                }else{
                    //online
                    sendEmqpEventMsg(endpoint, client.getDevName(), 4, client.getDevName()+" online", "info", "online", client.getTz(), client.getTc(), deviceCheck.getDevName(), "");
                }
            }
        });


        return true;
    }

    @Override
    public Client updateClient(ClientUpdate update) {
        Validate.notNull(update);

        LOG.info("Updating registration for client: {}", update);
        IClientDeviceBean devBean = new ClientDeviceBean();
        ClientDevice deviceCheck, deviceUpdate;
        deviceCheck = devBean.getClientDeviceByRegID(update.getRegistrationId());

        if (deviceCheck == null) {
            return null;
        } else {
            Client client = this.device2Client(deviceCheck);
            Client clientUpdated = update.updateClient(client);
            deviceUpdate = this.client2Device(clientUpdated);
            devBean.updateClientDevice(deviceUpdate);

            // notify listener
            for (ClientRegistryListener l : listeners) {
                l.updated(clientUpdated);
            }
            websocketRegistry.reportData(deviceCheck.getEndpoint(), deviceCheck.getDevName(), "register", "register", "connect", 0);
            sendEmqpEventMsg(deviceCheck.getEndpoint(), deviceCheck.getDevName(), 4, deviceCheck.getDevName()+" online", "info", "online", deviceCheck.getTz(), String.valueOf(new Date().getTime()), deviceCheck.getDevName(), "");
            return clientUpdated;
        }
    }

    @Override
    public Client deregisterClient(String registrationId) {
        Validate.notNull(registrationId);
        String pkgname = "connect";
        String funcid = "deregister";
        LOG.info("Deregistering client with registrationId: {}", registrationId);
        IClientDeviceBean devBean = new ClientDeviceBean();
        ClientDevice deviceCheck;
        deviceCheck = devBean.getClientDeviceByRegID(registrationId);
        if (deviceCheck == null) {
            return null;
        } else {
            deviceCheck.setIsOnline(false);
            devBean.updateClientDevice(deviceCheck);

            Client unregistered = this.device2Client(deviceCheck);
            for (ClientRegistryListener l : listeners) {
                l.unregistered(unregistered);
            }
            //add deregistration event msg
            EventMsg eventMsg = new EventMsg();
            IEventMsgBean eventMsgBean = new EventMsgBean();
            eventMsg.setDeviceId(unregistered.getEndpoint());
            eventMsg.setType(EventMsgType.DEREGISTRATION.ordinal());
            eventMsg.setDevname(unregistered.getDevName());
            eventMsg.setContent("disconnect");
            eventMsg.setFuncId(funcid);
            eventMsg.setPkgname(pkgname);
            boolean res = eventMsgBean.insertEvent(eventMsg);
            if(res == false){
                LOG.error("[registrationID insert deregister eventMsg] failed,endpoint="+unregistered.getEndpoint());
            }
            websocketRegistry.reportData(deviceCheck.getEndpoint(), deviceCheck.getDevName(), "deregister", "deregister", "disconnect", 1);

            //report deviceon offline
            sendEmqpEventMsg(unregistered.getEndpoint(), unregistered.getDevName(), 4, unregistered.getDevName()+" offline", "info", "offline",  unregistered.getTz(),  String.valueOf(new Date().getTime()), unregistered.getDevName(), "");

            return unregistered;
        }
    }

    @Override
    public Client deregisterClientByEp(String endpointId) {
        Validate.notNull(endpointId);
        String pkgname = "connect";
        String funcid = "deregister";
        LOG.info("Deregistering client with endpoint: {}", endpointId);

        IClientDeviceBean devBean = new ClientDeviceBean();
        ClientDevice deviceCheck;
        synchronized (this){
            deviceCheck = devBean.getClientDeviceByEp(endpointId);
            if (deviceCheck == null) {
                return null;
            } else {
                deviceCheck.setIsOnline(false);
                devBean.updateClientDevice(deviceCheck);
                Client unregistered = this.device2Client(deviceCheck);

                //add deregistration event msg
                EventMsg eventMsg = new EventMsg();
                IEventMsgBean eventMsgBean = new EventMsgBean();
                eventMsg.setDeviceId(endpointId);
                eventMsg.setType(EventMsgType.DEREGISTRATION.ordinal());
                eventMsg.setDevname(deviceCheck.getDevName());
                eventMsg.setContent("disconnect");
                eventMsg.setFuncId(funcid);
                eventMsg.setPkgname(pkgname);

                boolean res = eventMsgBean.insertEvent(eventMsg);
                if(res == false){
                    LOG.error("[deregisterClientByEp insert deregister eventMsg] failed,endpoint="+endpointId);
                }

                for (ClientRegistryListener l : listeners) {
                    l.unregistered(unregistered);
                }
                websocketRegistry.reportData(deviceCheck.getEndpoint(), deviceCheck.getDevName(), "deregister", "deregister", "disconnect", 1);
//                LOG.info("Deregistered client: {}", unregistered);

                //report deviceon offline
                sendEmqpEventMsg(endpointId, deviceCheck.getDevName(), 4, deviceCheck.getDevName()+" offline", "info", "offline", deviceCheck.getTz(), String.valueOf(new Date().getTime()), deviceCheck.getDevName(), "");

                return unregistered;
            }
        }
    }


    private Client findByRegistrationId(String id) {
        Client result = null;
        if(id != null) {
            IClientDeviceBean devBean = new ClientDeviceBean();
            ClientDevice deviceCheck;
            deviceCheck = devBean.getClientDeviceByRegID(id);
            if(deviceCheck != null){
                result = this.device2Client(deviceCheck);
            }
        }
        return result;
    }

    private Client findByEndpoint(String endpointId) {
        Client result = null;
        if(endpointId != null) {
            IClientDeviceBean devBean = new ClientDeviceBean();
            ClientDevice deviceCheck;
            deviceCheck = devBean.getClientDeviceByEp(endpointId);
            if(deviceCheck != null){
                result = this.device2Client(deviceCheck);
            }
        }
        return result;
    }

    /**
     * start the registration manager, will start regular cleanup of dead registrations.
     */
    @Override
    public void start() {
        // every 2 seconds clean the registration list
        // TODO re-consider clean-up interval: wouldn't 5 minutes do as well?
        schedExecutor.scheduleAtFixedRate(new Cleaner(), 2, 5, TimeUnit.SECONDS);
    }

    /**
     * Stop the underlying cleanup of the registrations.
     */
    @Override
    public void stop() {
        schedExecutor.shutdownNow();
        try {
            schedExecutor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            LOG.warn("Clean up registration thread was interrupted.", e);
        }
    }

    private final ScheduledExecutorService schedExecutor = Executors.newScheduledThreadPool(1);

    private class Cleaner implements Runnable {

        @Override
        public void run() {
            /*
            for (Client client : clientsByEp.values()) {
                synchronized (client) {
                    if (!client.isAlive()) {
                        // force de-registration
                        deregisterClient(client.getRegistrationId());
                    }
                }
            }*/
            try {
                Thread.sleep(2000);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
