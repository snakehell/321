package com.icicall.lukoil.superproject.web.dictionaries.routenodes;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteNodeEditor implements EditorController<RouteNodeDto> {
    final RouteNodeService routeNodeService;

    @Getter
    RouteNodeDto routeNode;

    @Override
    public void prepare(RouteNodeDto routeNode) {
        this.routeNode = routeNode;
    }

    @Override
    public void save() {
        routeNodeService.save(routeNode);
    }
}
