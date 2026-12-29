package ma.formations.multiconnector.config;

import ma.formations.multiconnector.presentation.grpc.BankGrpcController;
import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.grpc.protobuf.services.ProtoReflectionService;
import java.net.InetSocketAddress;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
@Configuration
public class GrpcConfig {
    @Bean(destroyMethod="shutdownNow")
    public Server grpcServer(BankGrpcController service,@Value("${grpc.server.port:4444}") int port) throws java.io.IOException {
        Server server=NettyServerBuilder.forAddress(new InetSocketAddress("127.0.0.1",port))
            .addService(service).addService(ProtoReflectionService.newInstance()).build().start();
        System.out.println("Serveur gRPC démarré sur localhost:"+server.getPort());return server;
    }
}
