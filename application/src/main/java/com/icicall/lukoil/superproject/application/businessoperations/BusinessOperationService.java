package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationService {
    BusinessOperations businessOperations;
    BusinessOperationMapper mapper;

    public List<BusinessOperationDto> getAll(@NonNull BusinessOperationSearchCriteria searchCriteria) {
        return businessOperations.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }
}
