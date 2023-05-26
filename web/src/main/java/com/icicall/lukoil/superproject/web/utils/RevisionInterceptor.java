package com.icicall.lukoil.superproject.web.utils;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.utils.UsernameThreadCache;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис по добавлению имя пользователя в thread-scope кэш.
 */
@Aspect
@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RevisionInterceptor {
    User currentUser;
    ApplicationContext applicationContext;

    /**
     * Сохраняет имя пользователя в thread-scope кэше при вызове ревизуемых методов.
     */
    @Before("@annotation(com.icicall.lukoil.superproject.application.RevisionService)")
    public void revisionServiceCall() {
        saveUsernameInCache(currentUser.getUsername());
    }

    /**
     * Сохраняет имя пользователя в thread-scope кэше при вызове сервисов.
     * Только для транзакционных методов, не помеченных как readOnly.
     */
    @Before("@within(org.springframework.stereotype.Service)"
            + " && @annotation(org.springframework.transaction.annotation.Transactional)")
    public void serviceTransactionalMethodCall(JoinPoint thisJoinPoint) {
        MethodSignature signature = (MethodSignature) thisJoinPoint.getSignature();
        Transactional transactional = signature.getMethod()
                .getAnnotation(Transactional.class);

        if (!transactional.readOnly()) {
            saveUsernameInCache(currentUser.getUsername());
        }
    }

    /**
     * Сохраняет имя пользователя в thread-scope кэше.
     */
    private void saveUsernameInCache(String username) {
        try {
            UsernameThreadCache usernameHolder = applicationContext.getBean(UsernameThreadCache.class);
            usernameHolder.setUsername(username);
        } catch (Exception exception) {
            log.error("Error on processing message", exception);
        }
    }
}
