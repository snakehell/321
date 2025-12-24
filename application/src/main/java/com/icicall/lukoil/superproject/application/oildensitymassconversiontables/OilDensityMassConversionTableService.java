package com.icicall.lukoil.superproject.application.oildensitymassconversiontables;

import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTableDto;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTablePositionDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilDensityMassConversionTableService {
    OilDensityMassConversionTables oilDensityMassConversionTables;
    OilDensityMassConversionTableMapper mapper;
    OilDensityMassConversionTablePositionMapper positionMapper;

    public List<OilDensityMassConversionTableDto> getAll() {
        return oilDensityMassConversionTables.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public Optional<OilDensityMassConversionTablePositionDto> findPosition(@NonNull String code,
                                                                           @NonNull BigDecimal density20) {
        return oilDensityMassConversionTables.findPosition(code, density20)
                .map(positionMapper::mapToDto)
                .or(Optional::empty);
    }
}
