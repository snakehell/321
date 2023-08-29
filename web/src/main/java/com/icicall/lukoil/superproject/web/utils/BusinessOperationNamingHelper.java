package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.stream.Collectors;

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

    public String convertToCodesString(Collection<BusinessOperationDto> businessOperations) {
        if (CollectionUtils.isEmpty(businessOperations)) {
            return null;
        }

        return businessOperations.stream()
                .map(BusinessOperationDto::getCode)
                .collect(Collectors.joining(", "));
    }
}
