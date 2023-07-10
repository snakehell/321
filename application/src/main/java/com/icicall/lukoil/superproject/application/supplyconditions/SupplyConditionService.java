package com.icicall.lukoil.superproject.application.supplyconditions;

import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyConditionService {
    SupplyConditions supplyConditions;
    SupplyConditionMapper mapper;

    public Optional<SupplyCondition> findByCode(String code) {
        return supplyConditions.findByCode(code);
    }

    @Transactional
    public SupplyCondition save(SupplyCondition supplyCondition) {
        return supplyConditions.add(supplyCondition);
    }

    public SupplyConditionDto get(UUID id) {
        return mapper.mapToDto(supplyConditions.get(id));
    }

    public List<SupplyConditionDto> getAll(@NonNull SupplyConditionSearchCriteria searchCriteria) {
        return supplyConditions.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }
}
