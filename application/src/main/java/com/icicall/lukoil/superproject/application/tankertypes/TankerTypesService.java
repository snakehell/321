package com.icicall.lukoil.superproject.application.tankertypes;

import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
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
public class TankerTypesService {
    TankerTypes tankerTypes;
    TankerTypeMapper tankerTypeMapper;
    TankerSubTypeMapper tankerSubTypeMapper;
    TankerSubSubTypeMapper tankerSubSubTypeMapper;

    public List<TankerTypeDto> getAll() {
        return tankerTypes.getAll()
                .stream()
                .map(tankerTypeMapper::mapToDto)
                .collect(toList());
    }

    public TankerTypeDto getType(@NonNull UUID id) {
        return tankerTypeMapper.mapToDto(tankerTypes.getType(id));
    }

    public TankerSubTypeDto getSubType(@NonNull UUID id) {
        return tankerSubTypeMapper.mapToDto(tankerTypes.getSubType(id));
    }

    public TankerSubSubTypeDto getSubSubType(@NonNull UUID id) {
        return tankerSubSubTypeMapper.mapToDto(tankerTypes.getSubSubType(id));
    }
}
