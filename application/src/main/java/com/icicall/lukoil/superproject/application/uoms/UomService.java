package com.icicall.lukoil.superproject.application.uoms;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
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
public class UomService {
    Uoms uoms;
    UomMapper mapper;

    public Optional<Uom> findByCode(String code) {
        return uoms.findByCode(code);
    }

    public UomDto getByCode(String code) {
        return findByCode(code)
                .map(mapper::mapToDto)
                .orElseThrow();
    }

    public List<UomDto> getAll(@NonNull UomSearchCriteria searchCriteria) {
        return uoms.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public UomDto getUomBy(ShipmentConditionDto shipmentCondition, CargoType cargoType) {
        return shipmentCondition != null && shipmentCondition.isSea() && cargoType == CargoType.OIL
                ? getByCode(KsssCodeConstants.Uom.TON_ASTM)
                : getByCode(KsssCodeConstants.Uom.TON);
    }
}
