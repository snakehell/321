package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.web.dictionaries.routes.routesections.RouteSectionsTableManager;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteEditor implements EditorController<RouteDto> {

    final RouteService routeService;
    final RouteSectionsTableManager routeSectionsTableManager;
    final ResourceBundle messagesBundle;

    @Getter
    RouteDto route;

    @Getter
    @Setter
    TariffSectionDto chosenTariffSection;

    @Override
    public void prepare(RouteDto route) {
        this.route = route;
    }

    @Override
    public void save() {
        if (StringUtils.hasText(route.getCode())) {
            ToastAssistant.showError(messagesBundle.getString("routeEditingIsAvailableIfTNCodeNotPresent"));
            return;
        }

        route.getRouteSections().clear();

        route.getRouteSections().addAll(routeSectionsTableManager.getRouteSections());

        routeService.save(route);
    }
}
