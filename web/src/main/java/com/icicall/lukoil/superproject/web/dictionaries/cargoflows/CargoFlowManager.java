package com.icicall.lukoil.superproject.web.dictionaries.cargoflows;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoFlowManager implements Serializable {
    final CargoFlowService cargoFlowService;

    @Getter
    final Filters filters;

    @Getter
    List<CargoFlowDto> items = Collections.emptyList();

    @PostConstruct
    public void init() {
        update();
    }

    public void update() {
        items = cargoFlowService.getAll(filters.toSearchCriteria());
    }

    public CargoFlowDto get(@NonNull UUID id) {
        return cargoFlowService.get(id);
    }

    public CargoFlowDto create() {
        return CargoFlowDto.builder()
                .active(true)
                .build();
    }

    public String getBusinessOperationsDisplay(List<BusinessOperationDto> businessOperations) {
        return businessOperations.stream()
                .map(BusinessOperationDto::getCode)
                .collect(Collectors.joining(", "));
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        CounterpartyDto producer;
        RouteNodeDto departurePoint;
        RouteNodeDto destinationPoint;
        SalesPlaceDto salesPlace;
        CargoType cargoType;
        Boolean active;
        List<BusinessOperationDto> businessOperations;

        final String username;

        public Filters(User currentUser) {
            this.username = currentUser.getUsername();
        }

        public CargoFlowSearchCriteria toSearchCriteria() {
            return CargoFlowSearchCriteria.builder()
                    .producerId(extractField(producer, CounterpartyDto::getId))
                    .departurePoint(departurePoint)
                    .destinationPoint(destinationPoint)
                    .salesPlaceId(extractField(salesPlace, SalesPlaceDto::getId))
                    .cargoType(cargoType)
                    .username(username)
                    .businessOperations(businessOperations)
                    .active(active)
                    .restricted(true)
                    .build();
        }
    }
}
