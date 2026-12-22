package com.nfclick;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
        "com.nfclick.operation",
        "com.nfclick.regtag",
        "com.nfclick.shared",
        "com.nfclick.tagscan.application.service",
        "com.nfclick.tagscan.application.port",
        "com.nfclick.tagscan.infrastructure.http",
        "com.nfclick.tagscan.infrastructure.grpc",
        "com.nfclick.tagscan.presentation"
})
@EntityScan(basePackages = {
        "com.nfclick.regtag.infrastructure.persistence.entity",
        "com.nfclick.operation.infrastructure.persistence.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.nfclick.regtag.infrastructure.persistence.springdata",
        "com.nfclick.operation.infrastructure.persistence.springdata"
})
@EnableScheduling
public class AppApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}