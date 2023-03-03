package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.SearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementManager implements Serializable {
    final CargoMovementService service;

    @Getter
    List<CargoMovementDto> items;

    @Getter
    List<CargoMovementDto> selectedItems;

    @PostConstruct
    public void update() {
        items = service.getAll(SearchCriteria.builder()
                .build());

        selectedItems = new ArrayList<>();
    }

    public boolean isAllItemsSelected() {
        return !selectedItems.isEmpty() && selectedItems.size() == items.size();
    }

    public void selectDeselectItem(CargoMovementDto item) {
        if (item.isSelected()) {
            selectedItems.add(item);
        } else {
            selectedItems.remove(item);
        }
    }

    public void setAllItemsSelected(boolean allItemsSelected) {
        items.forEach(i -> i.setSelected(allItemsSelected));
        selectedItems.clear();
        if (allItemsSelected) {
            selectedItems.addAll(items);
        }
    }

    public CargoMovementDto create() {
        return CargoMovementDto.builder()
                .build();
    }

    public CargoMovementDto get(UUID id) {
        return service.get(id);
    }

    public CargoMovementDto copy(UUID id) {
        return service.get(id);
    }
}
