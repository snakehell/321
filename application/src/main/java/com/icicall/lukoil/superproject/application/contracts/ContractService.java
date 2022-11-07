package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.domain.contracts.Contract;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractService {
    Contracts contracts;

    public Optional<Contract> findByCode(String code) {
        return contracts.findByCode(code);
    }

    @Transactional
    public Contract save(Contract contract) {
        return contracts.add(contract);
    }
}
