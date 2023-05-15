package com.icicall.lukoil.superproject.application;

import com.icicall.lukoil.superproject.common.Identifiable;
import org.mapstruct.ObjectFactory;
import org.mapstruct.TargetType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

public abstract class AbstractEntityMapper<E, D extends Identifiable<I>, I> implements EntityMapper<E, D> {

    @Autowired
    Entities entities;

    @ObjectFactory
    @Transactional(readOnly = true)
    protected E getOrDefault(D dto, @TargetType Class<E> clazz) {
        E entity = null;
        I id = dto.getId();

        if (id != null) {
            entity = entities.get(id, clazz);
        }

        if (entity == null) {
            entity = newInstance();
        }

        return entity;
    }

    protected abstract E newInstance();
}
