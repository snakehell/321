package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.contracts.IncotermsItemDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.val;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.hasText;

@FacesConverter("super.IncotermsItemsConverter")
public class IncotermsConverter implements Converter<Collection<IncotermsItemDto>> {
    @Override
    public Collection<IncotermsItemDto> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context,
                              UIComponent component,
                              Collection<IncotermsItemDto> incotermsItems) {

        return incotermsItems.stream()
                .map(this::buildIncotermsItemDescription)
                .collect(Collectors.joining(System.lineSeparator()));
    }

    private String buildIncotermsItemDescription(IncotermsItemDto dto) {
        val supplyCondition = dto.getSupplyCondition() != null
                ? dto.getSupplyCondition().getName()
                : null;
        val supplyDirection = dto.getSupplyDirection() != null
                ? dto.getSupplyDirection().getName()
                : null;
        return StringUtils.join(", ", supplyCondition, supplyDirection)
                .concat(formatSupplyDirectionAddition(dto.getSupplyDirectionAddition()));
    }

    private String formatSupplyDirectionAddition(SupplyDirectionDto addition) {
        return addition != null && hasText(addition.getName())
                ? StringUtils.wrapText(" (", ")", addition.getName())
                : "";
    }
}
