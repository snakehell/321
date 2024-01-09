package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.List;
import java.util.stream.Collectors;

@FacesConverter("CounterpartiesConverter")
public class CounterpartiesConverter implements Converter {

    @Override
    public CounterpartyDto getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        List<CounterpartyDto> counterparties = (List<CounterpartyDto>) value;

        return counterparties.stream()
                .map(CounterpartyDto::getName)
                .collect(Collectors.joining(", "));
    }
}
