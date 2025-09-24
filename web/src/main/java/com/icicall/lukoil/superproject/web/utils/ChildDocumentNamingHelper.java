package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChildDocumentNamingHelper {

    ResourceBundle applicationBundle;

    public String getName(Collection<ChildDocumentDto> childDocuments) {
        return childDocuments.stream()
                .map(this::getName)
                .collect(Collectors.joining("; "));
    }

    private String getName(ChildDocumentDto childDocument) {
        String number = childDocument.getDocumentNumber();
        String formattedDate = DateUtils.getDateFormatter().format(childDocument.getDocumentDate());
        String additionalInfo = switch (childDocument.getChildDocumentType()) {
            case NEXT_ACT -> formatWithParentheses(childDocument.getVehicleNumber());
            case SHORTAGE -> formatWithParentheses(childDocument.getInventoryPositionNumber());
        };

        return MessageFormat.format(applicationBundle.getString("childDocumentNumberFormat"),
                number, formattedDate, additionalInfo);
    }

    private String formatWithParentheses(String value) {
        return !StringUtils.isBlank(value)
                ? String.format(" (%s)", value)
                : "";
    }
}
