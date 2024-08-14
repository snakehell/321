package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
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
public class UnloadPointFilterConverter implements WorkplaceFilterConverter<UnloadPointDto> {

    UnloadPointService service;

    @Override
    public String convertToRaw(UnloadPointDto unloadPoint) {
        return unloadPoint != null
                ? unloadPoint.getId().toString()
                : null;
    }

    @Override
    public UnloadPointDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
