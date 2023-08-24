package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationService {
    BusinessOperations businessOperations;
    BusinessOperationMapper mapper;

    public List<BusinessOperationDto> getAllByPlanBatchType(@NonNull PlanBatchType planBatchType) {
        return businessOperations.getAllByPlanBatchType(planBatchType)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public BusinessOperationDto get(UUID id) {
        return mapper.mapToDto(businessOperations.get(id));
    }

    public List<BusinessOperationDto> getAll() {
        return businessOperations.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

}
