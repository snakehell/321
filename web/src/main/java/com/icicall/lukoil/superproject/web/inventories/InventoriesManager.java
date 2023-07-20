package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.web.converters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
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
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoriesManager implements Serializable {
    final InventoryService inventoryService;

    @Getter
    final Filters filters;

    @Getter
    List<InventoryReportDto> items;

    @PostConstruct
    public void update() {
        items = inventoryService.getReports(filters.toSearchCriteria());

        filters.save();
    }

    public InventoryDto create() {
        return InventoryDto.builder()
                .date(LocalDate.now())
                .build();
    }

    public InventoryDto get(@NonNull UUID id) {
        return inventoryService.get(id);
    }

    public Collection<RequestHistory> getInventoryRequestHistory(UUID inventoryId) {
        if (inventoryId != null) {
            return inventoryService.getInventoryRequestHistory(inventoryId);
        }
        return Collections.emptyList();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<LocalDate> sinceDateFilter;
        WorkplaceFilter<LocalDate> tillDateFilter;
        WorkplaceFilter<String> numberTemplateFilter;
        WorkplaceFilter<RouteNodeDto> transshipmentPointFilter;
        WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        WorkplaceFilter<ContractDto> salesContractFilter;

        String userName;
        LocalDate sinceDate;
        LocalDate tillDate;
        String numberTemplate;
        RouteNodeDto transshipmentPoint;
        MaterialTechnicalResourceNodeDto mtrNode;
        ContractDto salesContract;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       StringFilterConverter stringFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       ContractFilterConverter contractFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.userName = currentUser.getUsername();
            this.sinceDate = DateUtils.getStartOfCurrentMonth();
            this.tillDate = DateUtils.getEndOfCurrentMonth();

            createFilters(stringFilterConverter,
                    routeNodeFilterConverter,
                    mtrNodeFilterConverter,
                    contractFilterConverter);

            setFiltersValues();
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   ContractFilterConverter contractFilterConverter) {

            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            numberTemplateFilter = new WorkplaceFilter<>("numberTemplateFilter", stringFilterConverter);
            transshipmentPointFilter = new WorkplaceFilter<>("transshipmentPointFilter", routeNodeFilterConverter);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            salesContractFilter = new WorkplaceFilter<>("salesContractFilter", contractFilterConverter);

        }

        private void setFiltersValues() {
            sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                    .orElse(DateUtils.getStartOfCurrentMonth());
            tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                    .orElse(DateUtils.getEndOfCurrentMonth());
            numberTemplate = workplaceSettings.getFilterValue(numberTemplateFilter)
                    .orElse(null);
            transshipmentPoint = workplaceSettings.getFilterValue(transshipmentPointFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            salesContract = workplaceSettings.getFilterValue(salesContractFilter)
                    .orElse(null);
        }

        void save() {
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(numberTemplateFilter, numberTemplate);
            workplaceSettings.setFilterValue(transshipmentPointFilter, transshipmentPoint);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(salesContractFilter, salesContract);
            workplaceSettings.save();
        }

        public InventorySearchCriteria toSearchCriteria() {
            return InventorySearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .numberTemplate(numberTemplate)
                    .transshipmentPoint(transshipmentPoint)
                    .mtrNode(mtrNode)
                    .salesContract(salesContract)
                    .build();
        }
    }
}
