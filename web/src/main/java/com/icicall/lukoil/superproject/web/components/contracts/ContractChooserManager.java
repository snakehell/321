package com.icicall.lukoil.superproject.web.components.contracts;

import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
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
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.reverseOrder;


@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractChooserManager {
    ContractService service;
    ResourceBundle messagesBundle;

    public List<ContractDto> search(ContractSearchCriteria searchCriteria) {

        if ((searchCriteria.getCustomerId() == null
                && !StringUtils.hasText(searchCriteria.getCustomerNameTemplate())
                && searchCriteria.getContractType() == null
                && CollectionUtils.isEmpty(searchCriteria.getTradeDocumentTypes()))
                && (!StringUtils.hasText(searchCriteria.getNumberTemplate())
                        || searchCriteria.getNumberTemplate().length() < 3)) {

            ToastAssistant.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return new ArrayList<>();
        }

        return service.getAll(searchCriteria).stream()
                .sorted(Comparator.comparing(ContractDto::getFullNumber, reverseOrder())
                        .thenComparing(ContractDto::getAdditionalAgreementNumber, nullsFirst(reverseOrder())))
                .collect(Collectors.toList());
    }
}
