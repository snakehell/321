package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.val;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

@FacesConverter("super.CounterpartiesConverter")
public class CounterpartiesConverter implements Converter<Collection<CounterpartyDto>> {

    @Override
    public Collection<CounterpartyDto> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Collection<CounterpartyDto> counterparties) {
        val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return counterparties.stream()
                .map(counterparty -> counterparty.getLocalizedName(locale))
                .collect(Collectors.joining(", "));
    }
}
