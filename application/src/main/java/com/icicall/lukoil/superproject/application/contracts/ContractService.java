package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractService {
    Contracts contracts;
    ContractMapper mapper;
    ContractPositionMapper contractPositionMapper;
    ContractDataQuery contractDataQuery;

    public Optional<Contract> findByCode(String code) {
        return contracts.findByCode(code);
    }

    @Transactional
    public Contract save(Contract contract) {
        return contracts.add(contract);
    }

    public List<ContractDto> getAll(@NonNull ContractSearchCriteria contractSearchCriteria) {
        return contracts.getAll(contractSearchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<ContractDataDto> getContractData(@NonNull ContractSearchCriteria contractSearchCriteria) {
        return contractDataQuery.perform(contractSearchCriteria);
    }

    public ContractDto get(UUID id) {
        return mapper.mapToDto(contracts.get(id));
    }

    public ContractPositionDto getPosition(UUID id) {
        return contractPositionMapper.mapToDto(contracts.getPosition(id));
    }
}
