package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeMapper;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.LocalDate;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class FifoActUploadedFilters {
    final RouteNodeService routeNodeService;
    final RouteNodeMapper routeNodeMapper;
    final WorkplaceSettingsHolder workplaceSettings;

    final WorkplaceFilter<LocalDate> sinceDateFilter;
    final WorkplaceFilter<LocalDate> tillDateFilter;
    final WorkplaceFilter<CounterpartyDto> producerFilter;
    final WorkplaceFilter<RouteNodeDto> operationPointFilter;
    final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;

    LocalDate sinceDate;
    LocalDate tillDate;
    CounterpartyDto producer;
    RouteNodeDto operationPoint;
    MaterialTechnicalResourceNodeDto mtr;

    public FifoActUploadedFilters(WorkplaceSettingsHolder workplaceSettings,
                                  RouteNodeService routeNodeService,
                                  RouteNodeMapper routeNodeMapper,
                                  MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                  RouteNodeFilterConverter routeNodeFilterConverter,
                                  CounterpartyFilterConverter producerFilterConverter) {
        this.workplaceSettings = workplaceSettings;
        this.routeNodeService = routeNodeService;
        this.routeNodeMapper = routeNodeMapper;

        sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
        tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
        producerFilter = new WorkplaceFilter<>("producerFilter", producerFilterConverter);
        operationPointFilter = new WorkplaceFilter<>("operationPointFilter", routeNodeFilterConverter);
        mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
    }

    public void setFiltersValues(RouteNode defaultOperationPoint) {
        sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                .orElse(null);
        tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                .orElse(null);
        producer = workplaceSettings.getFilterValue(producerFilter)
                .orElse(null);
        operationPoint = workplaceSettings.getFilterValue(operationPointFilter)
                .orElseGet(() -> routeNodeMapper.mapToDto(defaultOperationPoint));
        mtr = workplaceSettings.getFilterValue(mtrNodeFilter)
                .orElse(null);
    }

    void save() {
        workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
        workplaceSettings.setFilterValue(tillDateFilter, tillDate);
        workplaceSettings.setFilterValue(producerFilter, producer);
        workplaceSettings.setFilterValue(operationPointFilter, operationPoint);
        workplaceSettings.setFilterValue(mtrNodeFilter, mtr);
        workplaceSettings.save();
    }
}
