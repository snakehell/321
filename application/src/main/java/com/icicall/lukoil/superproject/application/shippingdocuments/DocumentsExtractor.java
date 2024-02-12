package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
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
    public static <T extends DocumentText> Collection<T> get(Collection<DocumentText> documents, Class<T> type) {
        return Objects.requireNonNullElse(documents, Collections.emptyList())
                .stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
