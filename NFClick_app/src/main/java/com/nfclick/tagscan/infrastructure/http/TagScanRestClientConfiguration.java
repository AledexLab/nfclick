package com.nfclick.tagscan.infrastructure.http;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
@Profile("!tagscan-service")
public class TagScanRestClientConfiguration {

    @Bean
    RestClient tagScanRestClient(
            @Value("${tagscan.base-url:http://localhost:8081}") String baseUrl,
            @Value("${tagscan.connect-timeout:250ms}") Duration connectTimeout,
            @Value("${tagscan.read-timeout:1000ms}") Duration readTimeout
    ) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
