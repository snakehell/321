package com.icicall.lukoil.superproject.web.inventories;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.datatable.DataTableContextSorter;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryReportDto;
import com.icicall.lukoil.superproject.common.web.inventories.InventorySearchCriteria;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.web.converters.filterconverters.ContractFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.EditableData;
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
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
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

    @Getter
    @Setter
    boolean allSelected;

    boolean viewIsCreated = false;

    @PostConstruct
    public void init() {
        update();
        viewIsCreated = true;
        actualTransferStatuses = TransferStatus.getActualTransferStatuses();
    }

    public void update() {
        items = inventoryService.getReports(filters.toSearchCriteria());

        allSelected = false;
        sortItems();
        filters.save();
    }

    public void sortItems() {
        final Consumer<List<InventoryReportDto>> sorter = items ->
                items.sort(Comparator.comparing(InventoryReportDto::getDate, nullsLast(reverseOrder()))
                        .thenComparing(InventoryReportDto::getTransshipmentPointName, nullsLast(naturalOrder()))
                        .thenComparing(InventoryReportDto::getId));

        dataTableContextSorter.sort(DataTablePath.INVENTORIES.getDataTableId(), sorter, items, viewIsCreated);
    }

    public EditableData<InventoryDto, InventoryPositionDto> create() {
        return EditableData.of(InventoryDto.builder()
                .date(LocalDate.now())
                .build());
    }

    public EditableData<InventoryDto, InventoryPositionDto> get(@NonNull UUID id) {
        return EditableData.of(inventoryService.get(id));
    }

    public void delete(UUID inventoryId) {
        RequestStatus result = inventoryService.markDeleted(inventoryId);

        displayErrorMessageIfFailureRequestStatus(result);
    }

    private void displayErrorMessageIfFailureRequestStatus(RequestStatus requestStatus) {
        if (requestStatus.isFailure() && requestStatus.hasMessages()) {
            ToastAssistant.showError(requestStatus.getMessage(messagesBundle));
        }
    }

    private Stream<InventoryReportDto> getSelected() {
        return items.stream()
                .filter(InventoryReportDto::isSelected);
    }

    public long getNumberOfSelected() {
        return getSelected().count();
    }

    public void requestExternalLinkedDocuments() {
        var inventoriesIds = getSelected()
                .map(InventoryReportDto::getId)
                .toList();

        if (inventoriesIds.isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        inventoryService.requestExternalLinkedDocuments(inventoriesIds);
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(InventoryReportDto::isSelected);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<LocalDate> sinceDateFilter;
        final WorkplaceFilter<LocalDate> tillDateFilter;
        final WorkplaceFilter<String> numberTemplateFilter;
        final WorkplaceFilter<RouteNodeDto> transshipmentPointFilter;
        final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        final WorkplaceFilter<ContractDto> salesContractFilter;
        final WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        final WorkplaceFilter<Boolean> showDeletedFilter;

        LocalDate sinceDate;
        LocalDate tillDate;
        String numberTemplate;
        RouteNodeDto transshipmentPoint;
        MaterialTechnicalResourceNodeDto mtrNode;
        ContractDto salesContract;
        List<TransferStatus> transferStatuses;
        boolean showDeleted;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       ContractFilterConverter contractFilterConverter) {

            this.workplaceSettings = workplaceSettings;

            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            numberTemplateFilter = WorkplaceFilter.ofString("numberTemplateFilter");
            transshipmentPointFilter = new WorkplaceFilter<>("transshipmentPointFilter", routeNodeFilterConverter);
            mtrNodeFilter = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            salesContractFilter = new WorkplaceFilter<>("salesContractFilter", contractFilterConverter);
            transferStatusesFilter = WorkplaceFilter.ofEnumCollection("transferStatusesFilter", TransferStatus.class);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");

            setFiltersValues();
        }

        @Override
        public void setFiltersValues() {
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

        @Override
        public void save() {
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

        @Override
        public void clear() {
            sinceDate = DateUtils.getStartOfCurrentMonth();
            tillDate = DateUtils.getEndOfCurrentMonth();
            numberTemplate = null;
            transshipmentPoint = null;
            mtrNode = null;
            salesContract = null;
            transferStatuses = new ArrayList<>();
            showDeleted = false;
        }

        public InventorySearchCriteria toSearchCriteria() {
            return InventorySearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .numberTemplate(strip(numberTemplate))
                    .transshipmentPointId(extractField(transshipmentPoint, RouteNodeDto::getId))
                    .materialTechnicalResourceId(extractField(mtrNode, MaterialTechnicalResourceNodeDto::getId))
                    .salesContractId(extractField(salesContract, ContractDto::getId))
                    .transferStatuses(transferStatuses)
                    .showDeleted(showDeleted)
                    .build();
        }
    }
}
