package com.icicall.lukoil.superproject.application.history;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class HistoryUtils {

    public static Set<Field> getIdFields(Class<?> entityClass) {
        List<Field> fields = new ArrayList<>(entityClass.getDeclaredFields().length
                + entityClass.getSuperclass().getDeclaredFields().length);
        fields.addAll(Arrays.asList(entityClass.getDeclaredFields()));
        fields.addAll(Arrays.asList(entityClass.getSuperclass().getDeclaredFields()));

        return fields.stream()
                .filter(field -> field.isAnnotationPresent(Id.class))
                .collect(Collectors.toSet());
    }
}
