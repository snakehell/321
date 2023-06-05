package com.icicall.lukoil.superproject.application;

public interface Entities {

    <E, I> E get(I id, Class<E> clazz);
}
