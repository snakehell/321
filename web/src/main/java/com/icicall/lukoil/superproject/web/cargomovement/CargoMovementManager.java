package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransportEventDatesIntegrationService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.ShipmentConditionFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TransshipmentActTypesFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.cargomovement.CargoMovementExcelExporter;
import com.icicall.lukoil.superproject.web.summary.SummaryInfo;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActApprovalStatusChanger;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation.SHIPMENT;
import static com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation.TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus.APPROVED;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Comparator.reverseOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CargoMovementManager implements Serializable {
    final CargoMovementService cargoMovementService;
    final TransshipmentActService transshipmentActService;
    final ShipmentService shipmentService;
    final TransportEventDatesIntegrationService transportEventDatesIntegrationService;
    final TransshipmentActCopyStrategy copyStrategy;
    final DataTableContextSorter dataTableContextSorter;
    final ResourceBundle messagesBundle;
    final CargoMovementExcelExporter excelExporter;
    final TransshipmentActApprovalStatusChanger transshipmentActApprovalStatusChanger;
    final UserService userService;

    @Getter
    final Filters filters;

    @Getter
    List<CargoMovementReportDto> items = Collections.emptyList();

    @Getter
    List<TransferStatus> actualTransferStatuses = Collections.emptyList();

    @Getter
    CargoMovementSummaryInfo totalInfo;

    @Getter
    CargoMovementSummaryInfo selectedInfo;

    @Getter
    @Setter
    boolean allSelected;

    boolean viewIsCreated = false;

    CargoMovementPrintedForm printedForm;
    User userWithEnclosedInformation;

    @PostConstruct
    private void init() {
        totalInfo = new CargoMovementSummaryInfo(filters);
        selectedInfo = new CargoMovementSummaryInfo(CargoMovementReportDto::isSelected, filters);
        viewIsCreated = true;
        actualTransferStatuses = TransferStatus.getActualTransferStatuses();
        userWithEnclosedInformation = userService.build(filters.getCurrentUser().getId(), true);
    }

    public void update() {
        String validateMessage = filters.validateFilters();

        if (!StringUtils.isBlank(validateMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validateMessage));
            return;
        }

        items = cargoMovementService.getReports(filters.toSearchCriteria());

        allSelected = false;
        sortItems();

        selectedInfo.reset();
        totalInfo.recalculate(items);
        filters.save();
    }

    private void sortItems() {
        final Consumer<List<CargoMovementReportDto>> sorter = items ->
                items.sort(Comparator.comparing(CargoMovementReportDto::getDate, nullsLast(reverseOrder()))
                        .thenComparing(dto -> dto.getShipmentCondition().getName(), nullsLast(naturalOrder()))
                        .thenComparing(dto -> extractField(dto.getActType(), TransshipmentActTypeDto::getName),
                                nullsLast(naturalOrder()))
                        .thenComparing(CargoMovementReportDto::getNumber, nullsLast(reverseOrder())));

        dataTableContextSorter.sort(DataTablePath.CARGO_MOVEMENT, sorter, items, viewIsCreated);
    }

    public void onAllSelected() {
        items.forEach(i -> i.setSelected(allSelected));

        selectedInfo.recalculate(items);
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(CargoMovementReportDto::isSelected);

        selectedInfo.recalculate(items);
    }

    public List<CargoMovementReportDto> getSelectedItems() {
        return getSelected().collect(Collectors.toList());
    }

    private Stream<CargoMovementReportDto> getSelected() {
        return items.stream()
                .filter(CargoMovementReportDto::isSelected);
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> get(UUID id) {
        return EditableData.of(transshipmentActService.get(id));
    }

    public ShipmentDto getShipment(UUID id) {
        return shipmentService.get(id);
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> copy(UUID id) {
        return EditableData.of(copyStrategy.copy(transshipmentActService.get(id)));
    }

    public void onReportTypeChange() {
        if (filters.getReportDataType() == ReportDataType.SHIPMENT) {
            filters.setOilType(null);
            filters.setTankers(new ArrayList<>());
            filters.setTransshipmentStatuses(null);
            filters.setSalesContractNumber(null);
            filters.setPurchaseContractNumber(null);
            clearOilProductTransshipmentFilters();
        } else if (filters.getReportDataType() == ReportDataType.TRANSSHIPMENT) {
            filters.setTransshipmentStatuses(null);
        } else if (filters.getReportDataType() == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            filters.setShipmentStatuses(null);
            filters.setWithDeviations(null);
        }

        items = Collections.emptyList();
        totalInfo.reset();
        selectedInfo.reset();
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
        filters.setManufacturers(new ArrayList<>());
        filters.setMarket(null);
        filters.setContractNumber(null);
        if (filters.cargoType == CargoType.OIL_PRODUCT) {
            filters.setSalesContractNumber(null);
            filters.setPurchaseContractNumber(null);
        }

        clearOilProductTransshipmentFilters();
    }

    private void clearOilProductTransshipmentFilters() {
        filters.setShipmentDateSince(null);
        filters.setShipmentDateTill(null);
        filters.setShipmentVehicleNumber(null);
        filters.setShipmentDocumentNumber(null);
    }

    public void onShipmentConditionChange() {
        filters.setTankers(new ArrayList<>());
        filters.setVehicleNumber(null);
    }

    public boolean isShipmentConditionSea() {
        return filters.getShipmentCondition() != null && filters.getShipmentCondition().isSea();
    }

    public boolean isShipmentConditionPipe() {
        return filters.getShipmentCondition() != null && filters.getShipmentCondition().isPipe();
    }

    public boolean isShipmentConditionRiver() {
        return filters.getShipmentCondition() != null && filters.getShipmentCondition().isRiver();
    }

    public boolean isOilProductTransshipment() {
        return filters.getCargoType() == CargoType.OIL_PRODUCT && isReportDataTypeTransshipment();
    }

    public boolean isReportDataTypeTransshipment() {
        return filters.getReportDataType() != ReportDataType.SHIPMENT;
    }

    public boolean isNeedRenderVehicleNumber() {
        return !isShipmentConditionSea()
                && !isShipmentConditionPipe()
                && !isShipmentConditionRiver()
                && filters.getShipmentCondition() != null;
    }

    public void exportTransshipmentActAdditionalInfo(UUID transshipmentActId) {
        transshipmentActService.exportTransshipmentActAdditionalInfo(transshipmentActId);
    }

    public void delete(UUID transshipmentActId) {
        RequestStatus result = transshipmentActService.markDeleted(
                transshipmentActId, userWithEnclosedInformation.getEnclosedInformation().getCompanyId());

        displayErrorMessageIfFailureRequestStatus(result);
    }

    public void exportTransportEventDates() {
        var ids = getSelected()
                .map(CargoMovementReportDto::getId)
                .toList();

        if (ids.isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        boolean hasEmptyNumbers = getSelected()
                .map(CargoMovementReportDto::getNumber)
                .anyMatch(StringUtils::isBlank);

        if (hasEmptyNumbers) {
            ToastAssistant.showError(messagesBundle.getString("selectedDocumentsWithEmptyDocumentNumberField"));
            return;
        }

        RequestStatus requestStatus;
        if (filters.getReportDataType() == ReportDataType.SHIPMENT) {
            requestStatus = transportEventDatesIntegrationService.tryToExportTransportEventDates(ids, SHIPMENT);
        } else if (filters.getReportDataType() == ReportDataType.TRANSSHIPMENT) {
            requestStatus =
                    transportEventDatesIntegrationService.tryToExportTransportEventDates(ids, TRANSSHIPMENT_ACT);
        } else {
            return;
        }

        if (requestStatus.hasMessages()) {
            ToastAssistant.showError(requestStatus.getMessage(messagesBundle, LINE_BREAK));
        }
    }

    public void approveSelectedDocuments() {
        changeSelectedReportApprovalStatus(APPROVED);
    }

    public void moveSelectedDocumentsToDraft() {
        changeSelectedReportApprovalStatus(ApprovalStatus.DRAFT);
    }

    public void requestExternalLinkedDocuments() {
        var documents = getSelected()
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toList());

        if (documents.isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        requestExternalLinkedDocuments(documents);
    }

    public void requestExternalLinkedDocuments(CargoMovementReportDto dto) {
        requestExternalLinkedDocuments(List.of(dto.getId()));
    }

    private void requestExternalLinkedDocuments(Collection<UUID> dtos) {
        transshipmentActService.requestExternalLinkedDocuments(dtos);
    }

    public void markDeletedSelectedDocuments() {
        var documentIds = getSelected()
                .sorted(Comparator.comparing(CargoMovementReportDto::getNumber, naturalOrder()))
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(documentIds)) {
            ToastAssistant.showError(messagesBundle.getString("needChooseAtLeastOneDocument"));
            return;
        }

        RequestStatus requestStatus = transshipmentActService.markDeleted(
                documentIds, userWithEnclosedInformation.getEnclosedInformation().getCompanyId());

        displayErrorMessageIfFailureRequestStatus(requestStatus);
    }

    private void changeSelectedReportApprovalStatus(ApprovalStatus approvalStatus) {
        if (getSelected().findAny().isEmpty()) {
            ToastAssistant.showError(messagesBundle.getString("needChooseAtLeastOneDocument"));
            return;
        }

        boolean isPresentAnyDocumentWithDesiredStatus = getSelected()
                .anyMatch(actReport -> actReport.getApprovalStatus() == approvalStatus);

        if (isPresentAnyDocumentWithDesiredStatus) {
            if (approvalStatus == APPROVED) {
                ToastAssistant.showError(messagesBundle.getString("allSelectedDocumentsMustBeDraft"));
            } else {
                ToastAssistant.showError(messagesBundle.getString("allSelectedDocumentsMustBeApproved"));
            }
            return;
        }

        List<UUID> selectedIds =  getSelected()
                .sorted(Comparator.comparing(CargoMovementReportDto::getNumber, naturalOrder()))
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toList());

        transshipmentActApprovalStatusChanger.change(selectedIds, approvalStatus);

        update();
    }

    public void prepareReport() {
        String validateMessage = filters.validateFilters();

        if (!StringUtils.isBlank(validateMessage)) {
            ToastAssistant.showError(messagesBundle.getString(validateMessage));
            return;
        }

        printedForm = cargoMovementService.getPrintedForms(filters.toSearchCriteria());

        if (CollectionUtils.isEmpty(printedForm.getPositions())) {
            String message = messagesBundle.getString("resultsNotFound");
            ToastAssistant.showError(message);
            return;
        }

        if (printedForm.getPositions().size() > 15000) {
            String message = messagesBundle.getString("excelFileContainsTooManyRows");
            ToastAssistant.showInfo(message);
        }

        clickHiddenDownloadButton();
    }

    private void clickHiddenDownloadButton() {
        String query = "document.getElementById('cargoMovementForm:cargoMovementWrapper:"
                + "hiddenCargoMovementDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        if (printedForm != null) {
            excelExporter.downloadReport(printedForm);
        }
        printedForm = null;
    }

    private void displayErrorMessageIfFailureRequestStatus(RequestStatus requestStatus) {
        if (requestStatus.isFailure() && requestStatus.hasMessages()) {
            ToastAssistant.showError(requestStatus.getMessage(messagesBundle, LINE_BREAK));
        }
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class CargoMovementSummaryInfo extends SummaryInfo<CargoMovementReportDto> {
        final CargoMovementManager.Filters filters;

        @Getter
        BigDecimal mass = BigDecimal.ZERO;
        @Getter
        BigDecimal massGross = BigDecimal.ZERO;
        @Getter
        BigDecimal massGost = BigDecimal.ZERO;
        @Getter
        BigDecimal barrelVolume = BigDecimal.ZERO;
        @Getter
        BigDecimal remains = BigDecimal.ZERO;
        @Getter
        BigDecimal drainDeviation = BigDecimal.ZERO;

        protected CargoMovementSummaryInfo(CargoMovementManager.Filters filters) {
            super();
            this.filters = filters;
        }

        public CargoMovementSummaryInfo(Predicate<CargoMovementReportDto> selectedFilter,
                                        CargoMovementManager.Filters filters) {
            super(selectedFilter);
            this.filters = filters;
        }

        @Override
        protected void resetValues() {
            mass = BigDecimal.ZERO;
            massGross = BigDecimal.ZERO;
            massGost = BigDecimal.ZERO;
            barrelVolume = BigDecimal.ZERO;
            remains = BigDecimal.ZERO;
            drainDeviation = BigDecimal.ZERO;
        }

        @Override
        protected void addItem(CargoMovementReportDto item) {
            mass = sum(item, mass, CargoMovementReportDto::getVolume);

            if (filters.getReportDataType() == ReportDataType.RECEIPT_TRANSSHIPMENT) {
                remains = sum(item, remains, CargoMovementReportDto::getRemains);
            } else {
                drainDeviation = sum(item, drainDeviation, CargoMovementReportDto::getDrainDeviation);
            }

            if (filters.getCargoType() == CargoType.OIL) {
                massGross = sum(item, massGross, CargoMovementReportDto::getGrossVolume);
                massGost = sum(item, massGost, CargoMovementReportDto::getGostVolume);
                barrelVolume = sum(item, barrelVolume, CargoMovementReportDto::getBarrelVolume);
            }
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;

        final WorkplaceFilter<ReportDataType> reportDataTypeFilter;
        final WorkplaceFilter<CargoType> cargoTypeFilter;
        final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        final WorkplaceFilter<OilTypeDto> oilTypeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> manufacturersFilter;
        final WorkplaceFilter<SalesMarket> marketFilter;
        final WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        final WorkplaceFilter<Collection<TankerDto>> tankersFilter;
        final WorkplaceFilter<String> routeTelegramFilter;
        final WorkplaceFilter<String> vehicleNumberFilter;
        final WorkplaceFilter<LocalDate> sinceDateFilter;
        final WorkplaceFilter<LocalDate> tillDateFilter;
        final WorkplaceFilter<String> documentNumberFilter;
        final WorkplaceFilter<String> contractNumberFilter;
        final WorkplaceFilter<String> salesContractNumberFilter;
        final WorkplaceFilter<String> purchaseContractNumberFilter;
        final WorkplaceFilter<String> customsCargoDeclarationFilter;
        final WorkplaceFilter<Collection<RouteNodeDto>> operationPointsFilter;
        final WorkplaceFilter<Collection<RouteNodeDto>> departurePointsFilter;
        final WorkplaceFilter<Collection<RouteNodeDto>> destinationPointsFilter;
        final WorkplaceFilter<Collection<TransshipmentActTypeDto>> transshipmentActTypesFilter;
        final WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        final WorkplaceFilter<Collection<TransferStatus>> additionalDocumentsTransferStatusesFilter;
        final WorkplaceFilter<String> shipmentVehicleNumberFilter;
        final WorkplaceFilter<String> shipmentDocumentNumberFilter;
        final WorkplaceFilter<Boolean> showDeletedFilter;
        final WorkplaceFilter<ApprovalStatus> approvalStatusFilter;
        final WorkplaceFilter<String> planBatchFilter;
        final WorkplaceFilter<String> idFilter;
        final WorkplaceFilter<String> nominationPositionFilter;
        final WorkplaceFilter<Collection<ShipmentStatus>> shipmentStatusesFilter;
        final WorkplaceFilter<Collection<TransshipmentStatus>> transshipmentStatusesFilter;
        final WorkplaceFilter<Boolean> withDeviationsFilter;
        final WorkplaceFilter<String> salesOrderNumberFilter;
        final WorkplaceFilter<LocalDate> shipmentDateSinceFilter;
        final WorkplaceFilter<LocalDate> shipmentDateTillFilter;

        final User currentUser;

        ReportDataType reportDataType = ReportDataType.SHIPMENT;
        CargoType cargoType;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        Collection<CounterpartyDto> manufacturers;
        ShipmentConditionDto shipmentCondition;
        Collection<TankerDto> tankers;
        String routeTelegram;
        SalesMarket market;
        String vehicleNumber;
        LocalDate sinceDate;
        LocalDate tillDate;
        String documentNumber;
        String contractNumber;
        String salesContractNumber;
        String purchaseContractNumber;
        String customsCargoDeclaration;
        Collection<RouteNodeDto> operationPoints;
        Collection<RouteNodeDto> departurePoints;
        Collection<RouteNodeDto> destinationPoints;
        List<TransshipmentActTypeDto> transshipmentActTypes;
        List<TransferStatus> transferStatuses;
        List<TransferStatus> additionalDocumentsTransferStatuses;
        String shipmentVehicleNumber;
        String shipmentDocumentNumber;
        boolean showDeleted;
        ApprovalStatus approvalStatus;
        String planBatch;
        String id;
        String nominationPosition;
        List<ShipmentStatus> shipmentStatuses;
        List<TransshipmentStatus> transshipmentStatuses;
        Boolean withDeviations;
        String salesOrderNumber;
        LocalDate shipmentDateSince;
        LocalDate shipmentDateTill;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       UserService userService,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartiesFilterConverter manufacturersFilterConverter,
                       ShipmentConditionFilterConverter shipmentConditionFilterConverter,
                       TankersFilterConverter tankersFilterConverter,
                       RouteNodesFilterConverter routeNodesFilterConverter,
                       TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.currentUser = userService.build(currentUser.getId(), true);

            reportDataTypeFilter = WorkplaceFilter.ofEnum("reportDataTypeFilter", ReportDataType.class);
            cargoTypeFilter = WorkplaceFilter.ofEnum("cargoTypeFilter", CargoType.class);
            mtrNodeFilter  = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter  = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            manufacturersFilter  = new WorkplaceFilter<>("manufacturersFilter", manufacturersFilterConverter);
            marketFilter = WorkplaceFilter.ofEnum("marketFilter", SalesMarket.class);
            shipmentConditionFilter  = new WorkplaceFilter<>("shipmentConditionFilter",
                    shipmentConditionFilterConverter);
            tankersFilter = new WorkplaceFilter<>("tankersFilter", tankersFilterConverter);
            routeTelegramFilter = WorkplaceFilter.ofString("routeTelegramFilter");
            vehicleNumberFilter = WorkplaceFilter.ofString("vehicleNumberFilter");
            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            documentNumberFilter = WorkplaceFilter.ofString("documentNumberFilter");
            contractNumberFilter = WorkplaceFilter.ofString("contractNumberFilter");
            salesContractNumberFilter = WorkplaceFilter.ofString("salesContractNumberFilter");
            purchaseContractNumberFilter = WorkplaceFilter.ofString("purchaseContractNumberFilter");
            customsCargoDeclarationFilter = WorkplaceFilter.ofString("customsCargoDeclarationFilter");
            operationPointsFilter = new WorkplaceFilter<>("operationPointsFilter", routeNodesFilterConverter);
            departurePointsFilter = new WorkplaceFilter<>("departurePointsFilter", routeNodesFilterConverter);
            destinationPointsFilter = new WorkplaceFilter<>("destinationPointsFilter", routeNodesFilterConverter);
            transshipmentActTypesFilter = new WorkplaceFilter<>("transshipmentActTypesFilter",
                    transshipmentActTypesFilterConverter);
            transferStatusesFilter = WorkplaceFilter.ofEnumCollection("transferStatusesFilter", TransferStatus.class);
            additionalDocumentsTransferStatusesFilter = WorkplaceFilter.ofEnumCollection(
                    "additionalDocumentsTransferStatusesFilter", TransferStatus.class);
            shipmentVehicleNumberFilter = WorkplaceFilter.ofString("shipmentVehicleNumberFilter");
            shipmentDocumentNumberFilter = WorkplaceFilter.ofString("shipmentDocumentNumberFilter");
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            approvalStatusFilter = WorkplaceFilter.ofEnum("approvalStatusFilter", ApprovalStatus.class);
            planBatchFilter = WorkplaceFilter.ofString("planBatchFilter");
            idFilter = WorkplaceFilter.ofString("idFilter");
            nominationPositionFilter = WorkplaceFilter.ofString("nominationPositionFilter");
            shipmentStatusesFilter = WorkplaceFilter.ofEnumCollection("shipmentStatusFilter", ShipmentStatus.class);
            transshipmentStatusesFilter = WorkplaceFilter.ofEnumCollection("transshipmentStatusFilter",
                    TransshipmentStatus.class);
            withDeviationsFilter = WorkplaceFilter.ofBoolean("withDeviationsFilter");
            salesOrderNumberFilter = WorkplaceFilter.ofString("salesOrderNumberFilter");
            shipmentDateSinceFilter = WorkplaceFilter.ofLocalDate("shipmentDateSinceFilter");
            shipmentDateTillFilter = WorkplaceFilter.ofLocalDate("shipmentDateTillFilter");

            setFiltersValues();
        }

        public void setFiltersValues() {
            reportDataType = workplaceSettings.getFilterValue(reportDataTypeFilter)
                    .orElse(ReportDataType.SHIPMENT);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            manufacturers = new ArrayList<>(workplaceSettings.getFilterValue(manufacturersFilter)
                    .orElseGet(ArrayList::new));
            shipmentCondition = workplaceSettings.getFilterValue(shipmentConditionFilter)
                    .orElse(null);
            tankers = new ArrayList<>(workplaceSettings.getFilterValue(tankersFilter)
                    .orElseGet(ArrayList::new));
            market = workplaceSettings.getFilterValue(marketFilter)
                    .orElse(null);
            routeTelegram = workplaceSettings.getFilterValue(routeTelegramFilter)
                    .orElse(null);
            vehicleNumber = workplaceSettings.getFilterValue(vehicleNumberFilter)
                    .orElse(null);
            sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                    .orElseGet(DateUtils::getStartOfCurrentMonth);
            tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                    .orElseGet(DateUtils::getEndOfCurrentMonth);
            documentNumber = workplaceSettings.getFilterValue(documentNumberFilter)
                    .orElse(null);
            contractNumber = workplaceSettings.getFilterValue(contractNumberFilter)
                    .orElse(null);
            salesContractNumber = workplaceSettings.getFilterValue(salesContractNumberFilter)
                    .orElse(null);
            purchaseContractNumber = workplaceSettings.getFilterValue(purchaseContractNumberFilter)
                    .orElse(null);
            customsCargoDeclaration = workplaceSettings.getFilterValue(customsCargoDeclarationFilter)
                    .orElse(null);
            operationPoints = new ArrayList<>(workplaceSettings.getFilterValue(operationPointsFilter)
                    .orElseGet(ArrayList::new));
            departurePoints = new ArrayList<>(workplaceSettings.getFilterValue(departurePointsFilter)
                    .orElseGet(ArrayList::new));
            destinationPoints = new ArrayList<>(workplaceSettings.getFilterValue(destinationPointsFilter)
                    .orElseGet(ArrayList::new));
            transshipmentActTypes = new ArrayList<>(workplaceSettings.getFilterValue(transshipmentActTypesFilter)
                    .orElseGet(ArrayList::new));
            transferStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transferStatusesFilter)
                    .orElseGet(ArrayList::new));
            additionalDocumentsTransferStatuses = new ArrayList<>(
                    workplaceSettings.getFilterValue(additionalDocumentsTransferStatusesFilter)
                            .orElseGet(ArrayList::new));
            shipmentVehicleNumber = workplaceSettings.getFilterValue(shipmentVehicleNumberFilter)
                    .orElse(null);
            shipmentDocumentNumber = workplaceSettings.getFilterValue(shipmentDocumentNumberFilter)
                    .orElse(null);
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
            approvalStatus = workplaceSettings.getFilterValue(approvalStatusFilter)
                    .orElse(null);
            planBatch = workplaceSettings.getFilterValue(planBatchFilter)
                    .orElse(null);
            id = workplaceSettings.getFilterValue(idFilter)
                    .orElse(null);
            nominationPosition = workplaceSettings.getFilterValue(nominationPositionFilter)
                    .orElse(null);
            shipmentStatuses = new ArrayList<>(workplaceSettings.getFilterValue(shipmentStatusesFilter)
                    .orElseGet(ArrayList::new));
            transshipmentStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transshipmentStatusesFilter)
                    .orElseGet(ArrayList::new));
            withDeviations = workplaceSettings.getFilterValue(withDeviationsFilter)
                    .orElse(null);
            salesOrderNumber = workplaceSettings.getFilterValue(salesOrderNumberFilter)
                    .orElse(null);
            shipmentDateSince = workplaceSettings.getFilterValue(shipmentDateSinceFilter)
                    .orElse(null);
            shipmentDateTill = workplaceSettings.getFilterValue(shipmentDateTillFilter)
                    .orElse(null);
        }

        public void save() {
            workplaceSettings.setFilterValue(reportDataTypeFilter, reportDataType);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(manufacturersFilter, manufacturers);
            workplaceSettings.setFilterValue(shipmentConditionFilter, shipmentCondition);
            workplaceSettings.setFilterValue(tankersFilter, tankers);
            workplaceSettings.setFilterValue(marketFilter, market);
            workplaceSettings.setFilterValue(routeTelegramFilter, routeTelegram);
            workplaceSettings.setFilterValue(vehicleNumberFilter, vehicleNumber);
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(documentNumberFilter, documentNumber);
            workplaceSettings.setFilterValue(contractNumberFilter, contractNumber);
            workplaceSettings.setFilterValue(salesContractNumberFilter, salesContractNumber);
            workplaceSettings.setFilterValue(purchaseContractNumberFilter, purchaseContractNumber);
            workplaceSettings.setFilterValue(customsCargoDeclarationFilter, customsCargoDeclaration);
            workplaceSettings.setFilterValue(operationPointsFilter, operationPoints);
            workplaceSettings.setFilterValue(departurePointsFilter, departurePoints);
            workplaceSettings.setFilterValue(destinationPointsFilter, destinationPoints);
            workplaceSettings.setFilterValue(transshipmentActTypesFilter, transshipmentActTypes);
            workplaceSettings.setFilterValue(transferStatusesFilter, transferStatuses);
            workplaceSettings.setFilterValue(additionalDocumentsTransferStatusesFilter,
                    additionalDocumentsTransferStatuses);
            workplaceSettings.setFilterValue(shipmentVehicleNumberFilter, shipmentVehicleNumber);
            workplaceSettings.setFilterValue(shipmentDocumentNumberFilter, shipmentDocumentNumber);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.setFilterValue(approvalStatusFilter, approvalStatus);
            workplaceSettings.setFilterValue(planBatchFilter, planBatch);
            workplaceSettings.setFilterValue(idFilter, id);
            workplaceSettings.setFilterValue(nominationPositionFilter, nominationPosition);
            workplaceSettings.setFilterValue(shipmentStatusesFilter, shipmentStatuses);
            workplaceSettings.setFilterValue(transshipmentStatusesFilter, transshipmentStatuses);
            workplaceSettings.setFilterValue(withDeviationsFilter, withDeviations);
            workplaceSettings.setFilterValue(salesOrderNumberFilter, salesOrderNumber);
            workplaceSettings.setFilterValue(shipmentDateSinceFilter, shipmentDateSince);
            workplaceSettings.setFilterValue(shipmentDateTillFilter, shipmentDateTill);
            workplaceSettings.save();

            updateFilterValues();
        }

        @Override
        public void clear() {
            reportDataType = ReportDataType.SHIPMENT;
            cargoType = null;
            mtrNode = null;
            oilType = null;
            manufacturers = new ArrayList<>();
            shipmentCondition = null;
            tankers = new ArrayList<>();
            market = null;
            routeTelegram = null;
            vehicleNumber = null;
            sinceDate = DateUtils.getStartOfCurrentMonth();
            tillDate = DateUtils.getEndOfCurrentMonth();
            documentNumber = null;
            contractNumber = null;
            salesContractNumber = null;
            purchaseContractNumber = null;
            customsCargoDeclaration = null;
            operationPoints = new ArrayList<>();
            departurePoints = new ArrayList<>();
            destinationPoints = new ArrayList<>();
            transshipmentActTypes = new ArrayList<>();
            transferStatuses = new ArrayList<>();
            additionalDocumentsTransferStatuses = new ArrayList<>();
            shipmentVehicleNumber = null;
            shipmentDocumentNumber = null;
            showDeleted = false;
            approvalStatus = null;
            planBatch = null;
            id = null;
            nominationPosition = null;
            shipmentStatuses = new ArrayList<>();
            transshipmentStatuses = new ArrayList<>();
            withDeviations = null;
            salesOrderNumber = null;
            shipmentDateSince = null;
            shipmentDateTill = null;
        }

        // Требуется для того, чтобы принудительно не перезагружать страницу, а по нажатию на кнопку обновить
        // из БД подтягивались обновленные данные. (Пока что нужно для отображения актуального наименования танкера
        // если он был изменен в другой сессии).
        private void updateFilterValues() {
            tankers = workplaceSettings.getFilterValue(tankersFilter)
                    .orElse(new ArrayList<>());
        }

        public String validateFilters() {
            if (cargoType == null) {
                return "needChooseCargoType";
            }

            return null;
        }

        public CargoMovementSearchCriteria toSearchCriteria() {
            //TODO: replace with faces converter
            val vehicleNumbers = StringUtils.split(
                    strip(vehicleNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val documentNumbers = StringUtils.split(
                    strip(documentNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val routeTelegrams = StringUtils.split(
                    strip(routeTelegram), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val shipmentVehicleNumbers = StringUtils.split(
                    strip(shipmentVehicleNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val shipmentDocumentNumbers = StringUtils.split(
                    strip(shipmentDocumentNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val planBatches = StringUtils.split(
                    strip(planBatch), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val ids = StringUtils.split(
                    strip(id), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val salesOrderNumbers = StringUtils.split(
                    strip(salesOrderNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

            return CargoMovementSearchCriteria.builder()
                    .reportDataType(reportDataType)
                    .cargoType(cargoType)
                    .mtrNode(mtrNode)
                    .oilType(oilType)
                    .salesMarket(market)
                    .manufacturerIds(extractIds(manufacturers))
                    .shipmentCondition(shipmentCondition)
                    .tankerIds(extractIds(tankers))
                    .routeTelegrams(routeTelegrams)
                    .vehicleNumbers(vehicleNumbers)
                    .documentNumbers(documentNumbers)
                    .contractNumberTemplate(strip(contractNumber))
                    .salesContractNumberTemplate(strip(salesContractNumber))
                    .purchaseContractNumberTemplate(strip(purchaseContractNumber))
                    .shipmentVehicleNumbers(shipmentVehicleNumbers)
                    .shipmentDocumentNumbers(shipmentDocumentNumbers)
                    .planBatches(planBatches)
                    .ids(ids)
                    .nominationPosition(strip(nominationPosition))
                    .sinceDate(sinceDate)
                    .salesOrderNumbers(salesOrderNumbers)
                    .tillDate(tillDate)
                    .customsCargoDeclaration(strip(customsCargoDeclaration))
                    .operationPointIds(extractIds(operationPoints))
                    .departurePointIds(extractIds(departurePoints))
                    .destinationPointIds(extractIds(destinationPoints))
                    .username(currentUser.getUsername())
                    .userCompanyId(currentUser.getEnclosedInformation().getCompanyId())
                    .transshipmentActTypes(transshipmentActTypes)
                    .transferStatuses(transferStatuses)
                    .additionalDocumentTransferStatuses(additionalDocumentsTransferStatuses)
                    .showDeleted(showDeleted)
                    .approvalStatus(approvalStatus)
                    .transshipmentStatuses(transshipmentStatuses)
                    .shipmentStatuses(shipmentStatuses)
                    .shipmentDateSince(shipmentDateSince)
                    .shipmentDateTill(shipmentDateTill)
                    .withDeviations(withDeviations)
                    .build();
        }
    }
}
