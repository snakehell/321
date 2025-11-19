package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.ResourceBundle;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentInfoNamingHelper {

    ResourceBundle applicationBundle;

    public String getName(Collection<DocumentInfo> items, String delimiter) {
        if (CollectionUtils.isEmpty(items)) {
            return "";
        }

        return items.stream()
                .map(this::getName)
                .collect(Collectors.joining(delimiter));
    }

    public String getName(DocumentInfo documentInfo) {
        return getName(documentInfo, applicationBundle, () -> null);
    }

    public String getName(DocumentInfo documentInfo, @NonNull Supplier<String> fallbackSupplier) {
        return getName(documentInfo, applicationBundle, fallbackSupplier);
    }

    public String getName(DocumentInfo documentInfo,
                          @NonNull ResourceBundle messageFormats,
                          @NonNull Supplier<String> fallbackSupplier) {

        if (documentInfo != null && documentInfo.isValid()) {
            return format(messageFormats.getString("numberFromDateFormat"),
                    documentInfo.getNumber(),
                    DateUtils.getDateFormatter().format(documentInfo.getDate()));
        }

        return fallbackSupplier.get();
    }
}
