package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionSearchCriteria;
import lombok.NonNull;

import java.util.List;

public interface TransshipmentActPositionsDataQuery {
    List<TransshipmentActPositionDataDto> perform(@NonNull TransshipmentActPositionSearchCriteria searchCriteria);
}
