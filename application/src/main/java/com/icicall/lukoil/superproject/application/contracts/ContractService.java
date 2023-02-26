package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.SearchCriteria;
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

    public Optional<Contract> findByCode(String code) {
        return contracts.findByCode(code);
    }

    @Transactional
    public Contract save(Contract contract) {
        return contracts.add(contract);
    }

    public List<ContractDto> getAll(@NonNull SearchCriteria searchCriteria) {
        return contracts.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public ContractDto get(UUID id) {
        return mapper.mapToDto(contracts.get(id));
    }
}
