package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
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
public class TankerTypesService {
    TankerTypes tankerTypes;
    TankerTypeMapper mapper;

    public List<TankerTypeDto> getAll() {
        return tankerTypes.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }
}
