package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentNamingHelper {

    DocumentInfoNamingHelper documentInfoNamingHelper;

    public String getName(Collection<DocumentInfo> shippingDocuments) {
        if (CollectionUtils.isEmpty(shippingDocuments)) {
            return null;
        }

        return shippingDocuments.stream()
                .map(this::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; "));
    }

    private String getName(DocumentInfo shippingDocumentInfo) {
        return documentInfoNamingHelper.getName(shippingDocumentInfo, () -> getFallbackName(shippingDocumentInfo));
    }

    private String getFallbackName(DocumentInfo shippingDocumentInfo) {
        if (shippingDocumentInfo != null) {
            String number = shippingDocumentInfo.getNumber();
            LocalDate date = shippingDocumentInfo.getDate();

            if (date == null) {
                return number;
            }

            if (StringUtils.isBlank(number)) {
                return DateUtils.getDateFormatter().format(date);
            }
        }

        return null;
    }
}
