package com.icicall.lukoil.superproject.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Служит для предоставления доступа к ApplicationContext в POJO-классах.
 */
@Component("domainApplicationContextProvider")
public class ApplicationContextProvider implements ApplicationContextAware {

    private static ApplicationContext APPLICATION_CONTEXT;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        APPLICATION_CONTEXT = applicationContext;
    }

    public static ApplicationContext provide() {
        return APPLICATION_CONTEXT;
    }
}
