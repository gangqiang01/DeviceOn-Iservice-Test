package org.eclipse.leshan.standalone.grpcImpl;


import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.protobuf.services.ProtoReflectionService;
import org.eclipse.leshan.server.LwM2mServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * @date ：Created in 3/18/22 2:37 PM
 * @description：grpc
 */
public class GrpcServer {
    private int port = 50051;//grpc服务端口
    private Server server;//grpcImpl server
    private final LwM2mServer sendServer;
    private static final Logger LOG = LoggerFactory.getLogger(GrpcServer.class);
    public GrpcServer(LwM2mServer sendServer){
        this.sendServer = sendServer;
    }
    public void start() throws IOException, InterruptedException {
        GrpcActionImpl.getInstance(sendServer);
        server = NettyServerBuilder.forPort(port).permitKeepAliveTime(10, TimeUnit.SECONDS).addService(GrpcImpl.getInstance()).addService(ProtoReflectionService.newInstance())
                .build().start();
        LOG.info("Grpc service start, listen port:"+port);
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
            LOG.info("shutting down gRPC server since JVM is shutting down");
            try {
                GrpcServer.this.stop();
            } catch (InterruptedException e) {
                e.printStackTrace(System.err);
            }
            }
        });
    }
    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }
    public void stop() throws InterruptedException {
        if (server != null) {
            if (server != null) {
                server.shutdown().awaitTermination(30, TimeUnit.SECONDS);
            }
        }
    }
}
