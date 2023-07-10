package com.icicall.lukoil.superproject.web.dictionaries.supplyconditions;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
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
public class SupplyConditionEditor implements EditorController<SupplyConditionDto> {
    @Getter
    SupplyConditionDto supplyCondition;

    @Override
    public void prepare(SupplyConditionDto supplyCondition) {
        this.supplyCondition = supplyCondition;
    }

    @Override
    public void save() {
        throw new UnsupportedOperationException();
    }
}
