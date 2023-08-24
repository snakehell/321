package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationNamingHelper {

    public String getDocumentNumber(BusinessOperationDto businessOperation) {
        if (businessOperation == null) {
            return "";
        }
        return businessOperation.getCode() + "/" + businessOperation.getName();
    }
}
