package com.icicall.lukoil.superproject.web.summary;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNullElse;

@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class SummaryInfo<E> {

    final Predicate<E> selectedFilter;

    @Getter
    long count = 0;

    protected SummaryInfo() {
        this.selectedFilter = i -> true;
    }

    protected SummaryInfo(Predicate<E> selectedFilter) {
        this.selectedFilter = selectedFilter;
    }

    public void recalculate(Collection<E> items) {
        recalculate(items.stream());
    }

    public void recalculate(Stream<E> items) {
        reset();

        items.filter(selectedFilter)
                .forEach(i -> {
                    count++;
                    addItem(i);
                });
    }

    public void reset() {
        resetCount();
        resetValues();
    }

    private void resetCount() {
        count = 0;
    }

    protected <T> T sum(E item,
                        T defaultValue,
                        T augend,
                        Function<E, T> mapper,
                        BinaryOperator<T> operation) {

        T addend = requireNonNullElse(mapper.apply(item), defaultValue);
        return operation.apply(augend, addend);
    }

    protected BigDecimal sum(E item,
                             BigDecimal augend,
                             Function<E, BigDecimal> mapper) {

        return sum(item, BigDecimal.ZERO, augend, mapper, BigDecimal::add);
    }

    protected abstract void resetValues();

    protected abstract void addItem(E item);
}
