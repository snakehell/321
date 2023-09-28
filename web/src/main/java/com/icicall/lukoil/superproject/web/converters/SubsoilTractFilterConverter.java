package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTractService;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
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
public class SubsoilTractFilterConverter implements WorkplaceFilterConverter<SubsoilTractDto> {
    SubsoilTractService service;

    @Override
    public String convertToRaw(SubsoilTractDto subsoilTractDto) {
        return subsoilTractDto != null
                ? subsoilTractDto.getId().toString()
                : null;
    }

    @Override
    public SubsoilTractDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
