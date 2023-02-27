package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractSearchStrategy implements EntitySearchStrategy<ContractDto, Contract> {
    ContractService contractService;

    @Override
    public Contract findCorrespondingEntity(ContractDto dto, Status.Builder<Contract> status) {
        return contractService.findByCode(dto.getContractNumber())
                .orElse(null);
    }
}
