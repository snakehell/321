package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShippingDocumentInfoDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentNamingHelper {

    ResourceBundle applicationBundle;

    public String getName(Collection<ShippingDocumentInfoDto> shippingDocuments) {
        if (CollectionUtils.isEmpty(shippingDocuments)) {
            return null;
        }

        return shippingDocuments.stream()
                .map(this::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; "));
    }

    private String getName(ShippingDocumentInfoDto shippingDocumentInfo) {
        String number = shippingDocumentInfo.getRouteTelegramNumber();
        LocalDate date = shippingDocumentInfo.getRouteTelegramDate();

        if (date == null) {
            return number;
        }

        String formattedDate = DateUtils.getDateFormatter().format(date);

        if (StringUtils.isBlank(number)) {
            return formattedDate;
        }

        return MessageFormat.format(applicationBundle.getString("numberFromDateFormat"), number, formattedDate);
    }
}
