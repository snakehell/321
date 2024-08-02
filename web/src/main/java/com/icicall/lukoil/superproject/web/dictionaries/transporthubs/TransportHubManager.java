package com.icicall.lukoil.superproject.web.dictionaries.transporthubs;

import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubReportDto;
import com.icicall.lukoil.superproject.common.web.transporthubs.TransportHubsSearchCriteria;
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
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportHubManager implements Serializable {
    final TransportHubService transportHubService;

    @Getter
    final Filters filters;

    @Getter
    List<TransportHubReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = transportHubService.getReports(filters.toSearchCriteria());
    }

    public TransportHubDto get(@NonNull UUID id) {
        return transportHubService.get(id);
    }

    public TransportHubDto create() {
        return TransportHubDto.builder()
                .build();
    }

    public Long getItemsAmount() {
        return items.stream()
                .distinct()
                .count();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        RouteNodeDto routeNodeDto;
        Boolean active = true;

        public TransportHubsSearchCriteria toSearchCriteria() {
            return new TransportHubsSearchCriteria(extractField(routeNodeDto, RouteNodeDto::getId), active);
        }
    }
}
