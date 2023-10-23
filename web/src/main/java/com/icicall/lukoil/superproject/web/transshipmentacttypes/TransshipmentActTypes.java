package com.icicall.lukoil.superproject.web.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActTypes {
    List<TransshipmentActTypeDto> values;

    public TransshipmentActTypes(TransshipmentActTypeService service) {
        this.values = service.getAll(TransshipmentActTypeSearchCriteria.builder()
                .build());
        this.values.sort(Comparator.comparing(TransshipmentActTypeDto::getName));
    }

    public List<TransshipmentActTypeDto> getValues() {
        return Collections.unmodifiableList(values);
    }

    public List<TransshipmentActTypeDto> getValuesByActionType(ActionType actionType) {
        if (actionType == null) {
            return Collections.emptyList();
        }

        return values.stream()
                .filter(v -> v.getActionType().equals(actionType))
                .collect(Collectors.toUnmodifiableList());
    }
}
