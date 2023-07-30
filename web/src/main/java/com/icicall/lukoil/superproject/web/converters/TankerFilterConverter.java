package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerFilterConverter implements WorkplaceFilterConverter<TankerDto> {

    TankerService service;

    @Override
    public String convertToRaw(TankerDto tanker) {
        return tanker != null
                ? tanker.getId().toString()
                : null;
    }

    @Override
    public TankerDto convertToValue(String id) {
        return service.get(Integer.parseInt(id));
    }
}
