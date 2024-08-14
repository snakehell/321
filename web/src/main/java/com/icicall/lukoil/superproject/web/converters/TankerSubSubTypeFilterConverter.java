package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.tankertypes.TankerTypesService;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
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
public class TankerSubSubTypeFilterConverter implements WorkplaceFilterConverter<TankerSubSubTypeDto> {

    TankerTypesService service;

    @Override
    public String convertToRaw(TankerSubSubTypeDto tankerSubSubType) {
        return tankerSubSubType != null
                ? tankerSubSubType.getId().toString()
                : null;
    }

    @Override
    public TankerSubSubTypeDto convertToValue(String id) {
        return service.getSubSubType(UUID.fromString(id));
    }
}
