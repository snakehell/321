package com.icicall.lukoil.superproject.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = "com.icicall.lukoil.superproject")
@EntityScan(basePackages = {"com.icicall.lukoil.superproject.domain", "com.icicall.ideal.jobs.api"})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
