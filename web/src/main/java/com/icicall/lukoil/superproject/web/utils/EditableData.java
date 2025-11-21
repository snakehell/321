package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class EditableData<E, P extends Identifiable<?>> {

    E entity;
    Function<Collection<P>, Optional<P>> positionSelector;

    public static <E, P extends Identifiable<?>> EditableData<E, P> of(E entity) {
        return of(entity, (Function<Collection<P>, Optional<P>>) null);
    }

    public static <E, P extends Identifiable<?>> EditableData<E, P> of(E entity, P position) {
        return of(entity, position.getId());
    }

    public static <E, P extends Identifiable<?>> EditableData<E, P> of(E entity, Object positionId) {
        return of(entity, (Predicate<P>) p -> Objects.equals(p.getId(), positionId));
    }

    public static <E, P extends Identifiable<?>> EditableData<E, P> of(E entity, Predicate<P> predicate) {
        return of(entity, (Function<Collection<P>, Optional<P>>) positions -> positions.stream()
                .filter(predicate)
                .findFirst());
    }

    public static <E, P extends Identifiable<?>> EditableData<E, P> of(E entity,
                                                                       Function<Collection<P>, Optional<P>> selector) {
        return new EditableData<>(entity, selector);
    }

    public void attemptPositionSelection(Collection<P> positions,
                                         Consumer<P> successHandler,
                                         Runnable fallback) {
        if (positionSelector == null) {
            return;
        }

        positionSelector.apply(positions)
                .ifPresentOrElse(successHandler, fallback);
    }
}
