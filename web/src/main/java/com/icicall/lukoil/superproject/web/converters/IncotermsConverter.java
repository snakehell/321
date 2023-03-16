package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.contracts.IncotermsItemDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.List;
import java.util.stream.Collectors;

@FacesConverter("incoterms")
public class IncotermsConverter implements Converter {
    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        List<IncotermsItemDto> incotermsItems = (List<IncotermsItemDto>) value;

        return incotermsItems.stream()
                .map(i -> StringUtils.join(", ",
                                i.getSupplyCondition(),
                                i.getSupplyDirection())
                        .concat(formatSupplyDirectionAddition(i.getSupplyDirectionAddition())))
                .collect(Collectors.joining(System.lineSeparator()));
    }

    private String formatSupplyDirectionAddition(String addition) {
        return !StringUtils.isBlank(addition)
                ? StringUtils.wrapText(" (", ")", addition)
                : "";
    }
}
