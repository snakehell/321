package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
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
public class SupplyDirectionConverter implements WorkplaceFilterConverter<SupplyDirectionDto> {

    SupplyDirectionService service;

    @Override
    public String convertToRaw(SupplyDirectionDto supplyDirection) {
        return supplyDirection != null
                ? supplyDirection.getId().toString()
                : null;
    }

    @Override
    public SupplyDirectionDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
