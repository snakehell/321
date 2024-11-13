package com.icicall.lukoil.superproject.application.supplychains;

import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainsSearchCriteria;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface SupplyChainsReportQuery {

    List<SupplyChainReportDto> perform(@NotNull SupplyChainsSearchCriteria searchCriteria);
}
