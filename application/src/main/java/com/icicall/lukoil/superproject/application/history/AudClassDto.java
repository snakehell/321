package com.icicall.lukoil.superproject.application.history;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Id;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.Arrays;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AudClassDto implements Serializable {

    String simpleName;
    String canonicalName;
    IdType idType;

    public static <T> AudClassDto of(Class<T> clazz) {
        return AudClassDto.builder()
                .simpleName(clazz.getSimpleName())
                .canonicalName(clazz.getCanonicalName())
                .idType(extractIdType(clazz))
                .build();
    }

    private static <T> IdType extractIdType(Class<T> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Id.class))
                .findAny()
                .map(Field::getType)
                .map(IdType::getByType)
                .orElseThrow(() -> new RuntimeException("Id field not found in class " + clazz.getSimpleName()));
    }

    @AllArgsConstructor
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum IdType {
        UUID(java.util.UUID.class),
        INTEGER(Integer.class),
        LONG(Long.class),
        STRING(String.class);

        Class<?> type;

        public static IdType getByType(Class<?> type) {
            return Arrays.stream(IdType.values())
                    .filter(id -> id.type == type)
                    .findAny()
                    .orElseThrow(() -> new RuntimeException("Id type " + type.getSimpleName() + " not supported"));
        }
    }
}
