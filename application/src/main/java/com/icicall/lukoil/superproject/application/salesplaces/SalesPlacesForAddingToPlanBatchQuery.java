package com.icicall.lukoil.superproject.application.salesplaces;

import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.NonNull;

import java.util.List;

public interface SalesPlacesForAddingToPlanBatchQuery {

    List<SalesPlace> perform(@NonNull SalesPlaceSearchCriteria searchCriteria);
}
