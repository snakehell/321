package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActNamingHelper {

    ResourceBundle applicationBundle;
    DocumentInfoNamingHelper documentInfoNamingHelper;

    public String getName(DocumentInfo documentInfo) {
        return getName(documentInfo, applicationBundle);
    }

    public String getName(DocumentInfo documentInfo, ResourceBundle messageFormats) {
        return documentInfoNamingHelper.getName(documentInfo,
                messageFormats,
                () -> getFallbackName(documentInfo));
    }

    private String getFallbackName(DocumentInfo documentInfo) {
        return Optional.ofNullable(documentInfo)
                .map(DocumentInfo::getDate)
                .map(DateUtils.getDateFormatter()::format)
                .map(d -> "(" + d + ")")
                .orElse(null);
    }
}
