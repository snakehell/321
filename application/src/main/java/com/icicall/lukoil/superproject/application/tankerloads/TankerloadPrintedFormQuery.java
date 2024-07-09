package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPrintedForm;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface TankerloadPrintedFormQuery {
    List<TankerloadPrintedForm> perform(@NotNull SearchCriteria searchCriteria);
}
