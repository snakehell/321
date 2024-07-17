package com.icicall.lukoil.superproject.application.downloadreports.productmovements;

import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsFlatRowDto;
import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface ProductMovementsPrintedFormPositionsQuery {
    List<ProductMovementsFlatRowDto> perform(@NonNull ProductMovementsSearchCriteria searchCriteria);
}
