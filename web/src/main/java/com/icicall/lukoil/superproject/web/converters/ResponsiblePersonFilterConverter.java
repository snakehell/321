package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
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
public class ResponsiblePersonFilterConverter implements WorkplaceFilterConverter<ResponsiblePersonDto> {
    ResponsiblePersonsService service;

    @Override
    public String convertToRaw(ResponsiblePersonDto responsiblePerson) {
        return responsiblePerson != null
                ? responsiblePerson.getId().toString()
                : null;
    }

    @Override
    public ResponsiblePersonDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
