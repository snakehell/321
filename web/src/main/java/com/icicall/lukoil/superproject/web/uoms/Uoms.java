package com.icicall.lukoil.superproject.web.uoms;

import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Uoms {
    List<UomDto> values;

    public Uoms(UomService service) {
        this.values = service.getAll(UomSearchCriteria.builder().build());
    }

    public List<UomDto> getValues() {
        return Collections.unmodifiableList(values);
    }

    public UomDto getByCode(String code) {
        return values.stream()
                .filter(u -> Objects.equals(u.getCode(), code))
                .findFirst()
                .orElseThrow();
    }

    public UomDto getUomBy(ShipmentConditionDto shipmentCondition, CargoType cargoType) {
        return shipmentCondition != null && shipmentCondition.isSea() && cargoType == CargoType.OIL
                ? getByCode(KsssCodeConstants.Uom.TON_ASTM)
                : getByCode(KsssCodeConstants.Uom.TON);
    }
}
