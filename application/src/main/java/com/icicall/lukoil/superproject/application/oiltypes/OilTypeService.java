package com.icicall.lukoil.superproject.application.oiltypes;

import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilTypeService {
    OilTypes oilTypes;
    OilTypeMapper mapper;

    public Optional<OilType> findByCode(String code) {
        return oilTypes.findByCode(code);
    }

    @Transactional
    public OilType save(OilType oilType) {
        return oilTypes.add(oilType);
    }

    public List<OilTypeDto> getAll(@NonNull OilTypeSearchCriteria searchCriteria) {
        return oilTypes.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public OilTypeDto get(UUID id) {
        return mapper.mapToDto(oilTypes.get(id));
    }
}
