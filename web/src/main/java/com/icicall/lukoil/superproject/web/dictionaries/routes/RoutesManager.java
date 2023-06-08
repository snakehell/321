package com.icicall.lukoil.superproject.web.dictionaries.routes;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.AvailableCargoTypes;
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
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoutesManager implements Serializable {
    final RouteService routeService;

    @Getter
    final Filters filters;

    @Getter
    List<RouteDto> items;

    @PostConstruct
    public void update() {
        items = routeService.getAll(filters.toSearchCriteria());

        items.sort(Comparator.comparing(RouteDto::getName, Comparator.naturalOrder()));
    }

    public RouteDto get(@NonNull UUID id) {
        return routeService.get(id);
    }

    public void remove(RouteDto dto) {
        items.remove(dto);
        routeService.remove(dto.getId());
    }

    public boolean isEmptyCode(String code) {
        return StringUtils.isBlank(code);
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
                    .template(route)
                    .active(active)
                    .username(username)
                    .build();
        }
    }
}
