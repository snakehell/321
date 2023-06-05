package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessOperationService {
    BusinessOperations businessOperations;
    BusinessOperationMapper mapper;

    public Optional<BusinessOperation> findByCode(String code) {
        return businessOperations.findByCode(code);
    }

    public List<BusinessOperationDto> getAll() {
        return businessOperations.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public BusinessOperationDto getByCode(String code) {
        return findByCode(code)
                .map(mapper::mapToDto)
                .orElseThrow();
    }
}
