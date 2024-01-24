package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.domain.main.transportationorders.Document;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class DocumentsExtractor {
    public static <T extends Document> Collection<T> get(Collection<Document> documents, Class<T> type) {
        return Objects.requireNonNullElse(documents, Collections.emptyList())
                .stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
