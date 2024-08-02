package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.web.converters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransferStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoriesManager implements Serializable {
    final InventoryService inventoryService;
    final DataTableContextSorter dataTableContextSorter;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<InventoryReportDto> items;

    @Getter
    List<TransferStatus> actualTransferStatuses = Collections.emptyList();

    boolean viewIsCreated = false;

    @PostConstruct
    public void init() {
        update();
        viewIsCreated = true;
        actualTransferStatuses = TransferStatus.getActualTransferStatuses();
    }

    public void update() {
        items = inventoryService.getReports(filters.toSearchCriteria());

        sortItems();
        filters.save();
    }

    private void sortItems() {
        final Consumer<List<InventoryReportDto>> sorter = items ->
                items.sort(Comparator.comparing(InventoryReportDto::getDate, nullsLast(reverseOrder()))
                        .thenComparing(InventoryReportDto::getTransshipmentPointName, nullsLast(naturalOrder())));

        dataTableContextSorter.sort(DataTablePath.INVENTORIES, sorter, items, viewIsCreated);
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

    public void delete(UUID inventoryId) {
        RequestResult<Inventory> result = inventoryService.markDeleted(inventoryId);

        if (result.isFailure() && !result.getMessages().isEmpty()) {
            result.getMessages()
                    .forEach(m -> ToastAssistant.showError(messagesBundle.getString(m)));
        }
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
        WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        WorkplaceFilter<Boolean> showDeletedFilter;

        LocalDate sinceDate;
        LocalDate tillDate;
        String numberTemplate;
        RouteNodeDto transshipmentPoint;
        MaterialTechnicalResourceNodeDto mtrNode;
        ContractDto salesContract;
        List<TransferStatus> transferStatuses;
        boolean showDeleted;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       StringFilterConverter stringFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       ContractFilterConverter contractFilterConverter,
                       TransferStatusesFilterConverter transferStatusesFilterConverter) {

            this.workplaceSettings = workplaceSettings;

            createFilters(stringFilterConverter,
                    routeNodeFilterConverter,
                    mtrNodeFilterConverter,
                    contractFilterConverter,
                    transferStatusesFilterConverter);

            setFiltersValues();
        }

        private void createFilters(StringFilterConverter stringFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   ContractFilterConverter contractFilterConverter,
                                   TransferStatusesFilterConverter transferStatusesFilterConverter) {

            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            numberTemplateFilter = new WorkplaceFilter<>("numberTemplateFilter", stringFilterConverter);
            transshipmentPointFilter = new WorkplaceFilter<>("transshipmentPointFilter", routeNodeFilterConverter);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            salesContractFilter = new WorkplaceFilter<>("salesContractFilter", contractFilterConverter);
            transferStatusesFilter = new WorkplaceFilter<>("transferStatusesFilter", transferStatusesFilterConverter);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
        }

        private void setFiltersValues() {
            sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                    .orElseGet(DateUtils::getStartOfCurrentMonth);
            tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                    .orElseGet(DateUtils::getEndOfCurrentMonth);
            numberTemplate = workplaceSettings.getFilterValue(numberTemplateFilter)
                    .orElse(null);
            transshipmentPoint = workplaceSettings.getFilterValue(transshipmentPointFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            salesContract = workplaceSettings.getFilterValue(salesContractFilter)
                    .orElse(null);
            transferStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transferStatusesFilter)
                    .orElseGet(ArrayList::new));
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
        }

        void save() {
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(numberTemplateFilter, numberTemplate);
            workplaceSettings.setFilterValue(transshipmentPointFilter, transshipmentPoint);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(salesContractFilter, salesContract);
            workplaceSettings.setFilterValue(transferStatusesFilter, transferStatuses);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.save();
        }

        public InventorySearchCriteria toSearchCriteria() {
            return InventorySearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .numberTemplate(strip(numberTemplate))
                    .transshipmentPoint(transshipmentPoint)
                    .mtrNode(mtrNode)
                    .salesContract(salesContract)
                    .transferStatuses(transferStatuses)
                    .showDeleted(showDeleted)
                    .build();
        }
    }
}
