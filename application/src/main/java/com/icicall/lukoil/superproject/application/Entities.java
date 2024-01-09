package com.icicall.lukoil.superproject.application;

import javax.validation.constraints.NotNull;

public interface Entities {

    <E, I> E get(I id, Class<E> clazz);

    <E> E save(@NotNull E entity);
}
