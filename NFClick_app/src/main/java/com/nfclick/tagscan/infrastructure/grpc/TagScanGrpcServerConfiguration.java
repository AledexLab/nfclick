package com.nfclick.tagscan.infrastructure.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.io.IOException;

@Configuration
@Profile("tagscan-service")
public class TagScanGrpcServerConfiguration {

    @Bean(destroyMethod = "shutdown")
    Server tagScanGrpcServer(
            TagScanGrpcServerAdapter adapter,
            @Value("${tagscan.grpc.port:9090}") int port
    ) throws IOException {
        return ServerBuilder.forPort(port)
                .addService(adapter)
                .build()
                .start();
    }
}
