package com.icicall.lukoil.superproject.application;

public interface EntityMapper<E, D> {
    E mapToEntity(D dto);
}
