package com.icicall.lukoil.superproject.application.downloadreports.pipeoilsupplies;

import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.pipeoilsupplies.PipeOilSuppliesSearchCriteria;
import lombok.NonNull;

public interface PipeOilSuppliesPrintedFormQuery {
    PipeOilSuppliesPrintedForm perform(@NonNull PipeOilSuppliesSearchCriteria searchCriteria);
}
