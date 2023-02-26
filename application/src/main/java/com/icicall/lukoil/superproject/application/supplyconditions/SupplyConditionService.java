package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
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
public class SupplyConditionService {
    SupplyConditions supplyConditions;

    public Optional<SupplyCondition> findByCode(String code) {
        return supplyConditions.findByCode(code);
    }

    @Transactional
    public SupplyCondition save(SupplyCondition supplyCondition) {
        return supplyConditions.add(supplyCondition);
    }
}
