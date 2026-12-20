package com.nfclick.tagscan.infrastructure.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!tagscan-service")
@ConditionalOnProperty(prefix = "tagscan", name = "transport", havingValue = "grpc")
public class TagScanGrpcClientConfiguration {

    @Bean(destroyMethod = "shutdown")
    ManagedChannel tagScanGrpcChannel(
            @Value("${tagscan.grpc.host:localhost}") String host,
            @Value("${tagscan.grpc.port:9090}") int port
    ) {
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
    }
}
