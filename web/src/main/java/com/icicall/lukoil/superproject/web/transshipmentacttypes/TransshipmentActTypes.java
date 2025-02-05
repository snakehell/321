package com.icicall.lukoil.superproject.web.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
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
     * Метод для выбора доступных типов актов предыдущего плеча. <br/>
     * Возвращает значение "Акт приема", если в типе базового документа
     * проставлено значение отличное от "Акт приема". <br/>
     * Если в документе указано значение "Акт приема", то возвращаются все не сторонние значения
     * с типом "Отгрузка" с соответствующими условиями отгрузки.
     * @return список доступных типов.
     */
    public List<TransshipmentActTypeDto> getAvailableActTypes(ActionType prevActionType,
                                                              ShipmentConditionDto prevShipmentCondition) {
        if (prevActionType == ActionType.RECEIPT) {
            return getValues()
                    .stream()
                    .filter(t -> t.getActionType() == ActionType.DISPATCH)
                    .filter(t -> !t.isOutside())
                    .filter(t -> t.getShipmentConditions().contains(prevShipmentCondition))
                    .collect(Collectors.toList());
        }

        return getValuesByActionType(ActionType.RECEIPT);
    }

    public TransshipmentActTypeDto getByActionTypeAndShipmentCondition(
            @NonNull ActionType actionType,
            @NonNull ShipmentConditionDto shipmentCondition) {

        return getValuesByActionType(actionType)
                .stream()
                .filter(t -> t.isShipmentConditionPresent(shipmentCondition.getCode()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No act type found with action type "
                        + actionType + " and shipment condition "
                        + shipmentCondition.getCode()));
    }
}
