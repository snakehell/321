package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedFormDto;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TankerloadPrintedFormQuery {
    List<TankerloadPrintedFormDto> perform(@NotNull SearchCriteria searchCriteria);
}
