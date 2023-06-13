package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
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
public class OilTypeFilterConverter implements WorkplaceFilterConverter<OilTypeDto> {

    OilTypeService service;

    @Override
    public String convertToRaw(OilTypeDto oilType) {
        return oilType != null
                ? oilType.getId().toString()
                : null;
    }

    @Override
    public OilTypeDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
