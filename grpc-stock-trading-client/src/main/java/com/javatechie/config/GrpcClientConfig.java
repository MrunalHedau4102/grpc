package com.javatechie.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Value("${grpc.client.stockService.address:localhost:9090}")
    private String grpcServerAddress;

    @Bean
    public ManagedChannel grpcChannel() {
        String[] addressParts = grpcServerAddress.replace("static://", "").split(":");
        String host = addressParts[0];
        int port = Integer.parseInt(addressParts[1]);
        
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
    }
}
