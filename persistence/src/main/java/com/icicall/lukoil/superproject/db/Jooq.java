package com.icicall.lukoil.superproject.db;

import lombok.AllArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.conf.RenderNameCase;
import org.jooq.conf.RenderQuotedNames;
import org.jooq.exception.TooManyRowsException;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@AllArgsConstructor
public class Jooq {

    @PersistenceContext
    private EntityManager entityManager;

    public DSLContext create() {
        // TODO: use resource injection for data source?
        DSLContext context = DSL.using(getDataSource(), SQLDialect.POSTGRES);
        context.configuration()
                .settings()
                .withRenderNameCase(RenderNameCase.AS_IS)
                .withRenderQuotedNames(RenderQuotedNames.NEVER);
        return context;
    }

    private DataSource getDataSource() {
        return (DataSource) entityManager.getEntityManagerFactory()
                .getProperties()
                .get("hibernate.connection.datasource");
    }

    public <E> List<E> fetch(org.jooq.Query query) {
        return fetch(query, null);
    }

    public <E> List<E> fetch(org.jooq.Query query, Class<E> type) {
        javax.persistence.Query jpaQuery = type == null
                ? entityManager.createNativeQuery(query.getSQL())
                : entityManager.createNativeQuery(query.getSQL(), type);

        List<Object> values = query.getBindValues();
        for (int i = 0; i < values.size(); i++) {
            jpaQuery.setParameter(i + 1, values.get(i));
        }

        @SuppressWarnings("unchecked")
        List<E> result = jpaQuery.getResultList();
        return result;
    }

    public <E> E fetchSingle(org.jooq.Query query, Class<E> type) {
        return fetchOptional(query, type)
                .orElseThrow(NoSuchElementException::new);
    }

    public <E> Optional<E> fetchOptional(org.jooq.Query query, Class<E> type) {
        List<E> result = fetch(query, type);

        if (result.size() > 1) {
            throw new TooManyRowsException();
        }

        return result.stream()
                .findFirst();
    }
}
