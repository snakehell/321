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

        if (StringUtils.isBlank(contract.getAdditionalAgreementNumber())) {
            return contract.getRegistryNumber();
        }

        String agreementLabel = applicationBundle.getString("additionalAgreementShortLabel");

        return String.format("%s (%s %s)",
                contract.getRegistryNumber(),
                agreementLabel,
                contract.getAdditionalAgreementNumber());
    }
}
