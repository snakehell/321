package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Configuration
public class ApplicationResourceBundleConfig {
    public static final String APPLICATION = "com.icicall.lukoil.superproject.web.Application";
    public static final String ENUMS = "com.icicall.lukoil.superproject.web.Enums";
    public static final String MESSAGES = "com.icicall.lukoil.superproject.web.Messages";

    @Bean
    @ViewScoped
    public ResourceBundle applicationBundle(LocaleController localeController) {
        return ResourceBundle.getBundle(APPLICATION, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle enumsBundle(LocaleController localeController) {
        return ResourceBundle.getBundle(ENUMS, localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle messagesBundle(LocaleController localeController) {
        return ResourceBundle.getBundle(MESSAGES, localeController.getLocale());
    }
}
