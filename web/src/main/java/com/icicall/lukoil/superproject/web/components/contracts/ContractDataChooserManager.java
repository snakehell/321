package com.icicall.lukoil.superproject.web.components.contracts;

import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;


@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractDataChooserManager {
    ContractService service;
    ResourceBundle messagesBundle;

    public List<ContractDataDto> search(ContractSearchCriteria searchCriteria) {

        if ((searchCriteria.getCustomerId() == null
                && !StringUtils.hasText(searchCriteria.getCustomerNameTemplate())
                && searchCriteria.getContractType() == null
                && CollectionUtils.isEmpty(searchCriteria.getTradeDocumentTypes()))
                && (!StringUtils.hasText(searchCriteria.getNumberTemplate())
                        || searchCriteria.getNumberTemplate().length() < 3)) {

            ToastAssistant.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return new ArrayList<>();
        }

        return service.getContractData(searchCriteria);
    }
}
