package com.icicall.lukoil.superproject.web.converters;

import com.icicall.ideal.portal.spring.core.account.converters.WorkplaceFilterConverter;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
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
public class RouteNodeFilterConverter implements WorkplaceFilterConverter<RouteNodeDto> {

    RouteNodeService service;

    @Override
    public String convertToRaw(RouteNodeDto routeNode) {
        return routeNode != null
                ? routeNode.getId().toString()
                : null;
    }

    @Override
    public RouteNodeDto convertToValue(String id) {
        return service.get(UUID.fromString(id));
    }

}
