package com.icicall.lukoil.superproject.application.transshipmentacttypes;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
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
public class TransshipmentActTypeService {
    TransshipmentActTypes transshipmentActTypes;
    TransshipmentActTypeMapper mapper;

    public List<TransshipmentActTypeDto> getAll(@NonNull TransshipmentActTypeSearchCriteria searchCriteria) {
        return transshipmentActTypes.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public Optional<TransshipmentActTypeDto> find(@NonNull TransshipmentActTypeSearchCriteria searchCriteria) {
        return transshipmentActTypes.find(searchCriteria)
                .map(mapper::mapToDto);
    }
}
