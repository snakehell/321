package com.icicall.lukoil.superproject.web.components.supplyconditions;

import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyConditionChooserManager {
    SupplyConditionService service;

    public List<SupplyConditionDto> search(SupplyConditionSearchCriteria searchCriteria) {
        return service.getAll(searchCriteria);
    }
}
