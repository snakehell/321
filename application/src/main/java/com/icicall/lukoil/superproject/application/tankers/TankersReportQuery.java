package com.icicall.lukoil.superproject.application.tankers;

import com.icicall.lukoil.superproject.common.tankers.TankerReportDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface TankersReportQuery {
    List<TankerReportDto> perform(@NonNull TankerSearchCriteria searchCriteria);
}
