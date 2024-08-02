package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.cargomovement.CargoMovementService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementReportDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.printedform.CargoMovementPrintedForm;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.requests.RequestHistory;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActManagerValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.toastresolver.TransshipmentActValidatorToastResolver;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidator;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorHolder;
import com.icicall.lukoil.superproject.web.cargomovement.validation.TransshipmentActValidatorMessage;
import com.icicall.lukoil.superproject.web.converters.ApprovalStatusFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CargoTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.CounterpartyFilterConverter;
import com.icicall.lukoil.superproject.web.converters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.OilTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ReportDataTypeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.SalesMarketFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ShipmentConditionFilterConverter;
import com.icicall.lukoil.superproject.web.converters.ShipmentStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.StringFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TankerFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransferStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransshipmentActTypesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.TransshipmentStatusesFilterConverter;
import com.icicall.lukoil.superproject.web.downloadreports.CargoMovementExcelExporter;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.DataTableContextSorter;
import com.icicall.lukoil.superproject.web.utils.DataTablePath;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils.sum;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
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
    final TransshipmentActValidator transshipmentActValidator;
    final TransshipmentActCopyStrategy copyStrategy;
    final DataTableContextSorter dataTableContextSorter;
    final ResourceBundle messagesBundle;
    final CargoMovementExcelExporter excelExporter;

    TransshipmentActValidatorToastResolver toastResolver;

    @Getter
    final Filters filters;

    @Getter
    List<CargoMovementReportDto> items = Collections.emptyList();

    @Getter
    List<TransferStatus> actualTransferStatuses = Collections.emptyList();

    @Getter
    SummaryAmountInfo summaryAmountInfo;

    @Getter
    @Setter
    boolean allSelected;

    boolean viewIsCreated = false;

    CargoMovementPrintedForm printedForm;

    @PostConstruct
    private void init() {
        viewIsCreated = true;
        toastResolver = new TransshipmentActManagerValidatorToastResolver(messagesBundle);
        actualTransferStatuses = TransferStatus.getActualTransferStatuses();
        summaryAmountInfo = new SummaryAmountInfo();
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
        summaryAmountInfo.fillAmountFields(items, filters.cargoType);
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
    }

    public void onItemSelected() {
        allSelected = items.stream()
                .allMatch(CargoMovementReportDto::isSelected);
    }

    public List<CargoMovementReportDto> getSelectedItems() {
        return getSelected().collect(Collectors.toList());
    }

    private Stream<CargoMovementReportDto> getSelected() {
        return items.stream()
                .filter(CargoMovementReportDto::isSelected);
    }

    public long getSelectedItemsNumber() {
        return getSelected().count();
    }

    public BigDecimal getSummaryMassBySelectedItems() {
        return sum(getSelected(), CargoMovementReportDto::getVolume);
    }

    public BigDecimal getSummaryMassGrossBySelectedItems() {
        return sum(getSelected(), CargoMovementReportDto::getGrossVolume);
    }

    public BigDecimal getSummaryMassGostBySelectedItems() {
        return sum(getSelected(), CargoMovementReportDto::getGostVolume);
    }

    public BigDecimal getSummaryBarrelVolumeBySelectedItems() {
        return sum(getSelected(), CargoMovementReportDto::getBarrelVolume);
    }

    public BigDecimal getSummaryRemainsBySelectedItems() {
        return sum(getSelected(), CargoMovementReportDto::getRemains);
    }

    public TransshipmentActDto get(UUID id) {
        return transshipmentActService.get(id);
    }

    public TransshipmentActDto copy(UUID id) {
        return copyStrategy.copy(transshipmentActService.get(id));
    }

    public void onReportTypeChange() {
        if (filters.getReportDataType() == ReportDataType.SHIPMENT) {
            filters.setOilType(null);
            filters.setTanker(null);
            filters.setRouteTelegram(null);
            filters.setOperationPoint(null);
            filters.setTransshipmentStatuses(null);
            clearOilProductTransshipmentFilters();
        } else if (filters.getReportDataType() == ReportDataType.TRANSSHIPMENT) {
            filters.setTransshipmentStatuses(null);
        } else if (filters.getReportDataType() == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            filters.setShipmentStatuses(null);
            filters.setWithDeviations(null);
        }

        items = Collections.emptyList();
        summaryAmountInfo.fillAmountFields(items, filters.cargoType);
    }

    public void onCargoTypeChange() {
        filters.setMtrNode(null);
        filters.setOilType(null);
        filters.setManufacturer(null);
        filters.setMarket(null);
        filters.setContractNumber(null);

        clearOilProductTransshipmentFilters();
    }

    private void clearOilProductTransshipmentFilters() {
        filters.setShipmentDateSince(null);
        filters.setShipmentDateTill(null);
        filters.setShipmentVehicleNumber(null);
        filters.setShipmentDocumentNumber(null);
    }

    public void onShipmentConditionChange() {
        filters.setTanker(null);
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
        RequestStatus result = transshipmentActService.markDeleted(transshipmentActId);

        displayErrorMessageIfFailureRequestStatus(result);
    }

    public Collection<RequestHistory> getTransshipmentActRequestHistory(UUID transshipmentActId) {
        if (transshipmentActId != null) {
            return transshipmentActService.getTransshipmentActRequestHistory(transshipmentActId);
        }

        return Collections.emptyList();
    }

    public Collection<RequestHistory> getAdditionalDocumentsRequestHistory(UUID transshipmentActId) {
        if (transshipmentActId != null) {
            return transshipmentActService.getAdditionalDocumentsRequestHistory(transshipmentActId);
        }

        return Collections.emptyList();
    }

    public void approveSelectedDocuments() {
        changeSelectedReportApprovalStatus(ApprovalStatus.APPROVED);
    }

    public void moveSelectedDocumentsToDraft() {
        changeSelectedReportApprovalStatus(ApprovalStatus.DRAFT);
    }

    public void markDeletedSelectedDocuments() {
        var documentIds = getSelected()
                .map(CargoMovementReportDto::getId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(documentIds)) {
            ToastAssistant.showError(messagesBundle.getString("needChooseAtLeastOneDocument"));
            return;
        }

        RequestStatus requestStatus = transshipmentActService.markDeleted(documentIds);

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
            if (approvalStatus == ApprovalStatus.APPROVED) {
                ToastAssistant.showError(messagesBundle.getString("allSelectedDocumentsMustBeDraft"));
            } else {
                ToastAssistant.showError(messagesBundle.getString("allSelectedDocumentsMustBeApproved"));
            }
            return;
        }

        getSelected()
                .sorted(Comparator.comparing(CargoMovementReportDto::getNumber, naturalOrder()))
                .map(CargoMovementReportDto::getId)
                .map(transshipmentActService::get)
                .peek(act -> act.setApprovalStatus(approvalStatus))
                .filter(this::isPassedValidation)
                .map(act -> transshipmentActService.save(act,
                        filters.getCurrentUser().getEnclosedInformation().getCompanyId()))
                .filter(requestResult -> !CollectionUtils.isEmpty(requestResult.getMessages()))
                .forEach(this::processValidationMessage);

        update();
    }

    private boolean isPassedValidation(TransshipmentActDto transshipmentAct) {
        var validatorValuesHolder = new TransshipmentActValidatorHolder(transshipmentAct);
        var validationMessage = transshipmentActValidator.validateTransshipmentAct(validatorValuesHolder);

        if (!validationMessage.isEmpty()) {
            validationMessage.setOuterTransshipmentActNumber(transshipmentAct.getNumber());
            toastResolver.show(validationMessage);

            if (validationMessage.isError()) {
                Faces.validationFailed();
            }
        }

        return !validationMessage.isError();
    }

    private void processValidationMessage(RequestResult<TransshipmentActDto> requestResult) {
        for (String message : requestResult.getMessages()) {
            var validationMessage = requestResult.isSuccess()
                    ? TransshipmentActValidatorMessage.buildInfoMessage(message)
                    : TransshipmentActValidatorMessage.buildErrorMessage(message);

            validationMessage.setOuterTransshipmentActNumber(
                    extractField(requestResult.getEntity(), TransshipmentActDto::getNumber));

            toastResolver.show(validationMessage);

            if (validationMessage.isError()) {
                Faces.validationFailed();
            }
        }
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
        String query = "document.getElementById('hiddenCargoMovementDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        excelExporter.downloadReport(printedForm);
    }

    private void displayErrorMessageIfFailureRequestStatus(RequestStatus requestStatus) {
        if (requestStatus.isFailure() && requestStatus.hasMessages()) {
            ToastAssistant.showError(requestStatus.getMessage(messagesBundle, "<br/>"));
        }
    }

    @NoArgsConstructor
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class SummaryAmountInfo {
        BigDecimal summaryMass = BigDecimal.ZERO;
        BigDecimal summaryMassGross = BigDecimal.ZERO;
        BigDecimal summaryMassGost = BigDecimal.ZERO;
        BigDecimal summaryBarrelVolume = BigDecimal.ZERO;
        BigDecimal summaryRemains = BigDecimal.ZERO;

        private void fillAmountFields(List<CargoMovementReportDto> items,
                                      CargoType cargoType) {
            summaryMass = sum(items.stream(), CargoMovementReportDto::getVolume);
            summaryRemains = sum(items.stream(), CargoMovementReportDto::getRemains);
            summaryMassGross = BigDecimal.ZERO;
            summaryMassGost = BigDecimal.ZERO;
            summaryBarrelVolume = BigDecimal.ZERO;

            if (cargoType == CargoType.OIL) {
                summaryMassGross = sum(items.stream(), CargoMovementReportDto::getGrossVolume);
                summaryMassGost = sum(items.stream(), CargoMovementReportDto::getGostVolume);
                summaryBarrelVolume = sum(items.stream(), CargoMovementReportDto::getBarrelVolume);
            }
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        WorkplaceSettingsHolder workplaceSettings;

        WorkplaceFilter<ReportDataType> reportDataTypeFilter;
        WorkplaceFilter<Operation> operationFilter;
        WorkplaceFilter<CargoType> cargoTypeFilter;
        WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        WorkplaceFilter<OilTypeDto> oilTypeFilter;
        WorkplaceFilter<CounterpartyDto> manufacturerFilter;
        WorkplaceFilter<SalesMarket> marketFilter;
        WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        WorkplaceFilter<TankerDto> tankerFilter;
        WorkplaceFilter<String> routeTelegramFilter;
        WorkplaceFilter<String> vehicleNumberFilter;
        WorkplaceFilter<LocalDate> sinceDateFilter;
        WorkplaceFilter<LocalDate> tillDateFilter;
        WorkplaceFilter<String> documentNumberFilter;
        WorkplaceFilter<String> contractNumberFilter;
        WorkplaceFilter<String> customsCargoDeclarationFilter;
        WorkplaceFilter<RouteNodeDto> operationPointFilter;
        WorkplaceFilter<RouteNodeDto> departurePointFilter;
        WorkplaceFilter<RouteNodeDto> destinationPointFilter;
        WorkplaceFilter<Collection<TransshipmentActTypeDto>> transshipmentActTypesFilter;
        WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        WorkplaceFilter<Collection<TransferStatus>> additionalDocumentsTransferStatusesFilter;
        WorkplaceFilter<String> shipmentVehicleNumberFilter;
        WorkplaceFilter<String> shipmentDocumentNumberFilter;
        WorkplaceFilter<Boolean> showDeletedFilter;
        WorkplaceFilter<ApprovalStatus> approvalStatusFilter;
        WorkplaceFilter<String> planBatchFilter;
        WorkplaceFilter<String> idFilter;
        WorkplaceFilter<Collection<ShipmentStatus>> shipmentStatusesFilter;
        WorkplaceFilter<Collection<TransshipmentStatus>> transshipmentStatusesFilter;
        WorkplaceFilter<Boolean> withDeviationsFilter;
        WorkplaceFilter<String> salesOrderNumberFilter;
        WorkplaceFilter<LocalDate> shipmentDateSinceFilter;
        WorkplaceFilter<LocalDate> shipmentDateTillFilter;

        final User currentUser;

        ReportDataType reportDataType = ReportDataType.SHIPMENT;
        CargoType cargoType;
        MaterialTechnicalResourceNodeDto mtrNode;
        OilTypeDto oilType;
        CounterpartyDto manufacturer;
        ShipmentConditionDto shipmentCondition;
        TankerDto tanker;
        String routeTelegram;
        SalesMarket market;
        String vehicleNumber;
        LocalDate sinceDate;
        LocalDate tillDate;
        String documentNumber;
        String contractNumber;
        String customsCargoDeclaration;
        RouteNodeDto operationPoint;
        RouteNodeDto departurePoint;
        RouteNodeDto destinationPoint;
        List<TransshipmentActTypeDto> transshipmentActTypes;
        List<TransferStatus> transferStatuses;
        List<TransferStatus> additionalDocumentsTransferStatuses;
        String shipmentVehicleNumber;
        String shipmentDocumentNumber;
        boolean showDeleted;
        ApprovalStatus approvalStatus;
        String planBatch;
        String id;
        List<ShipmentStatus> shipmentStatuses;
        List<TransshipmentStatus> transshipmentStatuses;
        Boolean withDeviations;
        String salesOrderNumber;
        LocalDate shipmentDateSince;
        LocalDate shipmentDateTill;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       User currentUser,
                       UserService userService,
                       ReportDataTypeFilterConverter reportDataTypeFilterConverter,
                       CargoTypeFilterConverter cargoTypeFilterConverter,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       OilTypeFilterConverter oilTypeFilterConverter,
                       CounterpartyFilterConverter manufacturerFilterConverter,
                       ShipmentConditionFilterConverter shipmentConditionFilterConverter,
                       TankerFilterConverter tankerFilterConverter,
                       StringFilterConverter stringFilterConverter,
                       SalesMarketFilterConverter salesMarketFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter,
                       TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter,
                       TransferStatusesFilterConverter transferStatusesFilterConverter,
                       ApprovalStatusFilterConverter approvalStatusFilterConverter,
                       ShipmentStatusesFilterConverter shipmentStatusesFilterConverter,
                       TransshipmentStatusesFilterConverter transshipmentStatusesFilterConverter) {

            this.workplaceSettings = workplaceSettings;
            this.currentUser = userService.build(currentUser.getId(), true);

            createFilters(reportDataTypeFilterConverter,
                    cargoTypeFilterConverter,
                    mtrNodeFilterConverter,
                    oilTypeFilterConverter,
                    manufacturerFilterConverter,
                    shipmentConditionFilterConverter,
                    tankerFilterConverter,
                    stringFilterConverter,
                    salesMarketFilterConverter,
                    routeNodeFilterConverter,
                    transshipmentActTypesFilterConverter,
                    transferStatusesFilterConverter,
                    approvalStatusFilterConverter,
                    shipmentStatusesFilterConverter,
                    transshipmentStatusesFilterConverter);

            setFiltersValues();
        }

        private void createFilters(ReportDataTypeFilterConverter reportDataTypeFilterConverter,
                                   CargoTypeFilterConverter cargoTypeFilterConverter,
                                   MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                                   OilTypeFilterConverter oilTypeFilterConverter,
                                   CounterpartyFilterConverter manufacturerFilterConverter,
                                   ShipmentConditionFilterConverter shipmentConditionFilterConverter,
                                   TankerFilterConverter tankerFilterConverter,
                                   StringFilterConverter stringFilterConverter,
                                   SalesMarketFilterConverter salesMarketFilterConverter,
                                   RouteNodeFilterConverter routeNodeFilterConverter,
                                   TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter,
                                   TransferStatusesFilterConverter transferStatusesFilterConverter,
                                   ApprovalStatusFilterConverter approvalStatusFilterConverter,
                                   ShipmentStatusesFilterConverter shipmentStatusesFilterConverter,
                                   TransshipmentStatusesFilterConverter transshipmentStatusesFilterConverter) {

            reportDataTypeFilter = new WorkplaceFilter<>("reportDataTypeFilter", reportDataTypeFilterConverter);
            cargoTypeFilter = new WorkplaceFilter<>("cargoTypeFilter", cargoTypeFilterConverter);
            mtrNodeFilter  = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            oilTypeFilter  = new WorkplaceFilter<>("oilTypeFilter", oilTypeFilterConverter);
            manufacturerFilter  = new WorkplaceFilter<>("manufacturerFilter", manufacturerFilterConverter);
            marketFilter = new WorkplaceFilter<>("marketFilter", salesMarketFilterConverter);
            shipmentConditionFilter  = new WorkplaceFilter<>("shipmentConditionFilter",
                    shipmentConditionFilterConverter);
            tankerFilter = new WorkplaceFilter<>("tankerFilter", tankerFilterConverter);
            routeTelegramFilter = new WorkplaceFilter<>("routeTelegramFilter", stringFilterConverter);
            vehicleNumberFilter = new WorkplaceFilter<>("vehicleNumberFilter", stringFilterConverter);
            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            documentNumberFilter = new WorkplaceFilter<>("documentNumberFilter", stringFilterConverter);
            contractNumberFilter = new WorkplaceFilter<>("contractNumberFilter", stringFilterConverter);
            customsCargoDeclarationFilter = new WorkplaceFilter<>("customsCargoDeclarationFilter",
                    stringFilterConverter);
            operationPointFilter = new WorkplaceFilter<>("operationPointFilter", routeNodeFilterConverter);
            departurePointFilter = new WorkplaceFilter<>("departurePointFilter", routeNodeFilterConverter);
            destinationPointFilter = new WorkplaceFilter<>("destinationPointFilter", routeNodeFilterConverter);
            transshipmentActTypesFilter = new WorkplaceFilter<>("transshipmentActTypesFilter",
                    transshipmentActTypesFilterConverter);
            transferStatusesFilter = new WorkplaceFilter<>("transferStatusesFilter", transferStatusesFilterConverter);
            additionalDocumentsTransferStatusesFilter =
                    new WorkplaceFilter<>("additionalDocumentsTransferStatusesFilter", transferStatusesFilterConverter);
            shipmentVehicleNumberFilter = new WorkplaceFilter<>("shipmentVehicleNumberFilter", stringFilterConverter);
            shipmentDocumentNumberFilter = new WorkplaceFilter<>("shipmentDocumentNumberFilter", stringFilterConverter);
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            approvalStatusFilter = new WorkplaceFilter<>("approvalStatusFilter", approvalStatusFilterConverter);
            planBatchFilter = new WorkplaceFilter<>("planBatchFilter", stringFilterConverter);
            idFilter = new WorkplaceFilter<>("idFilter", stringFilterConverter);
            shipmentStatusesFilter = new WorkplaceFilter<>("shipmentStatusFilter",
                    shipmentStatusesFilterConverter);
            transshipmentStatusesFilter = new WorkplaceFilter<>("transshipmentStatusFilter",
                    transshipmentStatusesFilterConverter);
            withDeviationsFilter = WorkplaceFilter.ofBoolean("withDeviationsFilter");
            salesOrderNumberFilter = new WorkplaceFilter<>("salesOrderNumberFilter", stringFilterConverter);
            shipmentDateSinceFilter = WorkplaceFilter.ofLocalDate("shipmentDateSinceFilter");
            shipmentDateTillFilter = WorkplaceFilter.ofLocalDate("shipmentDateTillFilter");
        }

        private void setFiltersValues() {
            reportDataType = workplaceSettings.getFilterValue(reportDataTypeFilter)
                    .orElse(ReportDataType.SHIPMENT);
            cargoType = workplaceSettings.getFilterValue(cargoTypeFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            oilType = workplaceSettings.getFilterValue(oilTypeFilter)
                    .orElse(null);
            manufacturer = workplaceSettings.getFilterValue(manufacturerFilter)
                    .orElse(null);
            shipmentCondition = workplaceSettings.getFilterValue(shipmentConditionFilter)
                    .orElse(null);
            tanker = workplaceSettings.getFilterValue(tankerFilter)
                    .orElse(null);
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
            customsCargoDeclaration = workplaceSettings.getFilterValue(customsCargoDeclarationFilter)
                    .orElse(null);
            operationPoint = workplaceSettings.getFilterValue(operationPointFilter)
                    .orElse(null);
            departurePoint = workplaceSettings.getFilterValue(departurePointFilter)
                    .orElse(null);
            destinationPoint = workplaceSettings.getFilterValue(destinationPointFilter)
                    .orElse(null);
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

        void save() {
            workplaceSettings.setFilterValue(reportDataTypeFilter, reportDataType);
            workplaceSettings.setFilterValue(cargoTypeFilter, cargoType);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(oilTypeFilter, oilType);
            workplaceSettings.setFilterValue(manufacturerFilter, manufacturer);
            workplaceSettings.setFilterValue(shipmentConditionFilter, shipmentCondition);
            workplaceSettings.setFilterValue(tankerFilter, tanker);
            workplaceSettings.setFilterValue(marketFilter, market);
            workplaceSettings.setFilterValue(routeTelegramFilter, routeTelegram);
            workplaceSettings.setFilterValue(vehicleNumberFilter, vehicleNumber);
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(documentNumberFilter, documentNumber);
            workplaceSettings.setFilterValue(contractNumberFilter, contractNumber);
            workplaceSettings.setFilterValue(customsCargoDeclarationFilter, customsCargoDeclaration);
            workplaceSettings.setFilterValue(operationPointFilter, operationPoint);
            workplaceSettings.setFilterValue(departurePointFilter, departurePoint);
            workplaceSettings.setFilterValue(destinationPointFilter, destinationPoint);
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
            workplaceSettings.setFilterValue(shipmentStatusesFilter, shipmentStatuses);
            workplaceSettings.setFilterValue(transshipmentStatusesFilter, transshipmentStatuses);
            workplaceSettings.setFilterValue(withDeviationsFilter, withDeviations);
            workplaceSettings.setFilterValue(salesOrderNumberFilter, salesOrderNumber);
            workplaceSettings.setFilterValue(shipmentDateSinceFilter, shipmentDateSince);
            workplaceSettings.setFilterValue(shipmentDateTillFilter, shipmentDateTill);
            workplaceSettings.save();

            updateFilterValues();
        }

        // Требуется для того, чтобы принудительно не перезагружать страницу, а по нажатию на кнопку обновить
        // из БД подтягивались обновленные данные. (Пока что нужно для отображения актуального наименования танкера
        // если он был изменен в другой сессии).
        private void updateFilterValues() {
            tanker = workplaceSettings.getFilterValue(tankerFilter)
                    .orElse(null);
        }

        String validateFilters() {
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
                    .manufacturer(manufacturer)
                    .shipmentCondition(shipmentCondition)
                    .tanker(tanker)
                    .routeTelegrams(routeTelegrams)
                    .vehicleNumbers(vehicleNumbers)
                    .documentNumbers(documentNumbers)
                    .contractNumberTemplate(strip(contractNumber))
                    .shipmentVehicleNumbers(shipmentVehicleNumbers)
                    .shipmentDocumentNumbers(shipmentDocumentNumbers)
                    .planBatches(planBatches)
                    .ids(ids)
                    .sinceDate(sinceDate)
                    .salesOrderNumbers(salesOrderNumbers)
                    .tillDate(tillDate)
                    .customsCargoDeclaration(strip(customsCargoDeclaration))
                    .operationPoint(operationPoint)
                    .departurePoint(departurePoint)
                    .destinationPoint(destinationPoint)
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
