package com.icicall.lukoil.superproject.web.utils;

import com.icicall.lukoil.superproject.common.contracts.ContractContentDto;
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

    public String getDocumentNumber(ContractContentDto contract) {
        if (contract == null) {
            return "";
        }
        return buildDocumentNumber(contract.getFullNumber(), contract.getAdditionalAgreementNumber());
    }

    public String getDocumentRegistryNumber(ContractContentDto contract) {
        if (contract == null) {
            return "";
        }

        return buildDocumentNumber(contract.getRegistryNumber(), contract.getAdditionalAgreementNumber());
    }

    private String buildDocumentNumber(String contractNumber, String additionalAgreementNumber) {
        if (StringUtils.isBlank(additionalAgreementNumber)) {
            return contractNumber;
        }

        String agreementLabel = applicationBundle.getString("additionalAgreementShortLabel");

        return String.format("%s (%s %s)",
                contractNumber,
                agreementLabel,
                additionalAgreementNumber);
    }
}
