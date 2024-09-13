package com.icicall.lukoil.superproject.application.cargoacceptance;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeReportDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoAcceptanceTypeService {

    CargoAcceptanceTypes cargoAcceptanceTypes;
    CargoAcceptanceTypeReportQuery cargoAcceptanceTypeReportQuery;
    CargoAcceptanceTypeMapper mapper;

    public List<CargoAcceptanceTypeDto> getAll(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria) {
        return cargoAcceptanceTypes.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<CargoAcceptanceTypeReportDto> getReports(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria) {
        return cargoAcceptanceTypeReportQuery.perform(searchCriteria);
    }

    public CargoAcceptanceTypeDto get(@NonNull UUID id) {
        return mapper.mapToDto(cargoAcceptanceTypes.get(id));
    }

    @Transactional
    public RequestResult<CargoAcceptanceTypeDto> save(CargoAcceptanceTypeDto cargoAcceptanceType) {
        if (cargoAcceptanceTypes.isNameUsed(cargoAcceptanceType.getId(), cargoAcceptanceType.getName())) {
            return RequestResult.buildFailureRequestResult(cargoAcceptanceType, "recordNameAlreadyUsed");
        }

        cargoAcceptanceTypes.add(mapper.mapToEntity(cargoAcceptanceType));

        return RequestResult.buildSuccessRequestResult(cargoAcceptanceType);
    }

    @Transactional
    public void remove(@NonNull UUID id) {
        cargoAcceptanceTypes.remove(id);
    }
}
