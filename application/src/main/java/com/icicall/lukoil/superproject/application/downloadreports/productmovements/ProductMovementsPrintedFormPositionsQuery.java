package com.icicall.lukoil.superproject.application.downloadreports.productmovements;

import com.icicall.lukoil.superproject.common.web.downloadreports.productmovements.ProductMovementsFlatRowDto;
import lombok.NonNull;

import java.time.YearMonth;
import java.util.List;

public interface ProductMovementsPrintedFormPositionsQuery {
    List<ProductMovementsFlatRowDto> perform(@NonNull YearMonth month);
}
