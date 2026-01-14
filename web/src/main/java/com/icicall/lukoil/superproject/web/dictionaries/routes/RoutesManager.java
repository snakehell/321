package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteReportDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoutesManager implements Serializable {
    final RouteService routeService;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<RouteReportDto> items;

    @PostConstruct
    public void update() {
        items = routeService.getReport(filters.toSearchCriteria());

        items.sort(Comparator.comparing(RouteReportDto::getName, Comparator.naturalOrder()));
    }

    public RouteDto get(@NonNull UUID id) {
        return routeService.get(id);
    }

    public void remove(RouteReportDto dto) {
        items.remove(dto);
        routeService.remove(dto.getId());
    }

    public RouteDto create() {
        return RouteDto.builder()
                .active(true)
                .build();
    }

    public void export() {
        List<UUID> selectedRouteIds = items.stream()
                .filter(RouteReportDto::isSelected)
                .map(RouteReportDto::getId)
                .toList();

        if (selectedRouteIds.isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        routeService.export(selectedRouteIds);
        update();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        CargoType cargoType;
        String route;
        Boolean active;
        String username;

        public Filters(User currentUser, AvailableCargoTypes availableCargoTypes) {
            this.username = currentUser.getUsername();

            this.cargoType = availableCargoTypes.getValues()
                    .stream()
                    .findFirst()
                    .orElse(null);

            this.active = true;
        }

        public RouteSearchCriteria toSearchCriteria() {
            return RouteSearchCriteria.builder()
                    .cargoType(cargoType)
                    .template(strip(route))
                    .active(active)
                    .username(username)
                    .build();
        }
    }
}
