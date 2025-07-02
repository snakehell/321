package com.icicall.lukoil.superproject.application.cargoflows;

import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.domain.main.cargoflows.CargoFlow;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoFlowService {
    CargoFlows cargoFlows;
    CargoFlowMapper mapper;

    @Transactional
    public CargoFlow save(CargoFlowDto cargoFlow) {
        return cargoFlows.add(mapper.mapToEntity(cargoFlow));
    }

    public CargoFlowDto get(UUID id) {
        return mapper.mapToDto(cargoFlows.get(id));
    }

    public List<CargoFlowDto> getAll(@NonNull CargoFlowSearchCriteria searchCriteria) {
        return cargoFlows.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public Optional<CargoFlowDto> findSingle(@NonNull CargoFlowSearchCriteria searchCriteria) {
        return cargoFlows.findSingle(searchCriteria)
                .map(mapper::mapToDto);
    }

    public List<CargoFlowDto> findCargoFlowsForPlannedOrders(CargoType cargoType) {
        val searchCriteria = CargoFlowSearchCriteria.builder()
                .transportable(true)
                .active(true)
                .cargoType(cargoType)
                .build();

        return getAll(searchCriteria);
    }
}
