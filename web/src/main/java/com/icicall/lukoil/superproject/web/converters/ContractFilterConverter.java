package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractFilterConverter implements WorkplaceFilterConverter<ContractDto> {

    ContractService service;

    @Override
    public String convertToRaw(ContractDto contract) {
        return contract != null
                ? contract.getId().toString()
                : null;
    }

    @Override
    public ContractDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
