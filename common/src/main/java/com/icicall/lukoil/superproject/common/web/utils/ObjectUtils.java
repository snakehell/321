package com.icicall.lukoil.superproject.common.web.utils;

import com.icicall.lukoil.superproject.common.Identifiable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ObjectUtils {

    public static <E, T> T extractField(E source, Function<E, T> fieldExtractor) {
        return extractField(source, fieldExtractor, null);
    }

    public static <E, T> T extractField(E source, Function<E, T> fieldExtractor, T defaultObj) {
        if (source == null) {
            return defaultObj;
        }
        return fieldExtractor.apply(source);
    }

    public static <E, T> T extractNotNullField(E source, Function<E, T> fieldExtractor, T defaultObj) {
        val result = extractField(source, fieldExtractor, defaultObj);

        return result == null
                ? defaultObj
                : result;
    }

    public static <E, R, C extends Collection<R>> C extractElementFieldsToCollection(
            @NonNull Collection<E> elements,
            @NonNull Function<E, R> extract,
            @NonNull Supplier<C> collectionSupplier) {
        return extractElementFieldsToStream(elements, extract)
                .collect(Collectors.toCollection(collectionSupplier));
    }

    public static <E, R, V, C extends Collection<V>> C extractElementFieldsToCollection(
            @NonNull Collection<E> elements,
            @NonNull Function<E, R> extract,
            @NonNull Function<R, V> subExtract,
            @NonNull Supplier<C> collectionSupplier) {
        return extractElementFieldsToStream(elements, extract)
                .map(subExtract)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(collectionSupplier));
    }

    public static <E, R> Stream<R> extractElementFieldsToStream(@NonNull Collection<E> elements,
                                                                @NonNull Function<E, R> extract) {
        return elements.stream()
                .map(extract)
                .filter(Objects::nonNull);
    }

    public static <E, T> boolean isFieldNull(E source, Function<E, T> fieldExtractor) {
        return extractField(source, fieldExtractor) == null;
    }

    public static <T> List<T> extractIds(Collection<? extends Identifiable<T>> objects) {
        return objects.stream()
                .map(o -> extractField(o, Identifiable::getId))
                .collect(Collectors.toList());
    }

    public static <S, I> Optional<I> findMatchingItem(S source,
                                                      Function<S, List<I>> itemsExtractor,
                                                      Predicate<I> matcher) {
        return itemsExtractor.apply(source)
                .stream()
                .filter(matcher)
                .findFirst();
    }
}
