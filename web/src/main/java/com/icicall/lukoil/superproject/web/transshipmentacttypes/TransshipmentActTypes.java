package com.icicall.lukoil.superproject.web.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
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

    /**
     * Возвращает значение "Акт приема", если в типе базового документа
     * проставлено значение отличное от "Акт приема". <br/>
     * Если в документе указано значение "Акт приема", то возвращаются
     * все значения, отличные от "Акт приема" с соответсвующими условиями отгрузки.
     * @return список доступных типов.
     */
    public List<TransshipmentActTypeDto> getAvailableActTypes(TransshipmentActPositionDto position) {
        TransshipmentActTypeDto baseActType = position.getTransshipmentAct().getActType();

        if (baseActType.getActionType() == ActionType.RECEIPT) {
            return getValues()
                    .stream()
                    .filter(t -> t.getActionType() != ActionType.RECEIPT)
                    .filter(t -> t.getShipmentConditions().contains(
                            position.getTransshipmentAct().getShipmentCondition()))
                    .collect(Collectors.toList());
        }

        return getValuesByActionType(ActionType.RECEIPT);
    }
}
