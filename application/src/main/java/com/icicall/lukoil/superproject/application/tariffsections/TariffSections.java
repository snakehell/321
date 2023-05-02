package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionChooserSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface TariffSections {
    Collection<TariffSection> getAll(@NonNull SearchCriteria searchCriteria);

    Collection<TariffSection> getForChooser(@NonNull TariffSectionChooserSearchCriteria searchCriteria);

    TariffSection get(@NonNull UUID id);

    TariffSection add(TariffSection tariffSection);
}
