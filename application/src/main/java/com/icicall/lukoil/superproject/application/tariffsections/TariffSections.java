package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.NonNull;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface TariffSections {

    Collection<TariffSection> getForChooser(@NonNull TariffSectionSearchCriteria searchCriteria);

    TariffSection get(@NonNull UUID id);

    TariffSection add(TariffSection tariffSection);

    Optional<TariffSection> findByCode(String code);
}
