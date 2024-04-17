package com.icicall.lukoil.superproject.integration.config;

import com.icicall.ideal.jobs.spring.MailJobProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
public class JobsConfig {
    @Bean
    public MailJobProcessor mailJobProcessor(JavaMailSender javaMailSender) {
        return new MailJobProcessor(javaMailSender);
    }
}
