package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadPrintedForm;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface RiverloadsPrintedFormQuery {
    List<RiverloadPrintedForm> perform(@NonNull RiverloadSearchCriteria searchCriteria);
}
