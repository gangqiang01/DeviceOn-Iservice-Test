package org.eclipse.leshan.standalone.grpcImpl;

import com.advantech.mdm.dbmger.bean.ClientDeviceBean;
import com.advantech.mdm.dbmger.bean.SystemConfigBean;
import com.advantech.mdm.dbmger.entity.ClientDevice;
import com.advantech.mdm.dbmger.entity.SystemConfig;
import com.advantech.mdm.dbmger.intf.IClientDeviceBean;
import io.grpc.stub.StreamObserver;
import net.sf.json.JSONObject;
import org.eclipse.jetty.util.StringUtil;
import org.eclipse.leshan.server.LwM2mServer;
import org.eclipse.leshan.standalone.grpc.AgentStateRequest;
import org.eclipse.leshan.standalone.grpc.AgentStateResponse;
import org.eclipse.leshan.standalone.grpc.ReportAgentState;
import org.eclipse.leshan.standalone.grpc.Response;
import org.eclipse.leshan.standalone.grpc.AppHubResponse;
import org.eclipse.leshan.standalone.grpc.AppHubRequest;

import org.eclipse.leshan.standalone.servlet.constant.SystemConfigType;
import org.eclipse.leshan.standalone.utils.EmailUtil;
import org.eclipse.leshan.standalone.utils.NotificationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * @date ：Created in 3/18/22 3:37 PM
 * @description：send msg by grpcImpl
 */
public class GrpcImpl extends org.eclipse.leshan.standalone.grpc.ISyncGrpc.ISyncImplBase {
    public static final String  GETAGENTSTATUS = "GET_AGENT_STATUS",
    //Ithings to AppHub msg
            CONTROL = "control",
            REPORT = "alert",
            NOTIFICATION = "notification",
            DEVICENAME = "deviceName",
            BATCHDEVICENAME = "batchDeviceName",
            DEVICETOPODATA = "deviceTopoData",
            EDGEBYGROUPNAME = "edgeIdByGroupName",
            VERIFYTOKEN = "verifyToken",
            LOGIN = "login",
            PARENTDEVICE = "allEdgesWithOnline",
            SUBDEVICEHEALTH = "subDeviceHealth",
    //dashboard
            OVERVIEW = "overview",
            INFORMATION = "information",
            AMQP = "amqp",
    //AppHub send msg to Ithings
            ITHINGSMSGALERT = "alert",
            DELETEEDGE = "deleteEdge",
            ITHINGSMSGPERIPHERAL = "deviceOnPeripheral",
            CANCELITHINGSMSGPERIPHERAL = "cancelDeviceOnPeripheral",
            STOPITHINGSMSGPERIPHERAL = "stopDeviceOnPeripheral";

    private static final Logger LOG = LoggerFactory.getLogger(GrpcImpl.class);
    private StreamObserver<ReportAgentState> reportObserverSend = null;
    private StreamObserver<AppHubRequest>requestObserverSend = null;
    private StreamObserver<Response> responceObserver = null;
    private int flag = 0;
    private int ithingFlag = 0;
    private static volatile GrpcImpl instance = null;

    private ArrayBlockingQueue<List<String>> agentStateQueue= new ArrayBlockingQueue<List<String>>(10000);
    private ArrayBlockingQueue<List<String>> ithingsMsgQueue= new ArrayBlockingQueue<List<String>>(10000);

    public static GrpcImpl getInstance() {
        if (instance == null) {
            synchronized(GrpcImpl.class){
                if(instance == null){
                    instance = new GrpcImpl();
                }
            }
        }
        return instance;
    }

    private GrpcImpl(){
    }
//send agent state to ithings
    public void reportAgentState(String agentId, String status, String devName){
        List<String> agentStatus = new ArrayList<>();
        agentStatus.add(agentId);
        agentStatus.add(status);
        agentStatus.add(devName);
        agentStateQueue.offer(agentStatus);
        if(flag ==1){
            reportObserverSend.onNext(ReportAgentState.newBuilder().setAgentId(agentId).setStatus(status).setAgentName(devName).build());
            flag = 0;
        }
    }
//    send alert info to ithings
    public void reportIthingsAlertMsg(String name, String description, int level, String deviceId, String deviceName){
        JSONObject msg = new JSONObject();
        String alertName = switchAlertFuncId(name);
        msg.put("name", alertName);
        msg.put("description", description);
        msg.put("level", level);
        msg.put("edgeId", deviceId);
        msg.put("edgeName", deviceName);
        reportIthingsMsg(ITHINGSMSGALERT, msg.toString());
        GrpcActionImpl.sendNotification(deviceName, alertName, description);
    }

    public void reportIthingsPeripheralMsg(String content, String edgeId){
        JSONObject msg = new JSONObject();
        msg.put("content", content);
        msg.put("edgeId", edgeId);
        reportIthingsMsg(ITHINGSMSGPERIPHERAL, msg.toString());
    }

    public void reportIthingsCancelPeripheralMsg(String content, String edgeId){
        JSONObject msg = new JSONObject();
        msg.put("content", content);
        msg.put("edgeId", edgeId);
        reportIthingsMsg(CANCELITHINGSMSGPERIPHERAL, msg.toString());
    }

    public void reportIthingsStopPeripheralMsg(String content, String edgeId){
        JSONObject msg = new JSONObject();
        msg.put("content", content);
        msg.put("edgeId", edgeId);
        reportIthingsMsg(STOPITHINGSMSGPERIPHERAL, msg.toString());
    }
// send delete edge to ithings
    public void reportIthingsDeleteEdgeMsg(String deviceId){
        JSONObject msg = new JSONObject();
        msg.put("edgeId", deviceId);
        reportIthingsMsg(DELETEEDGE, msg.toString());
    }

    private String switchAlertFuncId(String funcId){
        String alertName = "";
        switch (funcId){
            case "cpu_usage":
                alertName = "CPU Usage";
                break;
            case "cpu_temp":
                alertName = "CPU Temperature";
                break;
            case "storage_usage":
                alertName = "Storage Usage";
                break;
            case "memory_usage":
                alertName = "Memory Usage";
                break;
            case "battery_available":
                alertName = "Battery Usage";
                break;
            case "usb":
                alertName = "USB";
                break;
            case "Process":
                alertName = "Process";
                break;
            case "Docker":
                alertName = "Docker";
                break;
            case "app":
                alertName = "App Monitor";
                break;
                default:
                    alertName = funcId;
        }
        return alertName;
    }

//    send msg to ithings
    public void reportIthingsMsg(String tag, String msg){
        List<String> ithingsMsg = new ArrayList<>();
        ithingsMsg.add(tag);
        ithingsMsg.add(msg);
        ithingsMsgQueue.offer(ithingsMsg);
        if(ithingFlag ==1){
            LOG.info("send grpc msg first:"+ ithingsMsg);
            requestObserverSend.onNext(AppHubRequest.newBuilder().setTag(ithingsMsg.get(0)).setBody(ithingsMsg.get(1)).build());
            ithingFlag = 0;
        }
    }

    @Override
    public void getAgentState(AgentStateRequest req, StreamObserver<AgentStateResponse> responseObserver) {
        AgentStateResponse.Builder builder = AgentStateResponse.newBuilder();
        if(req.getTag().equals(GETAGENTSTATUS)){
            ReportAgentState.Builder agentBuild = ReportAgentState.newBuilder();

            IClientDeviceBean devBean = new ClientDeviceBean();
            List<ClientDevice> deviceList =  devBean.getClientDeviceAllByIthingsEnable("true");
            if(deviceList != null&& deviceList.size()>0){
                for(int i=0;i<deviceList.size();i++){
                    agentBuild.setAgentId(deviceList.get(i).getEndpoint());
                    agentBuild.setAgentName(deviceList.get(i).getDevName());
                    if(deviceList.get(i).getIsOnline())
                        agentBuild.setStatus("online");
                    else
                        agentBuild.setStatus("offline");
                    builder.addAgentInfo(i, agentBuild);
                }
            }
        }
        AgentStateResponse response = builder.build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

//    receive msg from ithings
    @Override
    public void sendMsgToAppHub(AppHubRequest appHubRequest,
                                io.grpc.stub.StreamObserver<AppHubResponse> responseObserver) {
        AppHubResponse.Builder builder = AppHubResponse.newBuilder();
        GrpcActionImpl grpcAction = GrpcActionImpl.getInstance();
        JSONObject result = grpcAction.handleGrpcMsg(appHubRequest.getTag(), appHubRequest.getBody());
        builder.setStatusCode(result.getString("code"));
        builder.setMsg(result.getString("msg"));
        AppHubResponse response = builder.build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<Response> syncAgentState(final StreamObserver<ReportAgentState> reportObserver) {
        reportObserverSend = reportObserver;
        flag = 1;
        responceObserver =  new StreamObserver<Response>() {
            @Override
            public void onNext(Response resp) {
                List<String> agentInfo = null;
                try {
                    agentInfo = agentStateQueue.take();
                    if(agentInfo != null){
                        reportObserver.onNext(ReportAgentState.newBuilder().setAgentId(agentInfo.get(0)).setStatus(agentInfo.get(1)).setAgentName(agentInfo.get(2)).build());
                    }
                }catch (InterruptedException e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(Throwable t) {
                t.printStackTrace();
            }
            @Override
            public void onCompleted() {
                reportObserver.onCompleted();
                LOG.info("[syncAgentState onCompleted]Receive  message success");
            }
        };
        return responceObserver;
    }

    @Override
    public StreamObserver<Response> sendMsgToIthing(final StreamObserver<AppHubRequest> requestObserver) {
        requestObserverSend = requestObserver;
        ithingFlag = 1;
        responceObserver =  new StreamObserver<Response>() {
            @Override
            public void onNext(Response resp) {
                List<String> ithingsMsg = null;
                try {
                    ithingsMsg = ithingsMsgQueue.take();
                    if(ithingsMsg != null){
                        LOG.info("send grpc msg:"+ ithingsMsg);
                        requestObserver.onNext(AppHubRequest.newBuilder().setTag(ithingsMsg.get(0)).setBody(ithingsMsg.get(1)).build());
                    }
                }catch (InterruptedException e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(Throwable t) {
                t.printStackTrace();
            }
            @Override
            public void onCompleted() {
                requestObserver.onCompleted();
                LOG.info("[sendMsgToIthing onCompleted]Receive  message success");
            }
        };
        return responceObserver;
    }
}
