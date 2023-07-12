package com.icicall.lukoil.superproject.integration.salesplace;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.countries.CountryService;
import com.icicall.lukoil.superproject.domain.main.salesplace.SalesPlace;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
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

        EntityUtils.setFieldValue(SalesPlaceDto.Fields.countryCode,
                dto.getCountryCode(),
                countryService::findByCode,
                false,
                entity::setCountry,
                status,
                messagesBundle);
    }
}
