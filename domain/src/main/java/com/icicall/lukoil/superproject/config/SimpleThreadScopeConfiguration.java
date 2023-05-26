package com.icicall.lukoil.superproject.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.SimpleThreadScope;

/**
 * Регистрирует thread-scope под именем {@code thread}.
 * Thread-scope бины создаются/существуют в рамках одного потока.
 * ВАЖНО: thread-scope бины не умеют самостоятельно уничтожаться.
 * При их использовании нужно быть аккуратными (см. warning в {@link SimpleThreadScope#registerDestructionCallback}.
 *
 * @see SimpleThreadScope
 */
@Configuration
public class SimpleThreadScopeConfiguration implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        beanFactory.registerScope("thread", new SimpleThreadScope());
    }
}
