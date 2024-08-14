package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.tankertypes.TankerTypesService;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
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
public class TankerTypeFilterConverter implements WorkplaceFilterConverter<TankerTypeDto> {

    TankerTypesService service;

    @Override
    public String convertToRaw(TankerTypeDto tankerType) {
        return tankerType != null
                ? tankerType.getId().toString()
                : null;
    }

    @Override
    public TankerTypeDto convertToValue(String id) {
        return service.getType(UUID.fromString(id));
    }
}
