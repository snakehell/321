package com.icicall.lukoil.superproject.integration.salesplace;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.countries.CountryService;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import com.icicall.lukoil.superproject.domain.main.salesplace.SalesPlace;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ResourceBundle;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlaceMergeStrategy implements DtoMergeStrategy<SalesPlaceDto, SalesPlace> {

    ResourceBundle messagesBundle;
    CountryService countryService;

    @Override
    public void merge(SalesPlaceDto dto, SalesPlace entity, Status.Builder<SalesPlace> status) {
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setFullName(dto.getFullName());
        entity.setEnglishName(dto.getEnglishName());
        entity.setExternalCode(dto.getSalesPlaceCode());

        Country country = countryService.findByCode(dto.getCountryCode()).get();
        entity.setCountry(country);
    }
}
