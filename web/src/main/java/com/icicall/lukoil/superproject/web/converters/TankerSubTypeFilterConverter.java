package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.tankertypes.TankerTypesService;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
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
public class TankerSubTypeFilterConverter implements WorkplaceFilterConverter<TankerSubTypeDto> {

    TankerTypesService service;

    @Override
    public String convertToRaw(TankerSubTypeDto tankerSubTypeDto) {
        return tankerSubTypeDto != null
                ? tankerSubTypeDto.getId().toString()
                : null;
    }

    @Override
    public TankerSubTypeDto convertToValue(String id) {
        return service.getSubType(UUID.fromString(id));
    }
}
