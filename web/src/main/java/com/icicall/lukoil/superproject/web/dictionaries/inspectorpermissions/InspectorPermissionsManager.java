package com.icicall.lukoil.superproject.web.dictionaries.inspectorpermissions;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.inspectorpermissions.InspectorPermissionsService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionDto;
import com.icicall.lukoil.superproject.common.web.inspectorpermissions.InspectorPermissionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.web.converters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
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
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InspectorPermissionsManager {
    final InspectorPermissionsService inspectorPermissionsService;

    @Getter
    final Filters filters;

    @Getter
    List<InspectorPermissionDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = inspectorPermissionsService.getAll(filters.toSearchCriteria());
        filters.save();
    }

    public InspectorPermissionDto get(@NonNull UUID id) {
        return inspectorPermissionsService.get(id);
    }

    public void remove(InspectorPermissionDto inspectorPermissionDto) {
        inspectorPermissionsService.remove(inspectorPermissionDto);
        update();
    }

    public InspectorPermissionDto create() {
        return InspectorPermissionDto.builder().build();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;
        WorkplaceFilter<LocalDate> validityPeriodSinceFilter;
        WorkplaceFilter<LocalDate> validityPeriodTillFilter;
        WorkplaceFilter<CounterpartyDto> inspectorFilter;
        WorkplaceFilter<CounterpartyDto> producerFilter;
        WorkplaceFilter<RouteNodeDto> portFilter;
        WorkplaceFilter<ContractDto> contractFilter;

        LocalDate validityPeriodSince;
        LocalDate validityPeriodTill;
        CounterpartyDto inspector;
        CounterpartyDto producer;
        RouteNodeDto port;
        ContractDto contract;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       CounterpartyFilterConverter counterpartyFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       ContractFilterConverter contractFilterConverter) {

            this.workplaceSettings = workplaceSettings;

            createFilters(counterpartyFilterConverter, routeNodeFilterConverter, contractFilterConverter);

            setFiltersValues();
        }

        private void createFilters(CounterpartyFilterConverter counterpartyFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   ContractFilterConverter contractFilterConverter) {

            validityPeriodSinceFilter = WorkplaceFilter.ofLocalDate("validityPeriodSinceFilter");
            validityPeriodTillFilter = WorkplaceFilter.ofLocalDate("validityPeriodTillFilter");
            inspectorFilter = new WorkplaceFilter<>("inspectorFilter", counterpartyFilterConverter);
            producerFilter = new WorkplaceFilter<>("producerFilter", counterpartyFilterConverter);
            portFilter = new WorkplaceFilter<>("portFilter", routeNodeFilterConverter);
            contractFilter = new WorkplaceFilter<>("contractFilter", contractFilterConverter);
        }

        private void setFiltersValues() {
            validityPeriodSince = workplaceSettings.getFilterValue(validityPeriodSinceFilter)
                    .orElseGet(DateUtils::getStartOfCurrentMonth);
            validityPeriodTill = workplaceSettings.getFilterValue(validityPeriodTillFilter)
                    .orElseGet(DateUtils::getEndOfCurrentMonth);
            inspector = workplaceSettings.getFilterValue(inspectorFilter)
                    .orElse(null);
            producer = workplaceSettings.getFilterValue(producerFilter)
                    .orElse(null);
            port = workplaceSettings.getFilterValue(portFilter)
                    .orElse(null);
            contract = workplaceSettings.getFilterValue(contractFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(validityPeriodSinceFilter, validityPeriodSince);
            workplaceSettings.setFilterValue(validityPeriodTillFilter, validityPeriodTill);
            workplaceSettings.setFilterValue(inspectorFilter, inspector);
            workplaceSettings.setFilterValue(producerFilter, producer);
            workplaceSettings.setFilterValue(portFilter, port);
            workplaceSettings.setFilterValue(contractFilter, contract);
            workplaceSettings.save();
        }

        public InspectorPermissionsSearchCriteria toSearchCriteria() {
            return InspectorPermissionsSearchCriteria.builder()
                    .validityPeriodSince(validityPeriodSince)
                    .validityPeriodTill(validityPeriodTill)
                    .inspectorId(extractField(inspector, CounterpartyDto::getId))
                    .producerId(extractField(producer, CounterpartyDto::getId))
                    .portId(extractField(port, RouteNodeDto::getId))
                    .contractId(extractField(contract, ContractDto::getId))
                    .build();
        }
    }
}
