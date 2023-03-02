package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.SearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementManager implements Serializable {
    final CargoMovementService service;
    final CargoMovementCopyStrategy copyStrategy;

    @Getter
    List<CargoMovementDto> items;

    @Getter
    @Setter
    boolean allSelected;

    @PostConstruct
    public void update() {
        items = service.getAll(SearchCriteria.builder()
                .build());
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(CargoMovementDto::isSelected);
    }


    public CargoMovementDto create() {
        return CargoMovementDto.builder()
                .build();
    }

    public CargoMovementDto get(UUID id) {
        return service.get(id);
    }

    public CargoMovementDto copy(UUID id) {
        return copyStrategy.copy(service.get(id));
    }
}
