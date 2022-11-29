package com.icicall.lukoil.superproject.web.config;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Configuration
public class ApplicationResourceBundleConfig {

    @Bean
    @ViewScoped
    public ResourceBundle applicationBundle(LocaleController localeController) {
        return ResourceBundle.getBundle(
                "com.icicall.lukoil.superproject.web.Application", localeController.getLocale());
    }

    @Bean
    @ViewScoped
    public ResourceBundle enumsBundle(LocaleController localeController) {
        return ResourceBundle.getBundle("com.icicall.lukoil.superproject.web.Enums", localeController.getLocale());
    }
}
