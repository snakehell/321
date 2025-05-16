package com.icicall.lukoil.superproject.mail.uploader;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.icicall.lukoil.superproject")
@EntityScan(basePackages = {"com.icicall.lukoil.superproject.domain", "com.icicall.ideal.jobs.api"})
@EnableJpaAuditing
@EnableAsync
@EnableIntegration
@EnableScheduling
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
