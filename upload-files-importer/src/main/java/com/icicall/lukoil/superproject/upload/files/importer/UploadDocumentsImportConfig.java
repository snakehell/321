package com.icicall.lukoil.superproject.upload.files.importer;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.TariffSectionDto;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServiceMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServiceSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesData;
import com.icicall.lukoil.superproject.upload.files.importer.orderservices.OrderServicesSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routes.RouteMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routes.RouteSaveStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.routes.RouteSearchStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.transportationorders.TransportationOrderMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.transportationorders.TransportationOrderSearchStrategy;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Component
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UploadDocumentsImportConfig {
    TransportationOrderSearchStrategy transportationOrderSearchStrategy;
    TransportationOrderMergeStrategy transportationOrderMergeStrategy;
    TransportationOrderService transportationOrderService;
    RouteSearchStrategy routeSearchStrategy;
    RouteMergeStrategy routeMergeStrategy;
    RouteSaveStrategy routeSaveStrategy;
    OrderServicesSearchStrategy orderServicesSearchStrategy;
    OrderServiceMergeStrategy orderServiceMergeStrategy;
    OrderServiceSaveStrategy orderServiceSaveStrategy;

    public Config<OrderDto, TransportationOrder> transportationOrderImportConfiguration() {
        return new Config<>((dto, status) -> {},
                transportationOrderSearchStrategy,
                () -> null,
                transportationOrderMergeStrategy,
                (entity, status) -> Optional.of(transportationOrderService.save(entity)));
    }

    public Config<Collection<TariffSectionDto>, Route> routeSectionImportConfiguration() {
        return new Config<>((dto, status) -> {},
                routeSearchStrategy,
                () -> null,
                routeMergeStrategy,
                routeSaveStrategy);
    }

    public Config<Collection<ServiceDto>, OrderServicesData> orderServiceImportConfiguration() {
        return new Config<>((dto, status) -> {},
                orderServicesSearchStrategy,
                () -> null,
                orderServiceMergeStrategy,
                orderServiceSaveStrategy);
    }
}
