package com.icicall.lukoil.superproject.web.supplychains;

import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.core.user.UserService;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.lukoil.superproject.application.inventories.InventoryService;
import com.icicall.lukoil.superproject.application.shipments.ShipmentService;
import com.icicall.lukoil.superproject.application.supplychains.SupplyChainsService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.SalesMarket;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainGroupDto;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.converters.filterconverters.CounterpartiesFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.MaterialTechnicalResourceNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.RouteNodeFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.ShipmentConditionFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TankersFilterConverter;
import com.icicall.lukoil.superproject.web.converters.filterconverters.TransshipmentActTypesFilterConverter;
import com.icicall.lukoil.superproject.web.summary.SummaryInfo;
import com.icicall.lukoil.superproject.web.utils.Constants;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import com.icicall.lukoil.superproject.web.utils.TransshipmentActApprovalStatusChanger;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.util.Comparator.naturalOrder;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SupplyChainsManager implements Serializable {

    final SupplyChainsService service;
    final TransshipmentActService transshipmentActService;
    final ShipmentService shipmentService;
    final InventoryService inventoryService;
    final TransshipmentActApprovalStatusChanger transshipmentActApprovalStatusChanger;
    final ResourceBundle messagesBundle;
    final UserService userService;
    final User currentUser;

    @Getter
    final Filters filters;

    final Map<ChainLinkType, EditorHandleConfig<?>> editorConfigs = new EnumMap<>(ChainLinkType.class);

    @Getter
    List<SupplyChainReportDto> items = Collections.emptyList();

    @Getter
    SupplyChainSummaryInfo totalInfo = new SupplyChainSummaryInfo();

    @Getter
    SupplyChainSummaryInfo selectedInfo = new SupplyChainSummaryInfo(SupplyChainReportDto::isSelected);

    @Getter
    @Setter
    boolean allSelected;
    User userWithEnclosedInformation;

    @PostConstruct
    private void init() {
        userWithEnclosedInformation = userService.build(currentUser.getId(), true);
        initEditorConfigs();
    }

    private void initEditorConfigs() {
        editorConfigs.put(ChainLinkType.SHIPMENT,
                new EditorHandleConfig<>("shipmentEditorForm:shipmentEditor",
                        item -> shipmentService.get(item.getChainGroupId())));

        editorConfigs.put(ChainLinkType.TRANSSHIPMENT_ACT,
                new EditorHandleConfig<>("cargoMovementEditorForm:cargoMovementEditor",
                        item -> EditableData.of(transshipmentActService.get(item.getActId()), item.getPositionId())));

        editorConfigs.put(ChainLinkType.INVENTORY_ACT,
                new EditorHandleConfig<>("inventoryEditorForm:inventoryEditor",
                        item -> EditableData.of(inventoryService.get(item.getInventoryId()),
                                item.getInventoryPositionId())));
    }

    public void update() {
        items = service.getReports(filters.toSearchCriteria());

        allSelected = false;
        selectedInfo.reset();
        totalInfo.recalculate(items);
        filters.save();
    }

    public EditorHandleConfig<?> getEditorConfig(SupplyChainReportDto item) {
        return editorConfigs.get(determineChainLinkType(item));
    }

    private ChainLinkType determineChainLinkType(SupplyChainReportDto item) {
        if (item.isShipment()) {
            return ChainLinkType.SHIPMENT;
        } else if (item.isActPosition()) {
            return ChainLinkType.TRANSSHIPMENT_ACT;
        } else if (item.isShortage() || item.isSurplus()) {
            return ChainLinkType.INVENTORY_ACT;
        }

        return null;
    }

    private Stream<SupplyChainReportDto> getSelectedStream() {
        return items.stream()
                .filter(SupplyChainReportDto::isSelected);
    }

    public List<SupplyChainReportDto> getSelectedItems() {
        return getSelectedStream()
                .collect(Collectors.toList());
    }

    public void onAllSelected() {
        items.forEach(i -> {
            i.getChainGroup().setSelected(allSelected);
            i.setSelected(allSelected);
        });

        selectedInfo.recalculate(items);
    }

    public void onGroupSelected(ChainGroupDto group) {
        boolean groupSelected = group.isSelected();

        filteredItemsByGroup(group)
                .forEach(i -> {
                    i.getChainGroup().setSelected(groupSelected);
                    i.setSelected(groupSelected);
                });

        allSelected = items.stream()
                .allMatch(SupplyChainReportDto::isSelected);

        selectedInfo.recalculate(items);
    }

    public void onItemSelected(ChainGroupDto group) {
        List<SupplyChainReportDto> groupItems = filteredItemsByGroup(group);

        boolean allItemsSelected = groupItems.stream()
                .allMatch(SupplyChainReportDto::isSelected);

        groupItems.forEach(i -> i.getChainGroup().setSelected(allItemsSelected));

        allSelected = items.stream()
                .allMatch(SupplyChainReportDto::isSelected);

        selectedInfo.recalculate(items);
    }

    private List<SupplyChainReportDto> filteredItemsByGroup(ChainGroupDto group) {
        return items.stream()
                .filter(item -> item.getChainGroup().equals(group))
                .collect(Collectors.toList());
    }

    public void approveSelectedDocuments() {
        changeSelectedItemsApprovalStatus(ApprovalStatus.APPROVED);
    }

    public void moveSelectedDocumentsToDraft() {
        changeSelectedItemsApprovalStatus(ApprovalStatus.DRAFT);
    }

    private void changeSelectedItemsApprovalStatus(ApprovalStatus approvalStatus) {
        if (hasNoneSelectedItems()) {
            ToastAssistant.showError(messagesBundle.getString("needChooseAtLeastOneDocument"));
            return;
        }

        if (isNotOnlyActsSelected()) {
            ToastAssistant.showError(messagesBundle.getString("allSelectedRecordsMustBeTransshipmentActs"));
            return;
        }

        boolean isPresentAnyDocumentWithDesiredStatus = getSelectedStream()
                .anyMatch(item -> item.getApprovalStatus() == approvalStatus);

        if (isPresentAnyDocumentWithDesiredStatus) {
            if (approvalStatus == ApprovalStatus.APPROVED) {
                ToastAssistant.showError(messagesBundle.getString("allSelectedDocumentsMustBeDraft"));
            } else {
                ToastAssistant.showError(messagesBundle.getString("allSelectedDocumentsMustBeApproved"));
            }
            return;
        }

        List<UUID> selectedIds = getSelectedStream()
                .sorted(Comparator.comparing(SupplyChainReportDto::getDocumentNumber, naturalOrder()))
                .map(SupplyChainReportDto::getActId)
                .collect(Collectors.toList());

        transshipmentActApprovalStatusChanger.change(selectedIds, approvalStatus);

        update();
    }

    public void markDeletedSelectedDocuments() {
        if (hasNoneSelectedItems()) {
            ToastAssistant.showError(messagesBundle.getString("needChooseAtLeastOneDocument"));
            return;
        }

        if (isNotOnlyActsSelected()) {
            ToastAssistant.showError(messagesBundle.getString("allSelectedRecordsMustBeTransshipmentActs"));
            return;
        }

        List<UUID> selectedIds = getSelectedStream()
                .sorted(Comparator.comparing(SupplyChainReportDto::getDocumentNumber, naturalOrder()))
                .map(SupplyChainReportDto::getActId)
                .collect(Collectors.toList());

        RequestStatus requestStatus = transshipmentActService.markDeleted(
                selectedIds, userWithEnclosedInformation.getEnclosedInformation().getCompanyId());

        displayErrorMessageIfFailureRequestStatus(requestStatus);
    }

    private boolean hasNoneSelectedItems() {
        return getSelectedStream()
                .findAny()
                .isEmpty();
    }

    private boolean isNotOnlyActsSelected() {
        return getSelectedStream()
                .map(SupplyChainReportDto::getActId)
                .anyMatch(Objects::isNull);
    }

    private void displayErrorMessageIfFailureRequestStatus(RequestStatus requestStatus) {
        if (requestStatus.isFailure() && requestStatus.hasMessages()) {
            ToastAssistant.showError(requestStatus.getMessage(messagesBundle, LINE_BREAK));
        }
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class SupplyChainSummaryInfo extends SummaryInfo<SupplyChainReportDto> {
        BigDecimal mass = BigDecimal.ZERO;
        BigDecimal remains = BigDecimal.ZERO;

        protected SupplyChainSummaryInfo(Predicate<SupplyChainReportDto> selectedFilter) {
            super(selectedFilter);
        }

        protected SupplyChainSummaryInfo() {
            super();
        }

        @Override
        protected void resetValues() {
            mass = BigDecimal.ZERO;
            remains = BigDecimal.ZERO;
        }

        @Override
        protected void addItem(SupplyChainReportDto item) {
            mass = sum(item, mass, SupplyChainReportDto::getVolume);
            remains = sum(item, remains, SupplyChainReportDto::getDeviationOrRemainder);
        }
    }

    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public static class EditorHandleConfig<T> {
        @NonNull
        @Getter
        String editor;
        @NonNull
        Function<SupplyChainReportDto, T> dataProvider;

        public T getData(SupplyChainReportDto item) {
            return dataProvider.apply(item);
        }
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
        final WorkplaceFilter<String> contractNumberFilter;
        final WorkplaceFilter<MaterialTechnicalResourceNodeDto> mtrNodeFilter;
        final WorkplaceFilter<Collection<CounterpartyDto>> manufacturersFilter;
        final WorkplaceFilter<String> customsCargoDeclarationFilter;
        final WorkplaceFilter<String> routeTelegramFilter;
        final WorkplaceFilter<Boolean> withDeviationsFilter;
        final WorkplaceFilter<String> documentNumberFilter;
        final WorkplaceFilter<ShipmentConditionDto> shipmentConditionFilter;
        final WorkplaceFilter<Collection<TransshipmentActTypeDto>> transshipmentActTypesFilter;
        final WorkplaceFilter<String> vehicleNumberFilter;
        final WorkplaceFilter<Collection<TankerDto>> tankersFilter;
        final WorkplaceFilter<RouteNodeDto> operationPointFilter;
        final WorkplaceFilter<RouteNodeDto> destinationPointFilter;
        final WorkplaceFilter<Collection<TransshipmentStatus>> transshipmentStatusesFilter;
        final WorkplaceFilter<Collection<ShipmentStatus>> shipmentStatusesFilter;
        final WorkplaceFilter<ApprovalStatus> approvalStatusFilter;
        final WorkplaceFilter<SalesMarket> salesMarketFilter;
        final WorkplaceFilter<String> salesOrderNumberFilter;
        final WorkplaceFilter<Collection<TransferStatus>> transferStatusesFilter;
        final WorkplaceFilter<Collection<TransferStatus>> additionalDocumentsTransferStatusesFilter;
        final WorkplaceFilter<String> planBatchFilter;
        final WorkplaceFilter<String> idFilter;
        final WorkplaceFilter<Boolean> showDeletedFilter;
        final WorkplaceFilter<Boolean> showPreviousFilter;
        final WorkplaceFilter<Boolean> showChildFilter;
        final WorkplaceFilter<String> shoulderNumberFilter;
        final WorkplaceFilter<Collection<ChainLinkType>> documentTypesFilter;
        final WorkplaceFilter<Collection<ChainLinkType>> chainLinksFilter;

        LocalDate sinceDate;
        LocalDate tillDate;
        String contractNumber;
        MaterialTechnicalResourceNodeDto mtrNode;
        Collection<CounterpartyDto> manufacturers;
        String customsCargoDeclaration;
        String routeTelegram;
        Boolean withDeviations;
        String documentNumber;
        ShipmentConditionDto shipmentCondition;
        List<TransshipmentActTypeDto> transshipmentActTypes;
        String vehicleNumber;
        Collection<TankerDto> tankers;
        RouteNodeDto operationPoint;
        RouteNodeDto destinationPoint;
        List<TransshipmentStatus> transshipmentStatuses;
        List<ShipmentStatus> shipmentStatuses;
        ApprovalStatus approvalStatus;
        SalesMarket salesMarket;
        String salesOrderNumber;
        List<TransferStatus> transferStatuses;
        List<TransferStatus> additionalDocumentsTransferStatuses;
        String planBatch;
        String id;
        boolean showDeleted;
        boolean showPrevious;
        boolean showChild;
        String shoulderNumber;
        List<ChainLinkType> documentTypes;
        List<ChainLinkType> chainLinks;

        public Filters(WorkplaceSettingsHolder workplaceSettings,
                       MaterialTechnicalResourceNodeFilterConverter mtrNodeFilterConverter,
                       CounterpartiesFilterConverter manufacturersFilterConverter,
                       ShipmentConditionFilterConverter shipmentConditionFilterConverter,
                       TransshipmentActTypesFilterConverter transshipmentActTypesFilterConverter,
                       TankersFilterConverter tankersFilterConverter,
                       RouteNodeFilterConverter routeNodeFilterConverter) {

            this.workplaceSettings = workplaceSettings;

            sinceDateFilter = WorkplaceFilter.ofLocalDate("sinceDateFilter");
            tillDateFilter = WorkplaceFilter.ofLocalDate("tillDateFilter");
            contractNumberFilter = WorkplaceFilter.ofString("contractNumberFilter");
            mtrNodeFilter  = new WorkplaceFilter<>("mtrNodeFilter", mtrNodeFilterConverter);
            manufacturersFilter  = new WorkplaceFilter<>("manufacturersFilter", manufacturersFilterConverter);
            customsCargoDeclarationFilter = WorkplaceFilter.ofString("customsCargoDeclarationFilter");
            routeTelegramFilter = WorkplaceFilter.ofString("routeTelegramFilter");
            withDeviationsFilter = WorkplaceFilter.ofBoolean("withDeviationsFilter");
            documentNumberFilter = WorkplaceFilter.ofString("documentNumberFilter");
            shipmentConditionFilter  = new WorkplaceFilter<>("shipmentConditionFilter",
                    shipmentConditionFilterConverter);
            transshipmentActTypesFilter = new WorkplaceFilter<>("transshipmentActTypesFilter",
                    transshipmentActTypesFilterConverter);
            vehicleNumberFilter = WorkplaceFilter.ofString("vehicleNumberFilter");
            tankersFilter = new WorkplaceFilter<>("tankersFilter", tankersFilterConverter);
            operationPointFilter = new WorkplaceFilter<>("operationPointFilter", routeNodeFilterConverter);
            destinationPointFilter = new WorkplaceFilter<>("destinationPointFilter", routeNodeFilterConverter);
            transshipmentStatusesFilter = WorkplaceFilter.ofEnumCollection("transshipmentStatusFilter",
                    TransshipmentStatus.class);
            shipmentStatusesFilter = WorkplaceFilter.ofEnumCollection("shipmentStatusFilter", ShipmentStatus.class);
            approvalStatusFilter = WorkplaceFilter.ofEnum("approvalStatusFilter", ApprovalStatus.class);
            salesMarketFilter = WorkplaceFilter.ofEnum("salesMarketFilter", SalesMarket.class);
            salesOrderNumberFilter = WorkplaceFilter.ofString("salesOrderNumberFilter");
            transferStatusesFilter = WorkplaceFilter.ofEnumCollection("transferStatusesFilter", TransferStatus.class);
            additionalDocumentsTransferStatusesFilter = WorkplaceFilter.ofEnumCollection(
                    "additionalDocumentsTransferStatusesFilter", TransferStatus.class);
            planBatchFilter = WorkplaceFilter.ofString("planBatchIdFilter");
            idFilter = WorkplaceFilter.ofString("idFilter");
            showDeletedFilter = WorkplaceFilter.ofBoolean("showDeletedFilter");
            showPreviousFilter = WorkplaceFilter.ofBoolean("showPreviousFilter");
            showChildFilter = WorkplaceFilter.ofBoolean("showChildFilter");
            shoulderNumberFilter = WorkplaceFilter.ofString("shoulderNumberFilter");
            documentTypesFilter = WorkplaceFilter.ofEnumCollection("documentTypesFilter", ChainLinkType.class);
            chainLinksFilter = WorkplaceFilter.ofEnumCollection("chainLinksFilter", ChainLinkType.class);

            setFiltersValues();
        }

        @Override
        public void setFiltersValues() {
            sinceDate = workplaceSettings.getFilterValue(sinceDateFilter)
                    .orElseGet(LocalDate::now);
            tillDate = workplaceSettings.getFilterValue(tillDateFilter)
                    .orElseGet(LocalDate::now);
            contractNumber = workplaceSettings.getFilterValue(contractNumberFilter)
                    .orElse(null);
            mtrNode = workplaceSettings.getFilterValue(mtrNodeFilter)
                    .orElse(null);
            manufacturers = new ArrayList<>(workplaceSettings.getFilterValue(manufacturersFilter)
                    .orElseGet(ArrayList::new));
            customsCargoDeclaration = workplaceSettings.getFilterValue(customsCargoDeclarationFilter)
                    .orElse(null);
            routeTelegram = workplaceSettings.getFilterValue(routeTelegramFilter)
                    .orElse(null);
            withDeviations = workplaceSettings.getFilterValue(withDeviationsFilter)
                    .orElse(null);
            documentNumber = workplaceSettings.getFilterValue(documentNumberFilter)
                    .orElse(null);
            shipmentCondition = workplaceSettings.getFilterValue(shipmentConditionFilter)
                    .orElse(null);
            transshipmentActTypes = new ArrayList<>(workplaceSettings.getFilterValue(transshipmentActTypesFilter)
                    .orElseGet(ArrayList::new));
            vehicleNumber = workplaceSettings.getFilterValue(vehicleNumberFilter)
                    .orElse(null);
            tankers = new ArrayList<>(workplaceSettings.getFilterValue(tankersFilter)
                    .orElseGet(ArrayList::new));
            operationPoint = workplaceSettings.getFilterValue(operationPointFilter)
                    .orElse(null);
            destinationPoint = workplaceSettings.getFilterValue(destinationPointFilter)
                    .orElse(null);
            transshipmentStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transshipmentStatusesFilter)
                    .orElseGet(ArrayList::new));
            shipmentStatuses = new ArrayList<>(workplaceSettings.getFilterValue(shipmentStatusesFilter)
                    .orElseGet(ArrayList::new));
            approvalStatus = workplaceSettings.getFilterValue(approvalStatusFilter)
                    .orElse(null);
            salesMarket = workplaceSettings.getFilterValue(salesMarketFilter)
                    .orElse(null);
            salesOrderNumber = workplaceSettings.getFilterValue(salesOrderNumberFilter)
                    .orElse(null);
            transferStatuses = new ArrayList<>(workplaceSettings.getFilterValue(transferStatusesFilter)
                    .orElseGet(ArrayList::new));
            additionalDocumentsTransferStatuses = new ArrayList<>(
                    workplaceSettings.getFilterValue(additionalDocumentsTransferStatusesFilter)
                            .orElseGet(ArrayList::new));
            planBatch = workplaceSettings.getFilterValue(planBatchFilter)
                    .orElse(null);
            id = workplaceSettings.getFilterValue(idFilter)
                    .orElse(null);
            showDeleted = workplaceSettings.getFilterValue(showDeletedFilter)
                    .orElse(false);
            showPrevious = workplaceSettings.getFilterValue(showPreviousFilter)
                    .orElse(false);
            showChild = workplaceSettings.getFilterValue(showChildFilter)
                    .orElse(false);
            shoulderNumber = workplaceSettings.getFilterValue(shoulderNumberFilter)
                    .orElse(null);
            documentTypes = new ArrayList<>(workplaceSettings.getFilterValue(documentTypesFilter)
                    .orElseGet(ArrayList::new));
            chainLinks = new ArrayList<>(workplaceSettings.getFilterValue(chainLinksFilter)
                    .orElseGet(ArrayList::new));
        }

        @Override
        public void save() {
            workplaceSettings.setFilterValue(sinceDateFilter, sinceDate);
            workplaceSettings.setFilterValue(tillDateFilter, tillDate);
            workplaceSettings.setFilterValue(contractNumberFilter, contractNumber);
            workplaceSettings.setFilterValue(mtrNodeFilter, mtrNode);
            workplaceSettings.setFilterValue(manufacturersFilter, manufacturers);
            workplaceSettings.setFilterValue(customsCargoDeclarationFilter, customsCargoDeclaration);
            workplaceSettings.setFilterValue(routeTelegramFilter, routeTelegram);
            workplaceSettings.setFilterValue(withDeviationsFilter, withDeviations);
            workplaceSettings.setFilterValue(documentNumberFilter, documentNumber);
            workplaceSettings.setFilterValue(shipmentConditionFilter, shipmentCondition);
            workplaceSettings.setFilterValue(transshipmentActTypesFilter, transshipmentActTypes);
            workplaceSettings.setFilterValue(vehicleNumberFilter, vehicleNumber);
            workplaceSettings.setFilterValue(tankersFilter, tankers);
            workplaceSettings.setFilterValue(operationPointFilter, operationPoint);
            workplaceSettings.setFilterValue(destinationPointFilter, destinationPoint);
            workplaceSettings.setFilterValue(transshipmentStatusesFilter, transshipmentStatuses);
            workplaceSettings.setFilterValue(shipmentStatusesFilter, shipmentStatuses);
            workplaceSettings.setFilterValue(approvalStatusFilter, approvalStatus);
            workplaceSettings.setFilterValue(salesMarketFilter, salesMarket);
            workplaceSettings.setFilterValue(salesOrderNumberFilter, salesOrderNumber);
            workplaceSettings.setFilterValue(transferStatusesFilter, transferStatuses);
            workplaceSettings.setFilterValue(additionalDocumentsTransferStatusesFilter,
                    additionalDocumentsTransferStatuses);
            workplaceSettings.setFilterValue(planBatchFilter, planBatch);
            workplaceSettings.setFilterValue(idFilter, id);
            workplaceSettings.setFilterValue(showDeletedFilter, showDeleted);
            workplaceSettings.setFilterValue(showPreviousFilter, showPrevious);
            workplaceSettings.setFilterValue(showChildFilter, showChild);
            workplaceSettings.setFilterValue(shoulderNumberFilter, shoulderNumber);
            workplaceSettings.setFilterValue(documentTypesFilter, documentTypes);
            workplaceSettings.setFilterValue(chainLinksFilter, chainLinks);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            sinceDate = LocalDate.now();
            tillDate = LocalDate.now();
            contractNumber = null;
            mtrNode = null;
            manufacturers = new ArrayList<>();
            customsCargoDeclaration = null;
            routeTelegram = null;
            withDeviations = null;
            documentNumber = null;
            shipmentCondition = null;
            transshipmentActTypes = new ArrayList<>();
            vehicleNumber = null;
            tankers = new ArrayList<>();
            operationPoint = null;
            destinationPoint = null;
            transshipmentStatuses = new ArrayList<>();
            shipmentStatuses = new ArrayList<>();
            approvalStatus = null;
            salesMarket = null;
            salesOrderNumber = null;
            transferStatuses = new ArrayList<>();
            additionalDocumentsTransferStatuses = new ArrayList<>();
            planBatch = null;
            id = null;
            showDeleted = false;
            showPrevious = false;
            showChild = false;
            shoulderNumber = null;
            documentTypes = new ArrayList<>();
            chainLinks = new ArrayList<>();
        }

        public SupplyChainsSearchCriteria toSearchCriteria() {
            val vehicleNumbers = StringUtils.split(
                    strip(vehicleNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val routeTelegrams = StringUtils.split(
                    strip(routeTelegram), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val documentNumbers = StringUtils.split(
                    strip(documentNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val salesOrderNumbers = StringUtils.split(
                    strip(salesOrderNumber), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val planBatches = StringUtils.split(
                    strip(planBatch), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);
            val ids = StringUtils.split(
                    strip(id), Constants.STRING_FILTER_MULTIPLE_VALUES_SPLITTER_REGEX);

            return SupplyChainsSearchCriteria.builder()
                    .sinceDate(sinceDate)
                    .tillDate(tillDate)
                    .contractNumberTemplate(strip(contractNumber))
                    .mtrId(extractField(mtrNode, MaterialTechnicalResourceNodeDto::getId))
                    .manufacturerIds(extractIds(manufacturers))
                    .customsCargoDeclaration(strip(customsCargoDeclaration))
                    .routeTelegrams(routeTelegrams)
                    .withDeviations(withDeviations)
                    .documentNumbers(documentNumbers)
                    .shipmentConditionId(extractField(shipmentCondition, ShipmentConditionDto::getId))
                    .transshipmentActTypes(transshipmentActTypes)
                    .vehicleNumbers(vehicleNumbers)
                    .tankerIds(extractIds(tankers))
                    .operationPointId(extractField(operationPoint, RouteNodeDto::getId))
                    .destinationPointId(extractField(destinationPoint, RouteNodeDto::getId))
                    .transshipmentStatuses(transshipmentStatuses)
                    .shipmentStatuses(shipmentStatuses)
                    .approvalStatus(approvalStatus)
                    .salesMarket(salesMarket)
                    .salesOrderNumbers(salesOrderNumbers)
                    .transferStatuses(transferStatuses)
                    .additionalDocumentTransferStatuses(additionalDocumentsTransferStatuses)
                    .planBatches(planBatches)
                    .ids(ids)
                    .showDeleted(showDeleted)
                    .showPrevious(showPrevious)
                    .showChild(showChild)
                    .shoulderNumber(shoulderNumber)
                    .documentTypes(documentTypes)
                    .chainLinks(chainLinks)
                    .build();
        }
    }
}
