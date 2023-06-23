package com.icicall.lukoil.superproject.utils;

import com.icicall.lukoil.superproject.domain.main.history.CustomRevisionEntity;
import org.hibernate.envers.RevisionListener;

/**
 * Ищет имя пользователя в session-scope кэше и проставляет его в ревизию.
 */
public class CustomRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        // Используем applicationContext вместо прямого inject'а, т.к. прямой inject работает неправильно
        // (бин UsernameThreadCache инициализируется при запуске бина/первом запуске метода
        // и в дальнейшем не заменяется на другой при смене Thread'а)
        UsernameThreadCache usernameHolder = ApplicationContextProvider.provide()
                .getBean(UsernameThreadCache.class);

        CustomRevisionEntity revision = (CustomRevisionEntity) revisionEntity;
        revision.setUsername(usernameHolder.getUsername());
    }
}
