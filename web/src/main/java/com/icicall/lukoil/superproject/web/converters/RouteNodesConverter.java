package com.icicall.lukoil.superproject.web.converters;

import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.val;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;
import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@FacesConverter("super.RouteNodesConverter")
public class RouteNodesConverter implements Converter<Collection<RouteNodeDto>> {

    @Override
    public Collection<RouteNodeDto> getAsObject(FacesContext context, UIComponent component, String value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Collection<RouteNodeDto> routeNodes) {
        val locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();

        return routeNodes.stream()
                .map(routeNode -> routeNode.getLocalizedName(locale))
                .collect(Collectors.joining(COMMA));
    }
}
