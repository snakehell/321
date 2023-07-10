package com.icicall.lukoil.superproject.web.dictionaries.supplydirections;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SupplyDirectionEditor implements EditorController<SupplyDirectionDto> {
    @Getter
    SupplyDirectionDto supplyDirection;

    @Override
    public void prepare(SupplyDirectionDto supplyDirection) {
        this.supplyDirection = supplyDirection;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
