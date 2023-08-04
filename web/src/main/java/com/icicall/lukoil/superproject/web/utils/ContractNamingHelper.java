package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractNamingHelper {
    ResourceBundle applicationBundle;

    public String getDocumentNumber(ContractDto contractDto) {
        if (contractDto == null) {
            return "";
        }

        return getDocumentNumber(contractDto.getRegistryNumber(), contractDto.getAdditionalAgreementNumber());
    }

    public String getDocumentNumber(String registryNumber, String additionalAgreementNumber) {
        if (StringUtils.isBlank(additionalAgreementNumber)) {
            return registryNumber;
        }

        String agreementLabel = applicationBundle.getString("additionalAgreementShortLabel");
        return String.format("%s (%s %s)", registryNumber, agreementLabel, additionalAgreementNumber);
    }
}
