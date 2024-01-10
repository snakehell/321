package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActChooserDto;
import lombok.NonNull;

import java.util.List;

public interface TransshipmentActChooserSearchQuery {
    List<TransshipmentActChooserDto> perform(@NonNull TransshipmentActSearchCriteria searchCriteria);
}
