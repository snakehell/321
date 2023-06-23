package com.icicall.lukoil.superproject.application.countries;

import com.icicall.lukoil.superproject.common.web.countries.CountrySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import lombok.NonNull;

import java.util.Collection;

public interface Countries {

    Collection<Country> getAll(@NonNull CountrySearchCriteria searchCriteria);
}
