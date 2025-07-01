package com.icicall.lukoil.superproject.db;

import com.icicall.lukoil.superproject.application.Entities;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.stream.Collectors;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntitiesImpl implements Entities {
    EntityManager em;

    @Override
    public <E, I> E get(I id, Class<E> clazz) {
        if (id == null) {
            return null;
        }
        return em.find(clazz, id);
    }

    @Override
    @Transactional
    public <E> E save(E entity) {
        return em.merge(entity);
    }

    @Override
    @Transactional
    public <E> Collection<E> save(Collection<E> entities) {
        return entities.stream()
                .map(this::save)
                .collect(Collectors.toList());
    }
}
