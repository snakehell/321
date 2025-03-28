package com.icicall.lukoil.superproject.application;

import com.icicall.lukoil.superproject.common.Identifiable;
import org.mapstruct.ObjectFactory;
import org.mapstruct.TargetType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

public abstract class AbstractEntityMapper<E, D extends Identifiable<I>, I> implements EntityMapper<E, D> {
    private static final Object STUB = new Object();

    @Autowired
    Entities entities;

    @FullMapping
    @Override
    public abstract E mapToEntity(D source);

    @ObjectFactory
    @Transactional(readOnly = true)
    protected E getOrDefault(D dto, @TargetType Class<E> clazz) {
        E entity = null;
        I id = dto.getId();

        if (id != null) {
            entity = entities.get(id, clazz);
        }

        if (entity == null) {
            entity = getDefaultEntity();
        }

        return entity;
    }

    @Transactional(readOnly = true)
    public E getEntity(D dto) {
        if (dto == null) {
            return null;
        }
        I id = dto.getId();

        if (id == null) {
            return null;
        }

        Class<?> clazz = getDefaultEntity().getClass();
        return (E) entities.get(id, clazz);
    }

    private E getDefaultEntity() {
        return getDefaultEntity(STUB);
    }

    protected abstract E getDefaultEntity(Object stub);
}
