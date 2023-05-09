package com.icicall.lukoil.superproject.application;

public interface DtoMapper<E, D> {
    D mapToDto(E entity);
}
