package com.icicall.lukoil.superproject.application.downloadreports.oilquality;

import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualitySearchCriteria;
import lombok.NonNull;

public interface OilQualityPrintedFormQuery {
    OilQualityPrintedForm perform(@NonNull OilQualitySearchCriteria searchCriteria);
}
