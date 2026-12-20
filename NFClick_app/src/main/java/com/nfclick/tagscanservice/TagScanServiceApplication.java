package com.nfclick.tagscanservice;

import com.nfclick.tagscan.infrastructure.persistence.entity.TagScanEntity;
import com.nfclick.tagscan.infrastructure.persistence.springdata.TagScanJPARepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.Map;

@SpringBootApplication(scanBasePackages = {
        "com.nfclick.tagscan.application.service",
        "com.nfclick.tagscan.infrastructure",
        "com.nfclick.tagscan.presentation"
})
@EntityScan(basePackageClasses = TagScanEntity.class)
@EnableJpaRepositories(basePackageClasses = TagScanJPARepository.class)
public class TagScanServiceApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(TagScanServiceApplication.class);
        application.setDefaultProperties(Map.of("spring.profiles.default", "tagscan-service"));
        application.run(args);
    }
}
