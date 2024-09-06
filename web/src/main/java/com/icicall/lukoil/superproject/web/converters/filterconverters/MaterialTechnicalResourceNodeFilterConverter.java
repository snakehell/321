package com.icicall.lukoil.superproject.web.converters.filterconverters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MaterialTechnicalResourceNodeFilterConverter
        implements WorkplaceFilterConverter<MaterialTechnicalResourceNodeDto> {

    MaterialTechnicalResourceNodeService service;

    @Override
    public String convertToRaw(MaterialTechnicalResourceNodeDto mtrNode) {
        return mtrNode != null
                ? mtrNode.getId().toString()
                : null;
    }

    @Override
    public MaterialTechnicalResourceNodeDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }
}
