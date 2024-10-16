package com.icicall.lukoil.superproject.upload.files.importer.impl;

import lombok.Value;

import java.util.Objects;
import java.util.function.Supplier;

@Value
public class Config<D, E> {
    DtoValidationStrategy<D> dtoValidationStrategy;
    EntitySearchStrategy<D, E> entitySearchStrategy;
    Supplier<E> newEntitySupplier;
    DtoMergeStrategy<D, E> dtoMergeStrategy;
    EntitySaveStrategy<E> entitySaveStrategy;

    public Config(
            DtoValidationStrategy<D> dtoValidationStrategy,
            EntitySearchStrategy<D, E> entitySearchStrategy,
            Supplier<E> newEntitySupplier,
            DtoMergeStrategy<D, E> dtoMergeStrategy,
            EntitySaveStrategy<E> entitySaveStrategy) {
        this.dtoValidationStrategy = Objects.requireNonNull(dtoValidationStrategy);
        this.entitySearchStrategy = Objects.requireNonNull(entitySearchStrategy);
        this.newEntitySupplier = Objects.requireNonNull(newEntitySupplier);
        this.dtoMergeStrategy = Objects.requireNonNull(dtoMergeStrategy);
        this.entitySaveStrategy = Objects.requireNonNull(entitySaveStrategy);
    }
}
