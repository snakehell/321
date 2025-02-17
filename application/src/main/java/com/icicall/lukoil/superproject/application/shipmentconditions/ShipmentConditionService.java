package com.icicall.lukoil.superproject.application.shipmentconditions;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.AccessLevel;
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
public class ShipmentConditionService {
    ShipmentConditions shipmentConditions;
    ShipmentConditionMapper mapper;

    public Optional<ShipmentCondition> findByCode(String code) {
        return shipmentConditions.findByCode(code);
    }

    public Optional<ShipmentConditionDto> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        return shipmentConditions.findByCode(code, externalEncodingDictionaryBelonging)
                .map(mapper::mapToDto);
    }

    public List<ShipmentConditionDto> getAll() {
        return shipmentConditions.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<ShipmentConditionDto> getAvailableShipmentCondition(String username) {
        return shipmentConditions.getAllWithRestrictions(username)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public ShipmentConditionDto getByCode(String code) {
        return findByCode(code)
                .map(mapper::mapToDto)
                .orElseThrow();
    }

    public ShipmentConditionDto get(UUID id) {
        return mapper.mapToDto(shipmentConditions.get(id));
    }
}
