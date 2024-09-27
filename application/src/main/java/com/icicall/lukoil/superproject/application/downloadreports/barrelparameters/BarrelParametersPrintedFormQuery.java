package com.icicall.lukoil.superproject.application.downloadreports.barrelparameters;

import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersSearchCriteria;
import lombok.NonNull;

public interface BarrelParametersPrintedFormQuery {
    BarrelParametersPrintedForm perform(@NonNull BarrelParametersSearchCriteria searchCriteria);
}
