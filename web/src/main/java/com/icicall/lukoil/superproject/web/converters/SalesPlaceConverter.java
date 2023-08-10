package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlaceConverter implements WorkplaceFilterConverter<SalesPlaceDto> {

    SalesPlaceService service;

    @Override
    public String convertToRaw(SalesPlaceDto salesPlace) {
        return salesPlace != null
                ? salesPlace.getId().toString()
                : null;
    }

    @Override
    public SalesPlaceDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
