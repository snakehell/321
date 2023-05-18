package com.icicall.lukoil.superproject.application.routes;

import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteService {
    Routes routes;
    RouteMapper mapper;

    public List<RouteDto> getAll(RouteSearchCriteria searchCriteria) {
        return routes.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public RouteDto get(@NonNull UUID id) {
        return mapper.mapToDto(routes.get(id));
    }

    @Transactional
    public Route save(RouteDto route) {
        Route entity = mapper.mapToEntity(route);
        return routes.add(entity);
    }

    @Transactional
    public void remove(@NonNull UUID id) {
        routes.remove(id);
    }
}
