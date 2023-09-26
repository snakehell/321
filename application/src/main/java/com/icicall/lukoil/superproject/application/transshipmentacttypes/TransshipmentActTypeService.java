package com.icicall.lukoil.superproject.application.transshipmentacttypes;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import lombok.AccessLevel;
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
public class TransshipmentActTypeService {
    TransshipmentActTypes transshipmentActTypes;
    TransshipmentActTypeMapper mapper;

    public List<TransshipmentActTypeDto> getAll() {
        return transshipmentActTypes.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }
}
