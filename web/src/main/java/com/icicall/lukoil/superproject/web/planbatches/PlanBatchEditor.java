package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.ideal.portal.spring.web.user.AccessLevels;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationService;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentsService;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionWrapperService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.application.transportationorders.placements.TransportationOrderPlacementService;
import com.icicall.lukoil.superproject.application.transportationorders.placements.TransportationOrderRefineryConfirmationHelper;
import com.icicall.lukoil.superproject.application.transporthubs.TransportHubService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uploads.UploadDocuments;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractType;
import com.icicall.lukoil.superproject.common.contracts.ContractVersion;
import com.icicall.lukoil.superproject.common.contracts.Division;
import com.icicall.lukoil.superproject.common.contracts.TradeDocumentType;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.utils.AuthoritiesUtils;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.utils.PlanBatchTypeUtils;
import com.icicall.lukoil.superproject.common.utils.UomUtils;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowRestriction;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.QualityIndicator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.VolumeWeightRecalculationParamDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.enums.BarrelRoundingMode;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.enums.PaymentOrderStatus;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.oildensitymassconversiontables.OilDensityMassConversionTableDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.common.web.planbatches.RelatedPlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.TankerloadsForAddingToPlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceSearchCriteria;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.DocumentTextDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.OrderServiceDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import com.icicall.lukoil.superproject.common.web.subsoiltractvolumes.SubsoilTractVolumeDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionWrapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.docs.UploadDocument;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations.RefineryConfirmationPrintedFormExporter;
import com.icicall.lukoil.superproject.web.externalencodingdictionaries.TransportationOrderHelper;
import com.icicall.lukoil.superproject.web.materialtechnicalresources.AvailablePlanningMaterialTechnicalResourcesNodes;
import com.icicall.lukoil.superproject.web.oiltypes.OilTypes;
import com.icicall.lukoil.superproject.web.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.web.tankerloads.TankerloadOrderPositionSorter;
import com.icicall.lukoil.superproject.web.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.web.uoms.Uoms;
import com.icicall.lukoil.superproject.web.utils.AmountUtils;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import com.icicall.lukoil.superproject.web.utils.EditableData;
import com.icicall.lukoil.superproject.web.utils.OilDensityMassConversionTables;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.icicall.ideal.idealfaces.el.Functions.getEnumDescriptionFromBundle;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.TRANSNEFT_COUNTERPARTY_CODE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.OilTypes.OIL_GOST_TU;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.PIPE;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL_PRODUCT;
import static com.icicall.lukoil.superproject.common.web.counterparties.Role.SUB_CONSIGNEE;
import static com.icicall.lukoil.superproject.common.web.enums.Market.EXPORT;
import static com.icicall.lukoil.superproject.common.web.enums.Market.INTERNAL;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType.COUNTERPARTY;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.AGENT_OIL;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.AGENT_OIL_PRODUCTS;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.OIL_PRODUCTS;
import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.PURCHASING_BATCH;
import static com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType.OVERWRITE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.getLocalizedYearMonth;
import static com.icicall.lukoil.superproject.web.utils.TankerNamingHelper.getTankerNameDto;
import static java.text.MessageFormat.format;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Objects.requireNonNullElse;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.reducing;
import static org.springframework.util.ObjectUtils.getDisplayString;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlanBatchEditor implements EditorController<PlanBatchDto> {
    final PlanBatchService planBatchService;
    final TankerloadService tankerloadService;
    final TankerloadPositionWrapperService tankerloadPositionWrapperService;
    final UploadDocuments uploadDocuments;
    final MaterialTechnicalResourceNodeService mtrNodeService;
    final Uoms uoms;
    final OilTypes oilTypes;
    final AvailablePlanningMaterialTechnicalResourcesNodes availableMtrNodes;
    final TransshipmentActService transshipmentActService;
    final ResourceBundle messagesBundle;
    final ResourceBundle applicationBundle;
    final TransportationOrderService transportationOrderService;
    final ShipmentConditions shipmentConditions;
    final ContractService contractService;
    final SupplyConditionService supplyConditionService;
    final SupplyDirectionService supplyDirectionService;
    final CounterpartyService counterpartyService;
    final CustomCargoDeclarationService customCargoDeclarationService;
    final TransshipmentActTypes transshipmentActTypes;
    final TransportHubService transportHubService;
    final TransportationOrderPlacementService transportationOrderPlacementService;
    final TransportationOrderRefineryConfirmationHelper refineryConfirmationHelper;
    final PlanBatchToPlaceTransportationOrderModifyDeterminer modifyDeterminer;
    final ResourceBundle transportationOrderPlacementBundle;
    final ConsigneeNamingHelper consigneeNamingHelper;
    final PrintedFormHelper printedFormHelper;
    final User currentUser;
    final AccessLevels accessLevels;
    final SalesPlaceService salesPlaceService;
    final TankerloadOrderPositionSorter tankerloadOrderPositionSorter;
    final TransportationOrderHelper transportationOrderHelper;
    final RefineryConfirmationPrintedFormExporter refineryConfirmationExporter;
    final ResponsiblePersonsService responsiblePersonsService;
    final AuthorityDocumentsService authorityDocumentsService;
    final ResourceBundle enumsBundle;
    final CargoFlowService cargoFlowService;
    final LocaleController localeController;
    final PlannedOrderService plannedOrderService;
    final ExternalEncodingDictionaryService externalEncodingDictionaryService;
    final OilDensityMassConversionTables oilDensityMassConversionTables;

    @Getter
    @Qualifier("refineryConfirmationSignatories")
    final List<ResponsiblePersonDto> refineryConfirmationSignatories;
    @Getter
    @Qualifier("transportationOrderSignatories")
    final List<ResponsiblePersonDto> transportationOrderSignatories;

    /**
     * Вспомогательный класс для получения значения из соответствий кодировок справочников.
     */
    ExternalDescriptionsMatchingHelper externalDescriptionsMatchingHelper;

    @Getter
    PlanBatchDto planBatch;

    @Getter
    ShippingDocumentDto shippingDocument;

    @Getter
    List<SalesPlaceDto> availableSalesPlaces = Collections.emptyList();

    @Getter
    List<OilTypeDto> filteredOilTypes = Collections.emptyList();

    @Getter
    List<MaterialTechnicalResourceNodeDto> availableMtr = new ArrayList<>();

    @Getter
    List<OrderServicePaymentDto> orderServicePayments = Collections.emptyList();

    @Getter
    List<ServicePaymentTotalSumDto> servicePaymentTotalSums = Collections.emptyList();

    @Getter
    List<TransportationOrderDto> transportationOrders = Collections.emptyList();

    @Getter
    List<PlanBatchTransshipmentActDto> acceptanceActs = new ArrayList<>();

    @Getter
    List<TankerloadPositionTransshipmentActDto> tankerloadPositionActs = Collections.emptyList();

    @Getter
    List<PlanBatchTransshipmentActDto> shipmentActs = new ArrayList<>();

    @Getter
    List<PlanBatchTransshipmentActDto> acceptanceToCommissionActs = new ArrayList<>();

    @Getter
    List<RelatedPlanBatchWithQuantity> relatedPlanBatches = new ArrayList<>();

    @Getter
    List<AuthorityDocumentDto> transportationAuthorityDocuments = new ArrayList<>();

    @Getter
    List<AuthorityDocumentDto> refineryConfirmationAuthorityDocuments = new ArrayList<>();

    @Getter
    @Setter
    BigDecimal volumeTon;

    @Getter
    @Setter
    TransportationOrderDto selectedTransportationOrder;

    @Getter
    @Setter
    SubsoilTractDto chosenSubsoilTract;

    @Getter
    @Setter
    ContractDataDto salesContractData;

    @Getter
    boolean searchBySupplyDirection;

    @Getter
    @Setter
    ContractDataDto purchaseContractData;

    CounterpartyDto lukoilCounterparty;

    boolean previewMode = false;

    @Getter
    boolean planBatchHasPostStatus;

    @Getter
    boolean planBatchHasLinkedActPositionWithPostStatus;

    @Getter
    @Setter
    Integer activeTabIndex;

    Integer previousTabIndex;

    UploadDocumentDto transportationOrderUploadDocument;

    @Getter
    @Setter
    PlanBatchDto chosenPlanBatch;

    final List<TankerloadPositionDto> savedTankerloadPositions = new ArrayList<>();

    @Getter
    final List<TankerloadPositionWrapper> planBatchTankerloadPositions = new ArrayList<>();

    @Getter
    final List<TankerloadDto> availableTankerloads = new ArrayList<>();

    TransshipmentActDto chosenTransshipmentAct;

    TankerloadPositionTransshipmentActDto chosenTankerloadPosition;

    SalesPlaceDto previousSalesPlace;

    CargoFlowDto previousCargoFlow;

    /**
     * Поле содержащее недоступное для выбора значение района сбыта из ПП.
     */
    SalesPlaceDto unavailableSalesPlace;

    @Getter
    boolean isCompleteStatusDisabled;

    @Getter
    @Setter
    ResponsiblePersonDto transportationOrderSignatory;

    @Getter
    @Setter
    ResponsiblePersonDto refineryConfirmationSignatory;

    @Getter
    ResponsiblePersonDto executive;
    @Getter
    String currentExecutiveName;

    final EnumMap<PlanBatchEditorTab, RequiredFieldsValidator> tabValidators = new EnumMap<>(PlanBatchEditorTab.class) {
        {
            put(PlanBatchEditorTab.EMPTY_VALIDATOR, new EmptyRequiredFieldValidator());
            put(PlanBatchEditorTab.GENERAL_INFO_TAB, new PlanBatchGeneralInfoRequiredFieldValidator());
        }};

    @Override
    public void prepare(PlanBatchDto planBatch) {
        prepareEditorData(planBatch);

        // Если у нас происходит переход на вторую вкладку по ссылке, то у нас activeTabIndex будет равен 1,
        // однако из-за кеширования в браузере не будет вызываться onTabChange, где происходит валидация полей,
        // таким образом нам нужно выставлять activeTabIndex на первую вкладку, чтобы валидация сработала.
        if (activeTabIndex != null) {
            activeTabIndex = 0;
        }
    }

    public void prepareEditorData(PlanBatchDto planBatch) {
        this.planBatch = planBatch;
        previewMode = false;
        previousSalesPlace = planBatch.getSalesPlace();
        isCompleteStatusDisabled = planBatch.getId() != null && isComplete();
        previousTabIndex = 0;

        previousCargoFlow = planBatch.getCargoFlow();
        prepareShippingDocumentData(planBatch);
        fillTankerloads();
        fillBusinessOperationDependentFields();
        fillSalesContractData();
        fillPurchaseContractData();
        fillTransportationOrders();
        fillScheduleOwner();
        fillSelectedTransportationOrder();
        fillVolumeTon();
        fillOilTypes();
        fillAvailableSalesPlaces();
        fillTransportationContract();
        fillCounterparties();
        fillAcceptanceActs();
        fillTankerloadPositionActs();
        fillShipmentActs();
        fillAcceptanceToCommissionActs();
        fillRelatedPlanBatches();
        fillExecutiveData();
        fillSearchBySupplyDirection();
        fillPlanBatchPostStatus();
        fillPlanBatchLinkedActPositionPostStatus();
        fillAuthoritiesCurrentData();
        // Имя исполнителя зависит от состояния пп и транспортного заказа,
        // поэтому его нужно "доставать" после инициализации всего остального
        resolveExecutiveName();
        fillCargoFlow();
        fillAvailableMtr();
    }

    @Override
    public void save() {
        updatePlanBatchFields();
        RequestResult<PlanBatchDto> result = planBatchService.save(planBatch, extractElementFieldsToCollection(
                planBatchTankerloadPositions, TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new));

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(org.springframework.util.StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));
            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
        }
    }

    private void updatePlanBatchFields() {
        saveVolumeTon();
        saveMaterialTechnicalResource();
        saveIncoterms();
        saveChildPlanBatches();
        updateTransportationOrder();
        updateShippingDocument();
        updateSubsoilTractVolumes();
    }

    // В момент выполнения этого метода activeTabIndex уже имеет обновленное значение.
    public void onTabChange() {
        if (accessLevels.canWrite() && !planBatch.isDeleted()) {
            validateRequiredFields();
        }

        if (Faces.isValidationFailed()) {
            activeTabIndex = previousTabIndex;
            return;
        }

        if (isTransportationOrderTab()) {
            saveVolumeTon();
            updateExternalDescriptionsMatchingHelper();
            updateSelectedTransportationOrder();
        }

        fillAuthoritiesCurrentData();
        resolveExecutiveName();

        previousTabIndex = activeTabIndex;
    }

    private void updateExternalDescriptionsMatchingHelper() {
        Map<ExternalEncodingDictionaryDocumentType, Set<String>> codesByType = Map.of(COUNTERPARTY,
                transportationOrderService.extractDictionaryCodes(List.of(planBatch), COUNTERPARTY));

        externalDescriptionsMatchingHelper = new ExternalDescriptionsMatchingHelper(
                externalEncodingDictionaryService.buildExternalDescriptions(codesByType, TN));
    }

    private void validateRequiredFields() {
        tabValidators.get(PlanBatchEditorTab.getByTabIndex(planBatch, previousTabIndex)).validate();
    }

    private void prepareShippingDocumentData(PlanBatchDto planBatch) {
        shippingDocument = null;

        if (isTransportationInfoAvailable()) {
            shippingDocument = planBatch.getShippingDocument();

            if (shippingDocument != null) {
                fillServicePayments();
                if (!CollectionUtils.isEmpty(shippingDocument.getTexts())) {
                    shippingDocument.getTexts()
                            .sort(Comparator.comparing(DocumentTextDto::getType, nullsLast(naturalOrder()))
                                    .thenComparing(DocumentTextDto::getModifiedDate, nullsLast(naturalOrder()))
                                    .thenComparing(DocumentTextDto::getCreateDate, nullsLast(naturalOrder())));
                }
            } else if (isOutsideTransportation()) {
                shippingDocument = ShippingDocumentDto.builder()
                        .deleted(false)
                        .build();
            }
        }
    }

    private void fillScheduleOwner() {
        if (planBatch.getScheduleOwner() == null && planBatch.getCargoType() == CargoType.OIL
                && planBatch.getMarket() == EXPORT && planBatch.getBusinessOperation().isTransportable()) {
            planBatch.setScheduleOwner(getLukoilCounterparty());
        }
    }

    public void validate() {
        if (!isSubsoilTractVolumesSpecifiedCorrectly()) {
            ToastAssistant.showError(format(messagesBundle.getString("invalidSubsoilTractsVolume")));
            Faces.validationFailed();
        }

        if (!isSubsoilTractVolumesSumValid()) {
            String volume = formatDecimalValue("#,##0.####", volumeTon);
            ToastAssistant.showError(format(messagesBundle.getString("invalidSubsoilTractsSumMass"), volume));
            Faces.validationFailed();
        }

        if (!isSumChildPlanBatchesValid()) {
            ToastAssistant.showInfo(messagesBundle.getString("sumRelatedPlanBatchesMassesIsNotEqualToNetMass"));
        }

        if (isAnyTankerloadPositionMatchPredicate(TankerloadPositionDto::getNetVolume,
                v -> v.compareTo(volumeTon) > 0)) {

            ToastAssistant.showError(messagesBundle.getString("massNetToBeShippedExceedsBatchMassNet"));
            Faces.validationFailed();
        }

        CargoFlowDto cargoFlow = planBatch.getCargoFlow();

        if (cargoFlow != null && !cargoFlow.isActive()) {
            String message = messagesBundle.getString("cargoFlowDataWasChanged");
            if (isShippingDocumentReceived()) {
                ToastAssistant.showInfo(message);
            } else {
                ToastAssistant.showError(message);
                Faces.validationFailed();
            }
        }

        displayWarningIfSalesContractInPlanBatchDifferent();
    }

    private void displayWarningIfSalesContractInPlanBatchDifferent() {
        if (CollectionUtils.isEmpty(planBatchTankerloadPositions)) {
            return;
        }

        ContractDto salesContract = planBatch.getSalesContract();

        var tankerloads = planBatchTankerloadPositions.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(tp -> !tp.isDeleted())
                .map(TankerloadPositionDto::getTankerload)
                .collect(Collectors.toList());

        Set<Integer> linkedPlanBatchesWithDifferentSalesContract = tankerloads.stream()
                .flatMap(tp -> tp.getTankerloadPositions().stream())
                .filter(tp -> !tp.isDeleted())
                .map(TankerloadPositionDto::getPlanBatch)
                .filter(Objects::nonNull)
                .filter(pb -> !planBatch.equals(pb)
                        && !pb.isDeleted()
                        && !Objects.equals(salesContract, pb.getSalesContract()))
                .map(PlanBatchDto::getId)
                .collect(Collectors.toCollection(TreeSet::new));

        Integer planBatchId = planBatch.getId();
        if (planBatchId != null) {
            Set<UUID> linkedTankerloadIds = tankerloads.stream()
                    .map(TankerloadDto::getId)
                    .collect(Collectors.toSet());

            var savedLinkedPlanBatchesWithDifferentSalesContract =
                    tankerloadService.getPlanBatchIdsWithDifferentContract(
                            linkedTankerloadIds, planBatchId, extractField(salesContract, ContractDto::getId));

            savedLinkedPlanBatchesWithDifferentSalesContract.stream()
                    .filter(saved -> !linkedPlanBatchesWithDifferentSalesContract.contains(saved))
                    .forEach(linkedPlanBatchesWithDifferentSalesContract::add);
        }

        if (!CollectionUtils.isEmpty(linkedPlanBatchesWithDifferentSalesContract)) {
            val formattedPlanBatchIds = linkedPlanBatchesWithDifferentSalesContract.stream()
                    .map(String::valueOf)
                    .collect(joining(", "));

            ToastAssistant.showInfo(
                    format(messagesBundle.getString("specifiedContractDoesntMatchWithPlanBatchesFromRelatedTankerload"),
                            formattedPlanBatchIds)
            );
        }
    }

    public void addChosenSubsoilTract() {
        SubsoilTractVolumeDto subsoilTractVolume = SubsoilTractVolumeDto.builder()
                .id(UUID.randomUUID())
                .subsoilTract(chosenSubsoilTract)
                .value(volumeTon)
                .build();

        planBatch.getSubsoilTractVolumes().add(subsoilTractVolume);
    }

    private void fillPlanBatchPostStatus() {
        if (planBatch.getId() == null) {
            planBatchHasPostStatus = false;
            return;
        }

        planBatchHasPostStatus = planBatchService.hasPostedRequestStatuses(planBatch.getId());
    }

    private void fillPlanBatchLinkedActPositionPostStatus() {
        if (planBatch.getId() == null) {
            planBatchHasLinkedActPositionWithPostStatus = false;
            return;
        }

        planBatchHasLinkedActPositionWithPostStatus
                = planBatchService.hasLinkedActPositionsWithPostStatus(planBatch.getId());
    }

    private void fillAvailableMtr() {
        if (planBatch.getCargoType() == CargoType.OIL) {
            return;
        }

        availableMtr.clear();
        availableMtr.addAll(availableMtrNodes.getValuesByCargoType(planBatch.getCargoType()));

        updatePlanBatchAvailableMtr();

        if (planBatch.getId() == null && availableMtr.size() == 1) {
            planBatch.setMaterial(availableMtr.get(0));
        }
    }

    private void updatePlanBatchAvailableMtr() {
        if (planBatch.getMaterial() != null && !availableMtrNodes.isMtrAvailable(planBatch.getMaterial())) {
            availableMtr.add(planBatch.getMaterial());

            ToastAssistant.showInfo(messagesBundle.getString("cargoDataWasChanged"));
        }
    }

    private PlannedOrderDto fillPlannedOrderData() {
        if (!planBatch.getBusinessOperation().isTransportable()) {
            return null;
        }

        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .cargoType(planBatch.getCargoType())
                .period(planBatch.getShippingPeriod())
                .type(PlanningPeriodType.MONTH)
                .build();

        return plannedOrderService.find(searchCriteria)
                .orElse(null);
    }

    private void fillTransportationOrderSignatories() {
        // обнуляем значение, хранящееся в бине (необходимо при обновлении данных)
        transportationOrderSignatory = null;

        // при наличии значения в пп, проверяем его актуальность и актуальность самого подписанта,
        // если значение валидно - подставляем
        var pbTransportationOrderAuthorityDoc = planBatch.getTransportationOrderAuthorityDocument();

        if (pbTransportationOrderAuthorityDoc != null) {
            var pbTransportationOrderSignatory = extractField(
                    pbTransportationOrderAuthorityDoc.getAuthority(), AuthorityDto::getResponsiblePerson);

            if (transportationOrderSignatories.contains(pbTransportationOrderSignatory)) {
                transportationOrderSignatory = pbTransportationOrderSignatory;
            }
        }

        if (transportationOrderSignatory == null) {
            // если подписант не заполнился из пп, ищем подходящее значение в найденном списке
            transportationOrderSignatory = AuthoritiesUtils.chooseAppropriatePerson(
                    transportationOrderSignatories, PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY);
        }

        if (transportationOrderSignatory != null) {
            // если получилось выбрать подписанта (либо из пп, либо из найденных значений), сразу ищем его доверенности
            fillTransportationOrderAuthorityDocuments();
        }
    }

    private void fillTransportationOrderAuthorityDocuments() {
        transportationAuthorityDocuments.clear();

        var pbTransportationOrderAuthorityDoc = planBatch.getTransportationOrderAuthorityDocument();

        UUID counterpartyId = extractField(planBatch.getProducer(), CounterpartyDto::getId);

        val searchCriteria = AuthorityDocumentSearchCriteria.builder()
                .counterpartyId(counterpartyId)
                .printedFormAuthority(PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY)
                .date(LocalDate.now())
                .responsiblePersonsIds(Set.of(transportationOrderSignatory.getId()))
                .documentType(DocumentType.POWER_OF_ATTORNEY)
                .build();

        transportationAuthorityDocuments = authorityDocumentsService.getAll(searchCriteria);

        if (pbTransportationOrderAuthorityDoc != null
                && !transportationAuthorityDocuments.contains(pbTransportationOrderAuthorityDoc)) {
            planBatch.setTransportationOrderAuthorityDocument(null);
        }

        if (planBatch.getTransportationOrderAuthorityDocument() == null) {
            // если доверенность не подставилась из пп или же не была выбрана ранее, ищем подходящее значение из списка
            planBatch.setTransportationOrderAuthorityDocument(
                    AuthoritiesUtils.chooseAppropriateAuthorityDocument(transportationAuthorityDocuments));
        }
    }

    private void fillRefineryConfirmationSignatories() {
        // обнуляем значение, хранящееся в бине (необходимо при обновлении данных)
        refineryConfirmationSignatory = null;

        // при наличии значения в пп, проверяем его актуальность и актуальность самого подписанта,
        // если значение валидно - подставляем
        var pbRefineryConfirmationAuthorityDoc = planBatch.getRefineryConfirmationAuthorityDocument();

        if (pbRefineryConfirmationAuthorityDoc != null) {
            var pbRefineryConfirmationSignatory = extractField(
                    pbRefineryConfirmationAuthorityDoc.getAuthority(), AuthorityDto::getResponsiblePerson);

            if (refineryConfirmationSignatories.contains(pbRefineryConfirmationSignatory)) {
                refineryConfirmationSignatory = pbRefineryConfirmationSignatory;
            }
        }

        if (refineryConfirmationSignatory == null) {
            // если подписант не заполнился из пп, ищем подходящее значение в найденном списке
            refineryConfirmationSignatory = AuthoritiesUtils.chooseAppropriatePerson(
                    refineryConfirmationSignatories, PrintedFormAuthority.REFINERY_CONFIRMATION_SIGNATORY);
        }

        if (refineryConfirmationSignatory != null) {
            // если получилось выбрать подписанта (либо из пп, либо из найденных значений), сразу ищем его доверенности
            fillRefineryConfirmationAuthorityDocuments();
        }
    }

    private void fillRefineryConfirmationAuthorityDocuments() {
        refineryConfirmationAuthorityDocuments.clear();

        var pbRefineryConfirmationAuthorityDoc = planBatch.getRefineryConfirmationAuthorityDocument();

        UUID counterpartyId = extractField(planBatch.getSubConsignee(), CounterpartyDto::getId);

        val searchCriteria = AuthorityDocumentSearchCriteria.builder()
                .counterpartyId(counterpartyId)
                .printedFormAuthority(PrintedFormAuthority.REFINERY_CONFIRMATION_SIGNATORY)
                .date(LocalDate.now())
                .responsiblePersonsIds(Set.of(refineryConfirmationSignatory.getId()))
                .documentType(DocumentType.POWER_OF_ATTORNEY)
                .build();

        refineryConfirmationAuthorityDocuments = authorityDocumentsService.getAll(searchCriteria);

        if (pbRefineryConfirmationAuthorityDoc != null
                && !refineryConfirmationAuthorityDocuments.contains(pbRefineryConfirmationAuthorityDoc)) {
            planBatch.setRefineryConfirmationAuthorityDocument(null);
        }

        if (planBatch.getRefineryConfirmationAuthorityDocument() == null) {
            // если доверенность не подставилась из пп или же не была выбрана ранее, ищем подходящее значение из списка
            planBatch.setRefineryConfirmationAuthorityDocument(
                    AuthoritiesUtils.chooseAppropriateAuthorityDocument(refineryConfirmationAuthorityDocuments));
        }
    }

    private void fillAuthoritiesCurrentData() {
        if (isTransportationOrderTab()
                && isCanPlaceOrder()
                && planBatch.getBusinessOperation().isTransportable()) {

            fillTransportationOrderSignatories();

            if (isRefineryConfirmationCanBeFormed()) {
                // заполняем значения только, если подтверждение НПЗ может быть сформировано
                fillRefineryConfirmationSignatories();
            }
        }
    }

    public void resolveExecutiveName() {
        if (isTransportationOrderTab()) {
            if (selectedTransportationOrder != null
                    && selectedTransportationOrder.getExecutive() != null
                    && selectedTransportationOrder.getId() != null) {

                currentExecutiveName = selectedTransportationOrder.getExecutiveNameWithInitials();
            } else if (isCanPlaceOrder() && executive != null && isExecutiveValid(executive)) {
                currentExecutiveName = executive.getFormattedNameEndingWithInitials();
            } else {
                currentExecutiveName = null;
            }
        }
    }

    private void fillCargoFlow() {
        if (planBatch.getId() == null) {
            if (planBatch.getPlanBatchType() == AGENT_OIL
                    ||  planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION) {

                updateCargoFlow();
            }
        } else if (planBatch.getCargoFlow() != null && !planBatch.getCargoFlow().isActive()) {
            ToastAssistant.showInfo(messagesBundle.getString("cargoFlowDataWasChanged"));
        }
    }

    private boolean isTransportationOrderTab() {
        return activeTabIndex != null
                && activeTabIndex == 1
                && isTransportationInfoAvailable()
                && planBatch.getBusinessOperation().isTransportable();
    }

    private void fillExecutiveData() {
        executive = null;

        if (planBatch.getBusinessOperation().isTransportable()) {
            executive = responsiblePersonsService.findByLogin(currentUser.getUsername())
                    .orElse(null);
        }
    }

    private boolean isExecutiveValid(ResponsiblePersonDto executive) {
        List<PrintedFormAuthority> requiredAuthorities = new ArrayList<>();
        requiredAuthorities.add(PrintedFormAuthority.TRANSPORTATION_ORDER_EXECUTIVE);

        if (isRefineryConfirmationCanBeFormedBasedOnPlanBatch()) {
            requiredAuthorities.add(PrintedFormAuthority.REFINERY_CONFIRMATION_EXECUTIVE);
        }

        return transportationOrderHelper.isExecutiveValid(executive, requiredAuthorities);
    }

    public void onTransportationOrderSignatoryChange() {
        planBatch.setTransportationOrderAuthorityDocument(null);

        if (transportationOrderSignatory != null) {
            fillTransportationOrderAuthorityDocuments();
        }
    }

    public void onRefineryConfirmationSignatoryChange() {
        planBatch.setRefineryConfirmationAuthorityDocument(null);

        if (refineryConfirmationSignatory != null) {
            fillRefineryConfirmationAuthorityDocuments();
        }
    }

    private void fillSavedTankerloadPositions() {
        savedTankerloadPositions.clear();

        if (planBatch.getId() != null) {
            TankerloadPositionsSearchCriteria searchCriteria = TankerloadPositionsSearchCriteria.builder()
                    .planBatchId(planBatch.getId())
                    .build();

            savedTankerloadPositions.addAll(
                    tankerloadService.getAllTankerloadPositions(searchCriteria));
        }
    }

    private void fillTankerloads() {
        availableTankerloads.clear();
        planBatchTankerloadPositions.clear();

        fillSavedTankerloadPositions();

        if (planBatch.getId() != null) {
            planBatchTankerloadPositions.addAll(
                    tankerloadPositionWrapperService.wrapPositions(savedTankerloadPositions));
        } else {
            planBatchTankerloadPositions.addAll(planBatch.getCopiedTankerloadPositions()
                    .stream()
                    .map(p -> new TankerloadPositionWrapper(p, true, true, true))
                    .collect(Collectors.toCollection(ArrayList::new)));
        }

        availableTankerloads.addAll(getAvailableTankerloads(planBatch));
        planBatchTankerloadPositions
                .stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .map(TankerloadPositionDto::getTankerload)
                .forEach(p -> {
                    if (!availableTankerloads.contains(p)) {
                        availableTankerloads.add(p);
                    }
                });

        planBatchTankerloadPositions.sort(Comparator.comparing(
                wrapper -> wrapper.getTankerloadPosition().getTankerload().getShippingDateSince(),
                nullsLast(naturalOrder())));

        availableTankerloads.sort(Comparator.comparing(TankerloadDto::getShippingDateSince, nullsLast(naturalOrder())));
    }

    private void updatePurchaseContractData() {
        CounterpartyDto customer = isSellerFieldAvailable() && planBatch.getSeller() != null
                ? planBatch.getSeller()
                : planBatch.getProducer();

        if (customer != null) {
            var searchCriteria = ContractSearchCriteria.builder()
                    .username(currentUser.getUsername())
                    .customerId(customer.getId())
                    .customerNameTemplate(customer.getName())
                    .contractType(ContractType.MM)
                    .tradeDocumentTypes(getTradeDocumentTypes())
                    .cargoType(planBatch.getCargoType())
                    .skipDeleted(true)
                    .contractVersion(ContractVersion.LATEST_AGREEMENT)
                    .onlyActive(true)
                    .startDate(planBatch.getShippingPeriod().atDay(1))
                    .endDate(planBatch.getShippingPeriod().atEndOfMonth())
                    .build();

            updateContractData(contractService.getContractData(searchCriteria),
                    purchaseContractData,
                    () -> messagesBundle.getString("purchaseContractHasBeenChanged"),
                    () -> messagesBundle.getString("moreThanOnePurchaseContractFound"),
                    c -> true,
                    c -> {
                        purchaseContractData = c;
                        onPurchaseContractDataChange();
                    },
                    () -> {
                        resetPurchaseContractData();

                        if (planBatch.getPlanBatchType() == PURCHASING_BATCH) {

                            if (planBatch.getCargoType() == CargoType.OIL) {
                                planBatch.setOilType(null);
                            }

                            if (planBatch.getCargoType() == CargoType.GAS_CONDENSATE) {
                                planBatch.setMaterial(null);
                            }
                        }
                    });
        }
    }

    private void updateSalesContractData() {
        CounterpartyDto customer = getSalesContractCustomer();

        if (customer != null) {
            var searchCriteria = ContractSearchCriteria.builder()
                    .username(currentUser.getUsername())
                    .customerId(customer.getId())
                    .customerNameTemplate(customer.getName())
                    .salesPlaceId(extractField(planBatch.getSalesPlace(), SalesPlaceDto::getId))
                    .contractType(ContractType.SD)
                    .tradeDocumentTypes(getTradeDocumentTypes())
                    .cargoType(getSalesContractCargoType())
                    .skipDeleted(true)
                    .contractVersion(ContractVersion.LATEST_AGREEMENT)
                    .onlyActive(true)
                    .searchBySupplyDirection(searchBySupplyDirection)
                    .startDate(planBatch.getShippingPeriod().atDay(1))
                    .endDate(planBatch.getShippingPeriod().atEndOfMonth())
                    .preferredMtrCode(getMtrCodeForSalesContractData())
                    .build();

            Predicate<ContractDataDto> salesContractPredicate = c -> isAgentPlanBatch()
                    || Objects.equals(salesContractData.getSupplyConditionId(), c.getSupplyConditionId())
                        && Objects.equals(salesContractData.getSupplyDirection(), c.getSupplyDirection());

            updateContractData(contractService.getContractData(searchCriteria),
                    salesContractData,
                    () -> messagesBundle.getString("salesContractHasBeenChanged"),
                    () -> messagesBundle.getString("moreThanOneSalesContractFound"),
                    salesContractPredicate,
                    c -> {
                        salesContractData = c;
                        onSalesContractDataChange();
                    },
                    () -> {
                        resetSalesContractData();

                        if (planBatch.isCommissionOilPlanBatch()) {
                            updateSalesPlaces();
                            fillSearchBySupplyDirection();
                        }

                        if (planBatch.getCargoType() == CargoType.OIL) {
                            planBatch.setOilType(null);
                            updateTankerloadPositionsSalesContract(null);
                        }
                    });
        }
    }

    private void updateContractData(List<ContractDataDto> contracts,
                                    ContractDataDto currentContract,
                                    Supplier<String> contractChangedMessageSupplier,
                                    Supplier<String> tooManyMessageSupplier,
                                    Predicate<ContractDataDto> matcher,
                                    Consumer<ContractDataDto> onSuccessUpdater,
                                    Runnable noMatchesAction) {

        if (!CollectionUtils.isEmpty(contracts)) {
            Optional<ContractDataDto> foundContract = Optional.empty();

            if (contracts.size() == 1) {
                foundContract = Optional.of(contracts.get(0));
            } else {
                ToastAssistant.showInfo(tooManyMessageSupplier.get());

                if (currentContract != null) {
                    foundContract = contracts.stream()
                            .filter(c -> currentContract.getMasterContractNumber().equals(c.getMasterContractNumber()))
                            .filter(matcher)
                            .limit(2)
                            .collect(reducing((a, b) -> null));
                }
            }

            if (foundContract.isPresent()) {
                ContractDataDto contract = foundContract.get();

                if (currentContract == null
                        || !(currentContract.getContractPositionId().equals(contract.getContractPositionId())
                                && matcher.test(contract))) {

                    if (currentContract != null
                            && !currentContract.getMasterContractNumber().equals(contract.getMasterContractNumber())) {

                        ToastAssistant.showInfo(contractChangedMessageSupplier.get());
                    }

                    onSuccessUpdater.accept(contract);
                }

                return;
            }
        }

        noMatchesAction.run();
    }

    private void updateTankerloadPositionsSalesContract(ContractDto salesContract) {
        planBatchTankerloadPositions.forEach(p -> p.getTankerloadPosition().setSalesContract(salesContract));
    }

    public void updateTankerloads() {
        if (planBatchTankerloadPositions.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .anyMatch(p -> !p.isDeleted())) {
            ToastAssistant.showInfo(messagesBundle.getString("tankerloadPositionsWereDeletedDueToChangingConditions"));
        }

        availableTankerloads.clear();
        planBatchTankerloadPositions.removeIf(TankerloadPositionWrapper::isNewPosition);
        planBatchTankerloadPositions.forEach(w -> {
            w.getTankerloadPosition().setInitial(false);
            w.deletePosition();
        });

        availableTankerloads.addAll(getAvailableTankerloads(planBatch));
        if (planBatch.getId() != null) {
            availableTankerloads.addAll(savedTankerloadPositions.stream()
                    .map(TankerloadPositionDto::getTankerload)
                    .filter(t -> !availableTankerloads.contains(t))
                    .collect(Collectors.toList()));
        }

        availableTankerloads.sort(Comparator.comparing(TankerloadDto::getShippingDateSince, nullsLast(naturalOrder())));
    }

    private List<TankerloadDto> getAvailableTankerloads(PlanBatchDto planBatch) {
        List<UUID> possibleTankerloadPorts = new ArrayList<>();

        if (planBatch.getPlanBatchType().isOilProduct() && planBatch.getDestinationPoint() != null) {

            possibleTankerloadPorts.addAll(transportHubService.findTransshipmentUnitsFor(
                            planBatch.getDestinationPoint(), SEA, planBatch.getCargoType())
                    .stream()
                    .map(RouteNodeDto::getId)
                    .collect(Collectors.toList()));
        }

        return tankerloadService.getAvailableTankerloads(
                new TankerloadsForAddingToPlanBatchSearchCriteria(planBatch, possibleTankerloadPorts));
    }

    private void fillTransportationOrders() {
        if (planBatch.getId() == null) {
            transportationOrders = Collections.emptyList();
            return;
        }

        TransportationOrderSearchCriteria searchCriteria = TransportationOrderSearchCriteria.builder()
                .planBatchId(planBatch.getId())
                .build();

        transportationOrders = transportationOrderService.getAll(searchCriteria)
                .stream()
                .sorted(Comparator.comparing(TransportationOrderDto::getChangeNumber)
                        .reversed())
                .collect(Collectors.toList());
    }

    /**
     * Метод позволяет заполнить поле выбираемой версии Заказа на вкладке Транспортные Документы.
     */
    private void fillSelectedTransportationOrder() {
        if (planBatch.getId() == null) {
            return;
        }

        updateExternalDescriptionsMatchingHelper();
        updateSelectedTransportationOrder();
    }

    private void updateSelectedTransportationOrder() {
        List<TankerloadPositionDto> positions = extractElementFieldsToCollection(planBatchTankerloadPositions,
                TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new);

        val latestPlannedOrder = fillPlannedOrderData();

        var placementContextBuilder = TransportationOrderPlacementContext.builder()
                .placementConfig(getPreviewPlacementConfig())
                .planBatch(planBatch)
                .plannedOrder(latestPlannedOrder)
                .tankerloadPositions(positions);

        if (isPlanBatchHasTransportationOrders())  {
            dropPreviewTransportationOrderIfPresent();

            TransportationOrderDto lastSavedTransportationOrder = transportationOrders.get(0);
            if (modifyDeterminer.isModified(planBatch,
                    lastSavedTransportationOrder,
                    positions,
                    externalDescriptionsMatchingHelper,
                    shippingDocument != null && shippingDocument.isRouteTelegramExists())) {
                var placementContext = placementContextBuilder
                        .transportationOrderLastVersion(lastSavedTransportationOrder)
                        .build();

                var previewTransportationOrder = transportationOrderPlacementService.buildPreview(placementContext)
                        .getTransportationOrder();

                transportationOrders.add(0, previewTransportationOrder);
                selectedTransportationOrder = previewTransportationOrder;
                previewMode = true;

                return;
            }

            selectedTransportationOrder = lastSavedTransportationOrder;
            previewMode = false;
            return;
        }

        selectedTransportationOrder = transportationOrderPlacementService.buildPreview(placementContextBuilder.build())
                .getTransportationOrder();
        previewMode = true;
    }

    private boolean isPlanBatchHasTransportationOrders() {
        return !CollectionUtils.isEmpty(transportationOrders);
    }

    private void dropPreviewTransportationOrderIfPresent() {
        if (transportationOrders.get(0).getId() == null) {
            transportationOrders.remove(0);
        }
    }

    private void fillBusinessOperationDependentFields() {
        if (planBatch.getId() != null || planBatch.getBusinessOperation() == null) {
            return;
        }

        if (planBatch.getMarket() == null) {
            planBatch.setMarket(planBatch.getBusinessOperation().getMarket());
        }

        if (planBatch.getTransportationTariffPayer() == null) {
            updateTransportationTariffPayer();
        }

        ShipmentConditionDto shipmentCondition = planBatch.getBusinessOperation().getShipmentCondition();
        if (shipmentConditions.getVisibleValues().contains(shipmentCondition)) {
            planBatch.setShipmentCondition(shipmentCondition);
        } else {
            ToastAssistant.showError(messagesBundle.getString("invalidShipmentConditionInBusinessOperation"));
            throw new IllegalStateException("Business operation's shipment condition with code "
                    + shipmentCondition.getCode() + " should be visible");
        }
    }

    private void fillSalesContractData() {
        if (planBatch.isCopy()) {
            updateSalesContractData();
            return;
        }

        ContractDto salesContract = planBatch.getSalesContract();
        if (salesContract == null) {
            salesContractData = null;
            return;
        }

        salesContractData = ContractDataDto.builder()
                .registryNumber(salesContract.getRegistryNumber())
                .fullNumber(salesContract.getFullNumber())
                .additionalAgreementNumber(salesContract.getAdditionalAgreementNumber())
                .parentContractNumber(salesContract.getParentContractNumber())
                .supplyConditionId(planBatch.getSupplyCondition() != null
                        ? planBatch.getSupplyCondition().getId()
                        : null)
                .supplyConditionName(planBatch.getSupplyCondition() != null
                        ? planBatch.getSupplyCondition().getName()
                        : null)
                .supplyDirection(planBatch.getSupplyDirection())
                .contractPositionId(planBatch.getSalesContractPosition().getId())
                .build();
    }

    private void fillPurchaseContractData() {
        if (planBatch.isCopy()) {
            updatePurchaseContractData();
            return;
        }

        ContractDto purchaseContract = planBatch.getPurchaseContract();
        if (purchaseContract == null) {
            purchaseContractData = null;
            return;
        }

        purchaseContractData = ContractDataDto.builder()
                .registryNumber(purchaseContract.getRegistryNumber())
                .fullNumber(purchaseContract.getFullNumber())
                .additionalAgreementNumber(purchaseContract.getAdditionalAgreementNumber())
                .parentContractNumber(purchaseContract.getParentContractNumber())
                .contractPositionId(planBatch.getPurchaseContractPosition().getId())
                .build();
    }

    private void fillAvailableSalesPlaces() {
        availableSalesPlaces.clear();
        unavailableSalesPlace = null;

        if (planBatch.getMarket() != null && planBatch.getProducer() != null) {
            UUID supplyDirectionId = null;

            if (planBatch.isCommissionOilPlanBatch()) {
                supplyDirectionId = Optional.ofNullable(salesContractData)
                        .map(ContractDataDto::getSupplyDirection)
                        .map(SupplyDirectionDto::getId)
                        .filter(supplyDirectionService::isPresentInSalesPlacesSupplyDirections)
                        .orElse(null);
            }

            SalesPlaceSearchCriteria searchCriteria = SalesPlaceSearchCriteria.builder()
                    .market(planBatch.getMarket())
                    .producer(planBatch.getProducer())
                    .cargoType(planBatch.getCargoType())
                    .supplyDirectionId(supplyDirectionId)
                    .businessOperationId(planBatch.getBusinessOperation().getId())
                    .username(currentUser.getUsername())
                    .restricted(true)
                    .build();
            availableSalesPlaces = salesPlaceService.getAllSalesPlacesForAddingToPlanBatch(searchCriteria);

            if (planBatch.getSalesPlace() != null && !availableSalesPlaces.contains(planBatch.getSalesPlace())) {
                unavailableSalesPlace = planBatch.getSalesPlace();
                ToastAssistant.showInfo(messagesBundle.getString("salesPlaceDataNoLongerValid"));
            }
        }

        if (planBatch.getSalesPlace() != null && !availableSalesPlaces.contains(planBatch.getSalesPlace())) {
            availableSalesPlaces.add(planBatch.getSalesPlace());
        }
    }

    private void updateSalesPlaces() {
        fillAvailableSalesPlaces();

        if (!CollectionUtils.isEmpty(availableSalesPlaces) && availableSalesPlaces.size() == 1) {
            planBatch.setSalesPlace(availableSalesPlaces.get(0));

            if (isNeedToUpdateRelatedFieldsWithNewSalesPlace()) {
                updateRelatedFieldsWithSalesPlace();
            }
        }
    }

    private void fillOilTypes() {
        if (planBatch.getPlanBatchType() == PlanBatchType.AGENT_OIL) {
            filteredOilTypes = oilTypes.getValues();
            return;
        }

        if (planBatch.getPlanBatchType() == PURCHASING_BATCH) {
            fillOilTypesFromContract(planBatch.getPurchaseContract());
            return;
        }

        fillOilTypesFromContract(planBatch.getSalesContract());
    }

    private void fillVolumeTon() {
        volumeTon = AmountUtils.getVolumeByUomKsssCode(planBatch.getAmount(), KsssCodeConstants.Uom.TON);
    }

    private void fillServicePayments() {
        if (shippingDocument == null || CollectionUtils.isEmpty(shippingDocument.getServices())) {
            orderServicePayments = Collections.emptyList();
            servicePaymentTotalSums = Collections.emptyList();
            return;
        }

        orderServicePayments = shippingDocument.getServices()
                .stream()
                .flatMap(this::buildServicePayments)
                .collect(Collectors.toList());

        orderServicePayments.sort(Comparator.comparing(OrderServicePaymentDto::getProviderSerialNumber)
                .thenComparing(OrderServicePaymentDto::getServiceSerialNumber)
                .thenComparing(OrderServicePaymentDto::isRelatedServicePayment)
                .thenComparing(OrderServicePaymentDto::getServiceName));

        if (orderServicePayments.isEmpty()) {
            servicePaymentTotalSums = Collections.emptyList();
            return;
        }

        servicePaymentTotalSums = orderServicePayments.stream()
                .collect(groupingBy(dto -> getDisplayString(dto.getCurrency())))
                .entrySet()
                .stream()
                .map(p -> buildServicePaymentTotalSum(p.getValue(), p.getKey()))
                .collect(Collectors.toList());
    }

    private ServicePaymentTotalSumDto buildServicePaymentTotalSum(@NonNull List<OrderServicePaymentDto> payments,
                                                                  String currency) {
        if (payments.isEmpty()) {
            return null;
        }

        return ServicePaymentTotalSumDto.builder()
                .serviceCostForOneTonTotal(getTotal(payments, OrderServicePaymentDto::getServiceCostForOneTon))
                .paymentSumTotal(getTotal(payments, OrderServicePaymentDto::getPaymentSum))
                .taxSumTotal(getTotal(payments, OrderServicePaymentDto::getTaxSum))
                .totalSumTotal(getTotal(payments, OrderServicePaymentDto::getTotalSum))
                .currency(currency)
                .build();
    }

    private <T> BigDecimal getTotal(List<T> list, Function<T, BigDecimal> getter) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }

        return list.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Stream<OrderServicePaymentDto> buildServicePayments(OrderServiceDto orderService) {
        return orderService.getPayments()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(s -> OrderServicePaymentDto.builder()
                        .paymentAssignmentOrderNumber(s.getPaymentAssignmentOrderNumber())
                        .serviceProviderName(orderService.getServiceProvider().getName())
                        .serviceName(buildComplexServiceName(s, orderService))
                        .quantityIn(s.getQuantityIn())
                        .quantityOut(s.getQuantityOut())
                        .serviceCostForOneTon(BigDecimalUtils.divide(s.getTotalSum(), s.getQuantityIn(), 4))
                        .paymentSum(s.getPaymentSum())
                        .taxSum(s.getTaxSum())
                        .taxRate(s.getTaxRate())
                        .totalSum(s.getTotalSum())
                        .currency(s.getCurrency().getName())
                        .providerSerialNumber(orderService.getProviderSerialNumber())
                        .serviceSerialNumber(orderService.getServiceSerialNumber())
                        .relatedServicePayment(s.getRelatedServicePaymentId() != null)
                        .build());
    }

    private String buildComplexServiceName(ServicePaymentDto servicePayment, OrderServiceDto orderService) {
        return String.format("%s (%s)", servicePayment.getService().getName(), orderService.getServiceType().getName());
    }

    private void fillAcceptanceActs() {
        if (planBatch.getId() == null) {
            acceptanceActs = new ArrayList<>();
            return;
        }

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .planBatchId(planBatch.getId())
                .actionType(ActionType.RECEIPT)
                .onlyActive(true)
                .build();

        acceptanceActs = transshipmentActService.getActs(searchCriteria)
                .stream()
                .filter(this::hasUndeletedPositions)
                .map(this::buildPlanBatchTransshipmentAct)
                .collect(Collectors.toCollection(ArrayList::new));

        acceptanceActs.sort(Comparator.comparing(PlanBatchTransshipmentActDto::getDate)
                .thenComparing(PlanBatchTransshipmentActDto::getNumber));
    }

    private boolean hasUndeletedPositions(TransshipmentActDto transshipmentAct) {
        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> Objects.equals(p.getPlanBatch(), planBatch))
                .anyMatch(p -> !p.isDeleted());
    }

    private void fillTankerloadPositionActs() {
        if (planBatch.getId() == null
                || !planBatch.getShipmentCondition().isSea()
                || CollectionUtils.isEmpty(planBatchTankerloadPositions)
                || !isShipmentsTableVisible()) {

            tankerloadPositionActs = Collections.emptyList();
            return;
        }

        tankerloadPositionActs = planBatchTankerloadPositions.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .map(p -> {
                    TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                            .planBatchId(planBatch.getId())
                            .tankerloadPositionId(p.getId())
                            .onlyActive(true)
                            .build();

                    TransshipmentActDto transshipmentAct = transshipmentActService.getActs(searchCriteria)
                            .stream()
                            .findFirst()
                            .orElse(null);

                    if (transshipmentAct == null) {
                        searchCriteria = TransshipmentActSearchCriteria.builder()
                                .tankerloadId(p.getTankerload().getId())
                                .loadingInstructionId(extractField(p.getLoadingInstruction(),
                                        LoadingInstructionDto::getId))
                                .billOfLadingPlanNumber(p.getBillOfLadingPlanNumber())
                                .planBatchId(p.getPlanBatch().getId())
                                .onlyActive(true)
                                .build();

                        transshipmentAct = transshipmentActService.getActs(searchCriteria)
                                .stream()
                                .findFirst()
                                .orElse(null);
                    }

                    return TankerloadPositionTransshipmentActDto.builder()
                            .transshipmentAct(transshipmentAct)
                            .tankerloadPosition(p)
                            .volume(getPositionVolume(transshipmentAct))
                            .build();
                })
                .collect(Collectors.toList());

        tankerloadPositionActs.sort(getTankerloadPositionComparator());
    }

    private Comparator<TankerloadPositionTransshipmentActDto> getTankerloadPositionComparator() {
        Comparator<TankerloadPositionTransshipmentActDto> byLoadingOrderPosition =
                (s1, s2) -> tankerloadOrderPositionSorter.sortOrderPositions(
                        checkIfTankerLoadIsNotNull(s1)
                                ? s1.getTankerloadPosition().getTankerload().getLoadingOrderPosition()
                                : null,
                        checkIfTankerLoadIsNotNull(s2)
                                ? s2.getTankerloadPosition().getTankerload().getLoadingOrderPosition()
                                : null);

        return Comparator.<TankerloadPositionTransshipmentActDto, LocalDate>comparing(
                positionAct -> positionAct.getTransshipmentAct() != null
                        ? positionAct.getTransshipmentAct().getDate()
                        : null, nullsLast(naturalOrder()))
                .thenComparing(positionAct -> positionAct.getTransshipmentAct() != null
                        ? positionAct.getTransshipmentAct().getNumber()
                        : null, nullsLast(naturalOrder()))
                .thenComparing(positionAct -> checkIfTankerLoadIsNotNull(positionAct)
                        ? positionAct.getTankerloadPosition().getTankerload().getShippingDateSince()
                        : null, nullsLast(naturalOrder()))
                .thenComparing(byLoadingOrderPosition.reversed());
    }

    private boolean checkIfTankerLoadIsNotNull(TankerloadPositionTransshipmentActDto positionAct) {
        return positionAct.getTankerloadPosition() != null
                && positionAct.getTankerloadPosition().getTankerload() != null;
    }

    private void fillShipmentActs() {
        if (planBatch.getId() == null || planBatch.getShipmentCondition().isSea() || !isShipmentsTableVisible()) {
            shipmentActs = new ArrayList<>();
            return;
        }

        TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                .planBatchId(planBatch.getId())
                .actionType(ActionType.DISPATCH)
                .onlyActive(true)
                .build();

        shipmentActs = transshipmentActService.getActs(searchCriteria)
                .stream()
                .filter(this::hasUndeletedPositions)
                .map(this::buildPlanBatchTransshipmentAct)
                .collect(Collectors.toCollection(ArrayList::new));

        shipmentActs.sort(Comparator.comparing(PlanBatchTransshipmentActDto::getDate)
                .thenComparing(PlanBatchTransshipmentActDto::getNumber));
    }

    public boolean isShipmentsTableVisible() {
        ShipmentConditionDto shipmentCondition = planBatch.getBusinessOperation().getShipmentCondition();

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION && shipmentCondition.isPipe()
                || planBatch.getPlanBatchType() == PURCHASING_BATCH) {

            return false;
        }

        return planBatch.getPlanBatchType() != COMMISSION_OIL_WITHOUT_TRANSPORTATION
                || (!shipmentCondition.isPipe() && !shipmentCondition.isRailway());
    }

    public CargoType getSalesContractCargoType() {
        if (isAgentPlanBatch()) {
            return null;
        }
        return planBatch.getCargoType();
    }

    public List<TradeDocumentType> getTradeDocumentTypes() {
        if (isAgentPlanBatch()) {
            return List.of(TradeDocumentType.SERVICES);
        }

        if (planBatch.getPlanBatchType() == PURCHASING_BATCH) {
            return List.of(TradeDocumentType.RAW_MATERIALS);
        }

        if (planBatch.isCommissionOilPlanBatch()) {
            return List.of(TradeDocumentType.SHIPMENT, TradeDocumentType.COMMISSION_AGENT);
        }

        return null;
    }

    private boolean isAgentPlanBatch() {
        return planBatch.getPlanBatchType() == AGENT_OIL_PRODUCTS
                || planBatch.getPlanBatchType() == AGENT_OIL;
    }

    public CounterpartyDto getSalesContractCustomer() {
        if (isRenderedContractServiceRecipient()) {
            return planBatch.getContractServiceRecipient();
        }

        if (planBatch.getPlanBatchType() == AGENT_OIL) {
            return planBatch.getProducer();
        }

        if (planBatch.getPlanBatchType().isOilProduct()) {
            return planBatch.getConsignee();
        }

        return planBatch.getCustomer();
    }

    private void fillAcceptanceToCommissionActs() {
        if (planBatch.getId() == null) {
            acceptanceToCommissionActs = new ArrayList<>();
            return;
        }

        if (planBatch.isCommissionOilPlanBatch()) {

            TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                    .planBatchId(planBatch.getId())
                    .actionType(ActionType.COMMISSION_ACCEPTANCE)
                    .onlyActive(true)
                    .build();

            acceptanceToCommissionActs = transshipmentActService.getActs(searchCriteria)
                    .stream()
                    .filter(this::hasUndeletedPositions)
                    .map(this::buildPlanBatchTransshipmentAct)
                    .collect(Collectors.toCollection(ArrayList::new));

            acceptanceToCommissionActs.sort(Comparator.comparing(PlanBatchTransshipmentActDto::getDate)
                    .thenComparing(PlanBatchTransshipmentActDto::getNumber));
        }
    }

    private PlanBatchTransshipmentActDto buildPlanBatchTransshipmentAct(@NonNull TransshipmentActDto transshipmentAct) {
        return PlanBatchTransshipmentActDto.builder()
                .transshipmentAct(transshipmentAct)
                .number(transshipmentAct.getNumber())
                .date(transshipmentAct.getDate())
                .operationPointName(transshipmentAct.getTransshipmentPoint().getName())
                .volume(getPositionVolume(transshipmentAct))
                .build();
    }

    private BigDecimal getPositionVolume(TransshipmentActDto transshipmentAct) {
        if (!isPlanBatchContained(transshipmentAct)) {
            return null;
        }

        return transshipmentAct.getPositions()
                .stream()
                .filter(p -> Objects.equals(p.getPlanBatch(), planBatch))
                .filter(p -> !p.isDeleted())
                .map(TransshipmentActPositionDto::getAmount)
                .filter(Objects::nonNull)
                .map(a -> a.getValue().multiply(UomUtils.getConversionRate(a.getUom().getCode(), TON)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void fillTransportationContract() {
        if (planBatch.getId() == null) {
            updateTransportationContract();
        }
    }

    private void updateTransportationContract() {
        Division division;
        switch (planBatch.getPlanBatchType()) {
            case AGENT_OIL:
            case COMMISSION_OIL_WITH_TRANSPORTATION:
                division = Division.OIL;
                break;

            case OIL_PRODUCTS:
            case AGENT_OIL_PRODUCTS:
                division = Division.OIL_PRODUCT;
                break;
            default:
                return;
        }

        List<ContractDto> transportationContracts = contractService.getAll(ContractSearchCriteria.builder()
                        .contractType(ContractType.MM)
                        .customerCode(TRANSNEFT_COUNTERPARTY_CODE)
                        .division(division)
                        .startDate(planBatch.getShippingPeriod().atDay(1))
                        .endDate(planBatch.getShippingPeriod().atEndOfMonth())
                        .skipDeleted(true)
                        .onlyActive(true)
                        .build());

        if (transportationContracts.size() == 1) {
            planBatch.setTransportationContract(transportationContracts.get(0));
        } else {
            planBatch.setTransportationContract(null);
        }
    }

    private void updateTransportationOrder() {
        List<TankerloadPositionDto> positions = extractElementFieldsToCollection(planBatchTankerloadPositions,
                TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new);
        TransportationOrderDto lastTransportationOrder = getLastOrderExceptPreview();

        if (lastTransportationOrder != null) {
            if (modifyDeterminer.isModified(planBatch,
                    lastTransportationOrder,
                    positions,
                    externalDescriptionsMatchingHelper,
                    shippingDocument != null && shippingDocument.isRouteTelegramExists())) {
                planBatch.setTransportationOrder(null);
            } else {
                planBatch.setTransportationOrder(lastTransportationOrder);
            }
        }
    }

    private void updateShippingDocument() {
        if (isOutsideTransportation()
                && StringUtils.isBlank(shippingDocument.getRouteTelegramNumber())
                && shippingDocument.getRouteTelegramDate() == null) {
            planBatch.setShippingDocument(null);
        } else {
            planBatch.setShippingDocument(shippingDocument);
        }
    }

    private void updateCargoFlow() {
        CounterpartyDto producer = planBatch.getProducer();
        if (producer != null) {
            var searchCriteria = CargoFlowSearchCriteria.builder()
                    .cargoType(planBatch.getCargoType())
                    .market(planBatch.getMarket())
                    .producerId(extractField(producer, CounterpartyDto::getId))
                    .salesPlaceId(extractField(planBatch.getSalesPlace(), SalesPlaceDto::getId))
                    .businessOperation(planBatch.getBusinessOperation())
                    .active(true)
                    .username(currentUser.getUsername())
                    .restricted(true)
                    .build();

            cargoFlowService.findSingle(searchCriteria)
                    .ifPresentOrElse(planBatch::setCargoFlow, () -> planBatch.setCargoFlow(null));

            onCargoFlowChange();
        }
    }

    private void fillCounterparties() {
        if (planBatch.getId() != null) {
            return;
        }

        planBatch.setConsignor(getLukoilCounterparty());

        if ((planBatch.getMarket() == EXPORT && planBatch.getPlanBatchType().isOilProduct())
                || planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION) {

            planBatch.setExporter(getLukoilCounterparty());
            planBatch.setSubConsignee(getLukoilCounterparty());
        }

        if (planBatch.getPlanBatchType() == AGENT_OIL) {
            setDefaultFieldsForAgentOil();
        }
    }

    private void setDefaultFieldsForAgentOil() {
        planBatch.setResourceOwner(getLukoilCounterparty());

        if (planBatch.getConsignee() == null) {
            planBatch.setConsignee(getLukoilCounterparty());
        }
    }

    private void fillRelatedPlanBatches() {
        relatedPlanBatches.clear();

        if (planBatch.getId() != null) {
            planBatchService.getParents(planBatch.getId())
                    .forEach(p -> relatedPlanBatches.add(
                            new RelatedPlanBatchWithQuantity(null, p, RelationType.PARENT)));

            planBatch.getChildPlanBatches()
                    .forEach(p -> relatedPlanBatches.add(
                            new RelatedPlanBatchWithQuantity(p.getId(), p.getChildPlanBatch(), RelationType.CHILD)));
        }
    }

    private TransportationOrderDto getLastOrderExceptPreview() {
        return transportationOrders
                .stream()
                .filter(to -> to.getId() != null)
                .limit(1)
                .findAny()
                .orElse(null);
    }

    private boolean isSubsoilTractVolumesSpecifiedCorrectly() {
        if (CollectionUtils.isEmpty(planBatch.getSubsoilTractVolumes())) {
            return true;
        }

        return planBatch.getSubsoilTractVolumes()
                .stream()
                .map(SubsoilTractVolumeDto::getValue)
                .filter(Objects::nonNull)
                .allMatch(v -> v.signum() > 0);
    }

    private boolean isSubsoilTractVolumesSumValid() {
        if (CollectionUtils.isEmpty(planBatch.getSubsoilTractVolumes())) {
            return true;
        }

        BigDecimal subtractVolume = planBatch.getSubsoilTractVolumes()
                .stream()
                .map(SubsoilTractVolumeDto::getValue)
                .filter(Objects::nonNull)
                .reduce(volumeTon, BigDecimal::subtract);

        return subtractVolume.signum() == 0;
    }

    private void saveMaterialTechnicalResource() {
        if (planBatch.getMaterial() != null || planBatch.getCargoType() != CargoType.OIL) {
            return;
        }

        MaterialTechnicalResourceNodeDto material =
                mtrNodeService.findByCode(KsssCodeConstants.MaterialTechnicalResources.OIL)
                        .orElseThrow();

        planBatch.setMaterial(material);
    }

    private void saveVolumeTon() {
        if (volumeTon != null) {
            UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON);
            AmountDto amount = AmountDto.builder()
                    .value(volumeTon)
                    .uom(uom)
                    .build();

            planBatch.setAmount(amount);
        }
    }

    private void saveIncoterms() {
        if (salesContractData == null) {
            return;
        }

        if (planBatch.isCommissionOilPlanBatch()) {

            SupplyConditionDto supplyCondition = salesContractData.getSupplyConditionId() != null
                    ? supplyConditionService.get(salesContractData.getSupplyConditionId())
                    : null;
            planBatch.setSupplyCondition(supplyCondition);

            val supplyDirection = Optional.ofNullable(salesContractData.getSupplyDirection())
                    .map(SupplyDirectionDto::getId)
                    .map(supplyDirectionService::get)
                    .orElse(null);

            planBatch.setSupplyDirection(supplyDirection);
        }
    }

    private void saveChildPlanBatches() {
        List<RelatedPlanBatchDto> childPlanBatches = relatedPlanBatches.stream()
                .filter(p -> p.relationType == RelationType.CHILD)
                .map(relatedPlanBatch ->
                        new RelatedPlanBatchDto(relatedPlanBatch.getId(), relatedPlanBatch.getPlanBatch()))
                .collect(Collectors.toList());

        planBatch.setChildPlanBatches(childPlanBatches);
    }

    private void updateSubsoilTractVolumes() {
        UomDto uom = uoms.getByCode(KsssCodeConstants.Uom.TON);

        planBatch.getSubsoilTractVolumes()
                .stream()
                .filter(v -> v.getValue() != null)
                .forEach(v -> v.setUom(uom));
    }

    private CounterpartyDto getLukoilCounterparty() {
        if (lukoilCounterparty == null) {
            lukoilCounterparty =
                    counterpartyService.getByCode(LUKOIL_COUNTERPARTY_CODE);
        }

        return lukoilCounterparty;
    }

    private void updateTransportationTariffPayer() {
        if (!planBatch.getBusinessOperation().isTransportable()) {
            return;
        }

        if (planBatch.getMarket() == EXPORT || planBatch.getPlanBatchType().isOilProduct()) {
            planBatch.setTransportationTariffPayer(getLukoilCounterparty());
            return;
        }

        if (planBatch.getMarket() == INTERNAL) {
            planBatch.setTransportationTariffPayer(planBatch.getProducer());
        }
    }

    public void onMarketChange() {
        planBatch.setCargoFlow(null);
        planBatch.setProducer(null);
        planBatch.setSeller(null);
        planBatch.setDeparturePoint(null);
        planBatch.setDestinationPoint(null);
        planBatch.setSalesPlace(null);
        resetPurchaseContractData();
        resetSalesContractData();
        planBatch.setMaterial(null);
        planBatch.setOilType(null);
        planBatch.setDestinationCountry(null);
        planBatch.setCompoundType(null);
        planBatch.setCustomCargoDeclarationRegistrationTerm(null);
        planBatch.setCustomCargoDeclaration(null);
        planBatch.setTemporaryCustomCargoDeclaration(null);
        updateTransportationTariffPayer();
        updateTankerloads();

        if (planBatch.getPlanBatchType().isOilProduct() && planBatch.getMarket() == EXPORT) {
            planBatch.setSubConsignee(getLukoilCounterparty());
            planBatch.setExporter(getLukoilCounterparty());
        } else {
            planBatch.setSubConsignee(null);
            planBatch.setExporter(null);
        }
    }

    public void onSalesPlaceChange() {
        planBatch.setDestinationPoint(null);
        planBatch.setDeparturePoint(null);
        planBatch.setCompoundType(null);

        updateCargoFlow();

        if (isNeedToUpdateRelatedFieldsWithNewSalesPlace()) {
            updateRelatedFieldsWithSalesPlace();
        }

        if (!isSeaTransportation()) {
            updateTankerloads();
        }

        if (planBatch.isCommissionOilPlanBatch()) {
            fillSearchBySupplyDirection();
            updateSalesContractData();
        }
    }

    private boolean isNeedToUpdateRelatedFieldsWithNewSalesPlace() {
        return planBatch.getSalesPlace() != null
                && !Objects.equals(planBatch.getSalesPlace(), previousSalesPlace)
                && planBatch.getPlanBatchType() == AGENT_OIL;
    }

    private void updateRelatedFieldsWithSalesPlace() {
        planBatch.setSubConsignee(null);
        previousSalesPlace = planBatch.getSalesPlace();

        fillConsigneesDependsOnSalesPlace();
    }

    private void fillConsigneesDependsOnSalesPlace() {
        if (planBatch.getMarket() == INTERNAL) {
            SalesPlaceDto salesPlace = planBatch.getSalesPlace();

            if (salesPlace.getSubConsignee() != null) {
                planBatch.setSubConsignee(salesPlace.getSubConsignee());
            }

            planBatch.setConsignee(salesPlace.getConsignee() != null
                    ? salesPlace.getConsignee()
                    : getLukoilCounterparty());
        }
    }

    public void onCargoFlowChange() {
        if (planBatch.getCargoFlow() == null) {
            planBatch.setDestinationPoint(null);
            planBatch.setDeparturePoint(null);
            planBatch.setCompoundType(null);
            previousCargoFlow = null;

            if (!isSeaTransportation()) {
                updateTankerloads();
            }

            return;
        }

        if (planBatch.getMarket() == null) {
            planBatch.setMarket(planBatch.getCargoFlow().getMarket());

            if (planBatch.getPlanBatchType().isOilProduct() && planBatch.getMarket() == EXPORT) {
                planBatch.setSubConsignee(getLukoilCounterparty());
                planBatch.setExporter(getLukoilCounterparty());
            } else {
                planBatch.setSubConsignee(null);
                planBatch.setExporter(null);
            }
        }

        boolean producerChanged = !Objects.equals(planBatch.getProducer(), planBatch.getCargoFlow().getProducer());

        if (producerChanged) {
            planBatch.setProducer(planBatch.getCargoFlow().getProducer());
        }

        planBatch.setSalesPlace(planBatch.getCargoFlow().getSalesPlace());

        if (isNeedToUpdateRelatedFieldsWithNewSalesPlace()) {
            updateRelatedFieldsWithSalesPlace();
        }

        if (!Objects.equals(planBatch.getCargoFlow(), previousCargoFlow)) {
            updateTransportationTariffPayer();
            previousCargoFlow = planBatch.getCargoFlow();
        }

        boolean tankerloadValidationFieldsChanged = false;
        if (planBatch.getPlanBatchType() != PURCHASING_BATCH) {

            if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION
                    && planBatch.getBusinessOperation().getShipmentCondition().isSea()) {

                // Обновляем список номинаций, если выбор грузопотока изменил поле
                // "Пункт отправления", влияющее на связку номинаций с плановой партией
                tankerloadValidationFieldsChanged = !Objects.equals(planBatch.getDeparturePoint(),
                        planBatch.getCargoFlow().getDeparturePoint());
            }

            planBatch.setDeparturePoint(planBatch.getCargoFlow().getDeparturePoint());
        }

        if (planBatch.getBusinessOperation().isDestinationPointRequired()) {

            if ((planBatch.getPlanBatchType() == PURCHASING_BATCH
                    && planBatch.getBusinessOperation().getShipmentCondition().isRiver())
                        || planBatch.getCargoType() == OIL_PRODUCT) {

                // Обновляем список номинаций, если выбор грузопотока изменил поле
                // "Пункт назначения", влияющее на связку номинаций с плановой партией
                tankerloadValidationFieldsChanged = !Objects.equals(planBatch.getDestinationPoint(),
                    planBatch.getCargoFlow().getDestinationPoint());
            }
            planBatch.setDestinationPoint(planBatch.getCargoFlow().getDestinationPoint());
        }

        if (producerChanged) {
            if (isPurchaseContractFieldAvailable()) {
                resetPurchaseContractData();
                updateSeller();
            }

            if (planBatch.getPlanBatchType() == PURCHASING_BATCH) {
                planBatch.setMaterial(null);
                planBatch.setOilType(null);
            }

            if (planBatch.getPlanBatchType() == AGENT_OIL) {
                resetSalesContractData();
                planBatch.setMaterial(null);
                planBatch.setOilType(null);
            }
        }

        if (planBatch.getCargoType() == CargoType.OIL && planBatch.getBusinessOperation().isTransportable()) {
            planBatch.setCompoundType(planBatch.getCargoFlow().getCompoundType());
        }

        if (tankerloadValidationFieldsChanged) {
            updateTankerloads();
        }

        updateSalesPlaces();
        fillSearchBySupplyDirection();
    }

    public void onProducerChange() {
        planBatch.setSalesPlace(null);
        planBatch.setDestinationPoint(null);
        planBatch.setDeparturePoint(null);
        planBatch.setCompoundType(null);
        planBatch.setSeller(null);

        if (isPurchaseContractFieldAvailable()) {
            resetPurchaseContractData();
            updateSeller();
            updatePurchaseContractData();
        }

        if (planBatch.getPlanBatchType() == AGENT_OIL) {
            updateSalesContractData();
        }
        updateSalesPlaces();
        updateCargoFlow();

        if (!isSeaTransportation()) {
            updateTankerloads();
        }

        if (planBatch.isCommissionOilPlanBatch()) {
            fillSearchBySupplyDirection();
        }
    }

    private void updateSeller() {
        CounterpartyDto producer = planBatch.getProducer();
        if (producer != null && producer.hasRole(Role.THIRD_PARTY)) {
            var counterpartiesWithSellerRole =
                    counterpartyService.getAll(CounterpartySearchCriteria.builder()
                            .role(Role.SELLER)
                            .build());

            var firstCounterparty = counterpartiesWithSellerRole.size() == 1
                    ? counterpartiesWithSellerRole.get(0)
                    : null;

            planBatch.setSeller(firstCounterparty);
        }
    }

    public void onConsigneeChange() {
        if (!planBatch.getPlanBatchType().isOilProduct()) {
            return;
        }

        if (isAgentPlanBatch()) {
            if (planBatch.getConsignee() == null) {
                if (planBatch.getMarket() == INTERNAL) {
                    planBatch.setContractServiceRecipient(null);
                }

                resetSalesContractData();
            }

            updateSalesContractData();
        }

        planBatch.setCustomCargoDeclaration(null);
        planBatch.setTemporaryCustomCargoDeclaration(null);
    }

    public void onContractServiceRecipientChange() {
        if (planBatch.getContractServiceRecipient() == null) {
            resetSalesContractData();
        } else {
            updateSalesContractData();
        }
    }

    public boolean isNoteFieldSizeShort() {
        if (planBatch == null) {
            return false;
        }

        val businessOperation = planBatch.getBusinessOperation();

        return switch (planBatch.getPlanBatchType()) {
            case OIL_PRODUCTS -> planBatch.getMarket() == EXPORT;
            case COMMISSION_OIL_WITH_TRANSPORTATION, AGENT_OIL_PRODUCTS -> true;
            case AGENT_OIL -> !businessOperation.isDestinationPointRequired()
                    || businessOperation.getShipmentCondition().isPipe();
            default -> false;
        };
    }

    private void resetPurchaseContractData() {
        planBatch.setPurchaseContract(null);
        planBatch.setPurchaseContractPosition(null);
        purchaseContractData = null;
    }

    private void resetSalesContractData() {
        planBatch.setSalesContract(null);
        planBatch.setSalesContractPosition(null);
        salesContractData = null;
    }

    public void onSalesContractDataChange() {
        if (salesContractData == null) {
            return;
        }

        ContractDto salesContract = contractService.get(salesContractData.getContractId());
        planBatch.setSalesContract(salesContract);

        boolean commissionOilPlanBatch = planBatch.isCommissionOilPlanBatch();
        if (commissionOilPlanBatch) {
            updateSalesPlaces();
            fillSearchBySupplyDirection();
        }

        if (commissionOilPlanBatch || planBatch.getPlanBatchType().isOilProduct()
                && !(isAgentPlanBatch() && planBatch.getMarket() == INTERNAL)) {

            CounterpartyDto customer = counterpartyService.get(salesContractData.getCustomer().getId());

            if (planBatch.getPlanBatchType().isOilProduct()) {
                planBatch.setConsignee(customer);
            } else {
                planBatch.setCustomer(customer);
                planBatch.setDestinationCountry(customer.getCountry());
            }
        }

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION) {
            planBatch.setConsignee(planBatch.getCustomer());
        }

        if (planBatch.getCargoType() == CargoType.OIL) {
            setOilTypeFromContract(planBatch.getSalesContract());
        }

        ContractPositionDto salesContractPosition = salesContractData.getContractPositionId() != null
                ? contractService.getPosition(salesContractData.getContractPositionId())
                : null;

        planBatch.setSalesContractPosition(salesContractPosition);
        planBatch.setCustomCargoDeclaration(null);
        planBatch.setTemporaryCustomCargoDeclaration(null);

        if (planBatch.getCargoType() == CargoType.OIL) {
            updateTankerloadPositionsSalesContract(planBatch.getSalesContract());
        }
    }

    public List<Role> getRolesForConsignee() {
        if (planBatch.getPlanBatchType().isOilProduct() && planBatch.getMarket() == INTERNAL) {
            return List.of(Role.LGO);
        }

        return  planBatch.getCargoType() == CargoType.OIL
                ? List.of(Role.CONSIGNEE)
                : null;
    }

    public void onCustomerChange() {
        if (planBatch.isCommissionOilPlanBatch()) {

            resetSalesContractData();
            planBatch.setSupplyCondition(null);
            planBatch.setSupplyDirection(null);
            planBatch.setMaterial(null);
            planBatch.setOilType(null);
            planBatch.setCustomCargoDeclaration(null);
            planBatch.setTemporaryCustomCargoDeclaration(null);
            planBatch.setDestinationCountry(extractField(planBatch.getCustomer(), CounterpartyDto::getCountry));

            if (!isSalesPlaceDisabled()) {
                planBatch.setSalesPlace(null);
                updateSalesPlaces();
            }

            fillSearchBySupplyDirection();
            updateSalesContractData();
        }

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION) {
            planBatch.setConsignee(planBatch.getCustomer());
        }
    }

    public void onPurchaseContractDataChange() {
        if (purchaseContractData == null) {
            return;
        }

        ContractDto purchaseContract = contractService.get(purchaseContractData.getContractId());
        planBatch.setPurchaseContract(purchaseContract);

        ContractPositionDto purchaseContractPosition = purchaseContractData.getContractPositionId() != null
                ? contractService.getPosition(purchaseContractData.getContractPositionId())
                : null;
        planBatch.setPurchaseContractPosition(purchaseContractPosition);

        if (planBatch.getPlanBatchType() != PURCHASING_BATCH) {
            return;
        }

        if (planBatch.getCargoType() == CargoType.OIL) {
            setOilTypeFromContract(planBatch.getPurchaseContract());
        }

        if (planBatch.getCargoType() == CargoType.GAS_CONDENSATE) {
            setMaterialFromContractPosition(purchaseContractPosition);
        }
    }

    public void onShippingMonthChange() {
        if (planBatch.getBusinessOperation().isTransportable()) {
            updateTransportationContract();
        }

        planBatch.setCustomCargoDeclaration(null);
        planBatch.setTemporaryCustomCargoDeclaration(null);

        updateTankerloads();

        if (isPurchaseContractFieldAvailable()) {
            updatePurchaseContractData();
        }

        if (planBatch.getPlanBatchType() != PURCHASING_BATCH && planBatch.getPlanBatchType() != OIL_PRODUCTS) {
            updateSalesContractData();
        }
    }

    public void onTemporaryCustomCargoDeclarationChange() {
        if (planBatch.getTemporaryCustomCargoDeclaration() == null) {
            return;
        }

        CustomCargoDeclarationDto fullDeclaration = customCargoDeclarationService.findByTemporaryDeclaration(
                        planBatch.getTemporaryCustomCargoDeclaration())
                .orElse(null);

        planBatch.setCustomCargoDeclaration(fullDeclaration);
    }

    public boolean isShippingDocumentReceived() {
        return shippingDocument != null
                && (shippingDocument.getPaymentAssignmentNumber() != null
                        || shippingDocument.getPaymentAssignmentDate() != null
                        || shippingDocument.getRouteTelegramNumber() != null
                        || shippingDocument.getRouteTelegramDate() != null);
    }

    public boolean isComplete() {
        return planBatch != null
                && planBatch.getReadinessStatus() == ReadinessStatus.COMPLETE;
    }

    private void fillOilTypesFromContract(ContractDto contract) {
        if (contract == null) {
            return;
        }

        List<OilTypeDto> contractOilTypes = contract.getOilTypes();
        if (CollectionUtils.isEmpty(contractOilTypes)) {
            filteredOilTypes = oilTypes.getValues();
            return;
        }

        filteredOilTypes = contractOilTypes;
    }

    private void setOilTypeFromContract(ContractDto contract) {
        if (contract == null) {
            return;
        }

        fillOilTypesFromContract(contract);

        if (CollectionUtils.isEmpty(contract.getOilTypes())) {
            planBatch.setOilType(oilTypes.getByCode(OIL_GOST_TU));
            return;
        }

        if (filteredOilTypes.size() == 1) {
            planBatch.setOilType(filteredOilTypes.get(0));
            return;
        }

        if (planBatch.getPlanBatchType() == PlanBatchType.AGENT_OIL
                || planBatch.getPlanBatchType() == PlanBatchType.PURCHASING_BATCH) {
            filteredOilTypes.stream()
                    .filter(ot -> ot.getCode().equals(OIL_GOST_TU))
                    .findAny()
                    .ifPresent(ot -> planBatch.setOilType(ot));
        }
    }

    private void setMaterialFromContractPosition(ContractPositionDto contractPosition) {
        if (contractPosition == null) {
            return;
        }

        MaterialTechnicalResourceNodeDto material = contractPosition.getMaterial();
        planBatch.setMaterial(material);

        updatePlanBatchAvailableMtr();
    }

    public void removeSubsoilTractVolume(SubsoilTractVolumeDto subsoilTractVolume) {
        planBatch.getSubsoilTractVolumes().remove(subsoilTractVolume);
    }

    /**
     * Метод позволяет разместить Заказ.
     * <br>
     * ВАЖНО: Данный метод также валидирует ПП, сохраняет ПП
     * и выполняет обработку связанных сущностей ПП (к примеру танкерные номинации).
     */
    public void placeOrder() throws IOException {
        validate();
        if (Faces.isValidationFailed()) {
            return;
        }

        if (!isCorrectlyFilledExportScheduleFields()) {
            ToastAssistant.showError(messagesBundle.getString("incorrectFilledExportScheduleFields"));
            return;
        }

        updatePlanBatchFields();
        val latestPlannedOrder = fillPlannedOrderData();

        if (latestPlannedOrder == null) {
            ToastAssistant.showError(format(messagesBundle.getString("missingMonthlyPlannedOrder"),
                    getLocalizedYearMonth(planBatch.getShippingPeriod(), localeController.getLocale())));
            return;
        }

        var placementContextBuilder = TransportationOrderPlacementContext.builder()
                .placementConfig(getPlacementConfig())
                .planBatch(planBatch)
                .plannedOrder(latestPlannedOrder)
                .tankerloadPositions(extractElementFieldsToCollection(planBatchTankerloadPositions,
                        TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new));

        if (selectedTransportationOrder.equals(getLastOrderExceptPreview())) {
            placementContextBuilder.placementConfig(getPlacementConfig(OVERWRITE));
            placementContextBuilder.transportationOrderLastVersion(selectedTransportationOrder);
        }

        val placementResult = transportationOrderPlacementService.placeOrder(placementContextBuilder.build());
        transportationOrderUploadDocument = placementResult.getTransportationOrderUploadDocument();

        externalDescriptionsMatchingHelper = new ExternalDescriptionsMatchingHelper(placementResult.getMatches());
        transportationOrderHelper.displayMatchesWarningMessages(placementResult.getMatches(), List.of(planBatch));

        clickHiddenDownloadButton();

        if (isRefineryConfirmationCanBeFormedBasedOnPlanBatch()) {
            String message = messagesBundle.getString("refineryConfirmationHasBeenFormed");
            ToastAssistant.showSuccess(message);
        }
    }

    public void unloadTransportationOrderDraft() throws IOException {
        if (!isCorrectlyFilledExportScheduleFields()) {
            ToastAssistant.showError(messagesBundle.getString("incorrectFilledExportScheduleFields"));
            return;
        }

        updatePlanBatchFields();
        val latestPlannedOrder = fillPlannedOrderData();

        if (latestPlannedOrder == null) {
            ToastAssistant.showError(format(messagesBundle.getString("missingMonthlyPlannedOrder"),
                    getLocalizedYearMonth(planBatch.getShippingPeriod(), localeController.getLocale())));
            return;
        }

        var placementContext = TransportationOrderPlacementContext.builder()
                .placementConfig(getDraftPlacementConfig())
                .planBatch(planBatch)
                .tankerloadPositions(extractElementFieldsToCollection(planBatchTankerloadPositions,
                        TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new))
                .plannedOrder(latestPlannedOrder)
                .build();

        val placementResult = transportationOrderPlacementService.buildDraft(placementContext);
        transportationOrderUploadDocument = placementResult.getTransportationOrderUploadDocument();

        externalDescriptionsMatchingHelper = new ExternalDescriptionsMatchingHelper(placementResult.getMatches());
        transportationOrderHelper.displayMatchesWarningMessages(placementResult.getMatches(), List.of(planBatch));

        clickHiddenDownloadButton();
    }

    private boolean isCorrectlyFilledExportScheduleFields() {
        if ((planBatch.getExportScheduleChangeDate() == null
                && StringUtils.isBlank(planBatch.getExportScheduleChangeNumber()))
                || planBatch.getExportScheduleChangeDate() != null
                    && !StringUtils.isBlank(planBatch.getExportScheduleChangeNumber())) {
            return true;
        }

        return false;
    }

    private TransportationOrderPlacementConfig getPlacementConfig() {
        var transportationOrderOperationType = isPlanBatchHasTransportationOrders()
                ? TransportationOrderOperationType.CORRECTION
                : TransportationOrderOperationType.CREATION;

        return getPlacementConfig(transportationOrderOperationType);
    }

    private TransportationOrderPlacementConfig getPlacementConfig(
            TransportationOrderOperationType transportationOrderOperationType) {
        return transportationOrderPlacementService.getPlacementConfig(
                executive,
                TransportationOrderType.SINGLE,
                transportationOrderOperationType,
                transportationOrderPlacementBundle,
                Functions::getEnumDescriptionFromBundle,
                consigneeNamingHelper,
                printedFormHelper::generateFileName);
    }

    private TransportationOrderPlacementConfig getDraftPlacementConfig() {
        var transportationOrderOperationType = isPlanBatchHasTransportationOrders()
                ? TransportationOrderOperationType.CORRECTION
                : TransportationOrderOperationType.CREATION;

        return transportationOrderPlacementService.getDraftPlacementConfig(
                executive,
                TransportationOrderType.SINGLE,
                transportationOrderOperationType,
                transportationOrderPlacementBundle,
                Functions::getEnumDescriptionFromBundle,
                consigneeNamingHelper,
                printedFormHelper::generateFileName);
    }

    private TransportationOrderPlacementConfig getPreviewPlacementConfig() {
        return transportationOrderPlacementService.getPreviewPlacementConfig(
                executive,
                TransportationOrderType.SINGLE,
                transportationOrderPlacementBundle);
    }

    public boolean isTransportationOrderButtonsDisabled() {
        return StringUtils.isBlank(currentExecutiveName)
                || (executive == null || !isExecutiveValid(executive))
                || transportationOrderSignatory == null
                || planBatch.getTransportationOrderAuthorityDocument() == null
                || (isRefineryConfirmationCanBeFormedBasedOnPlanBatch()
                    && (refineryConfirmationSignatory == null
                        || planBatch.getRefineryConfirmationAuthorityDocument() == null));
    }

    public void downloadTransportationOrderPlacement() throws IOException {
        downloadFile(transportationOrderUploadDocument);
        transportationOrderUploadDocument = null;
    }

    public void downloadTransportationOrderHistoryVersion() throws IOException {
        var uploadDocument =
                uploadDocuments.getDocumentByHeader(selectedTransportationOrder.getUploadDocumentHeaderId());
        downloadFile(uploadDocument);
    }

    public void downloadRefineryConfirmation() throws IOException {
        refineryConfirmationExporter.downloadReport(selectedTransportationOrder);
    }

    public void downloadDocument(DocumentTextDto document) throws IOException {
        downloadFile(uploadDocuments.getDocumentByHeader(document.getDocumentHeaderId()));
    }

    private void downloadFile(UploadDocument uploadDocument) throws IOException {
        Faces.sendFile(uploadDocument.getContent(), uploadDocument.getHeader().getFileName(), true);
    }

    private void downloadFile(UploadDocumentDto uploadDocument) throws IOException {
        Faces.sendFile(uploadDocument.getContent(), uploadDocument.getHeader().getFileName(), true);
    }

    public boolean isRefineryConfirmationCanBeFormed() {
        return refineryConfirmationHelper.canBeFormed(planBatch, selectedTransportationOrder);
    }

    public boolean isRefineryConfirmationCanBeFormedBasedOnPlanBatch() {
        return planBatch != null
                && planBatch.getPlanBatchType() == AGENT_OIL
                && planBatch.getSubConsignee() != null
                && planBatch.getSubConsignee().hasRole(Role.NPZ);
    }

    public boolean isRefineryConfirmationFieldsChanged() {
        TransportationOrderDto lastOrder = getLastOrderExceptPreview();

        if (lastOrder == null) {
            return true;
        }

        return refineryConfirmationHelper.isFieldsChanged(planBatch, lastOrder);
    }

    private void clickHiddenDownloadButton() {
        if (!FacesContext.getCurrentInstance().isValidationFailed()) {
            String clickDownloadButtonScript = "document.getElementById("
                    + "'planBatchEditorForm:planBatchEditor:planBatchTabs:hiddenDownloadPlaceOrder').click()";
            Ajax.oncomplete(clickDownloadButtonScript);

            Ajax.oncomplete("onTransportationOrderPlacement();updatePlanBatches();");
        }
    }

    public void unloadHistoryTransportationOrder() {
        UUID uploadDocumentHeaderId = selectedTransportationOrder.getUploadDocumentHeaderId();
        if (uploadDocumentHeaderId == null || !uploadDocuments.isExists(uploadDocumentHeaderId)) {
            ToastAssistant.showError(messagesBundle.getString("unableToFindDocument"));
            return;
        }

        clickHiddenDownloadOrderHistoryVersion();
    }

    private void clickHiddenDownloadOrderHistoryVersion() {
        String clickDownloadButtonScript = "document.getElementById("
                + "'planBatchEditorForm:planBatchEditor:hiddenDownloadOrderHistoryVersion').click()";
        Ajax.oncomplete(clickDownloadButtonScript);
    }

    public String getFormattedPositionNumberWithShipmentDates() {
        var portPositionNumber = requireNonNullElse(selectedTransportationOrder.getPortPositionNumber(), "");
        var shippingDateSince = requireNonNullElse(selectedTransportationOrder.getShippingDateSince(), "");
        var shippingDateTill = requireNonNullElse(selectedTransportationOrder.getShippingDateTill(), "");

        return String.format("№ %s, %s - %s", portPositionNumber, shippingDateSince, shippingDateTill);
    }

    public String getTransportationOrderVersionLabel() {
        if (selectedTransportationOrder == null) {
            return null;
        }

        if (selectedTransportationOrder.getId() == null) {
            return applicationBundle.getString("previewOrder");
        }

        return selectedTransportationOrder.equals(getLastOrderExceptPreview())
                ? applicationBundle.getString("currentVersion")
                : applicationBundle.getString("legacyVersion");
    }

    public boolean isCanPlaceOrder() {
        if (planBatch == null
                || planBatch.getId() == null
                || planBatch.getReadinessStatus() != ReadinessStatus.COMPLETE) {
            return false;
        }

        if (transportationOrders.isEmpty()) {
            return !planBatch.isDeleted();
        }

        TransportationOrderDto lastOrderExceptPreview = getLastOrderExceptPreview();

        if (lastOrderExceptPreview.getTransportationOrderType() == TransportationOrderType.MULTIPLE) {
            return false;
        }

        List<TankerloadPositionDto> positions = extractElementFieldsToCollection(planBatchTankerloadPositions,
                TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new);
        return previewMode && selectedTransportationOrder.equals(lastOrderExceptPreview)
                || (modifyDeterminer.isModified(planBatch,
                            lastOrderExceptPreview,
                            positions,
                            externalDescriptionsMatchingHelper,
                            shippingDocument != null && shippingDocument.isRouteTelegramExists())
                        && selectedTransportationOrder.getChangeNumber() > lastOrderExceptPreview.getChangeNumber());
    }

    public String getTransportationOrderPlacingConfirmation() {
        val isCreationOperationType = !isPlanBatchHasTransportationOrders();

        if (isCreationOperationType) {
            return messagesBundle.getString("areYouSureToPlaceTransportationOrder");
        }

        return selectedTransportationOrder.equals(getLastOrderExceptPreview())
                ? messagesBundle.getString("areYouSureToCorrectCurrentVersionTransportationOrder")
                : MessageFormat.format(
                        messagesBundle.getString("areYouSureToCorrectTransportationOrderWithNextChangeNumber"),
                        selectedTransportationOrder.getChangeNumber()
        );
    }

    public boolean isRenderedTankerloadInfo() {
        return planBatch.getShipmentCondition() != null
                && planBatch.getShipmentCondition().isSea()
                && isAnyTankerloadPositionMatchPredicate(Function.identity(), TankerloadPositionDto::isInitial);
    }

    public boolean isRenderedContractServiceRecipient() {
        CounterpartyDto consignee = extractField(planBatch, PlanBatchDto::getConsignee);
        return consignee != null
                && consignee.hasRole(SUB_CONSIGNEE)
                && planBatch.getPlanBatchType() == AGENT_OIL_PRODUCTS
                && planBatch.getMarket() == INTERNAL;
    }

    private <T> boolean isAnyTankerloadPositionMatchPredicate(Function<TankerloadPositionDto, T> mapper,
                                                              Predicate<T> predicate) {
        return planBatchTankerloadPositions.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(p -> !p.isDeleted())
                .map(mapper)
                .anyMatch(predicate);
    }

    public String getTransportationOrderHeaderInfo() {
        return MessageFormat.format(transportationOrderPlacementBundle.getString("transportationOrderHeaderInfo"),
                selectedTransportationOrder.getConsignorName(),
                getEnumDescriptionFromBundle(transportationOrderPlacementBundle, planBatch.getCargoType()));
    }

    public void createEmptyTankerloadPosition() {
        MaterialTechnicalResourceNodeDto material;
        ContractDto salesContract;
        TankerloadPositionShipmentStatus status;

        if (planBatch.getCargoType() == CargoType.OIL) {
            material = mtrNodeService.getByCode(KsssCodeConstants.MaterialTechnicalResources.OIL);
            salesContract = planBatch.getSalesContract();
            status = TankerloadPositionShipmentStatus.UNSPECIFIED;
        } else {
            material = planBatch.getMaterial();
            salesContract = null;
            status = null;
        }

        TankerloadPositionDto tankerloadPosition = TankerloadPositionDto.builder()
                .id(UUID.randomUUID())
                .planBatch(planBatch)
                .netVolume(volumeTon)
                .initial(planBatchTankerloadPositions.stream()
                        .map(TankerloadPositionWrapper::getTankerloadPosition)
                        .allMatch(TankerloadPositionDto::isDeleted))
                .material(material)
                .salesContract(salesContract)
                .tankerloadPositionShipmentStatus(status)
                .copyOrNew(true)
                .build();

        planBatchTankerloadPositions.add(new TankerloadPositionWrapper(tankerloadPosition, true, true, true));
    }

    public void removeTankerloadPosition(TankerloadPositionWrapper positionToRemove) {
        if (positionToRemove.isNewPosition()) {
            planBatchTankerloadPositions.remove(positionToRemove);
        } else {
            positionToRemove.deletePosition();
        }

        if (positionToRemove.getTankerloadPosition().isInitial()) {
            tankerloadService.findInitialPosition(extractElementFieldsToCollection(planBatchTankerloadPositions,
                            TankerloadPositionWrapper::getTankerloadPosition, ArrayList::new))
                    .ifPresent(p -> p.setInitial(true));
            positionToRemove.getTankerloadPosition().setInitial(false);
        }
    }

    public void onTankerloadChange(TankerloadPositionDto position) {
        if (position != null
                && position.getTankerload() != null
                && !CollectionUtils.isEmpty(position.getTankerload().getLoadingInstructions())) {
            ToastAssistant.showInfo(messagesBundle.getString("loadingInstructionHasBeenFormed"));
        }
    }

    public BigDecimal getTotalNetShippedVolume() {
        return planBatchTankerloadPositions.stream()
                .map(TankerloadPositionWrapper::getTankerloadPosition)
                .filter(p -> !p.isDeleted())
                .map(TankerloadPositionDto::getNetVolume)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean isAlreadyAdded(@NonNull PlanBatchDto planBatch) {
        return relatedPlanBatches.stream()
                .anyMatch(r -> r.getPlanBatch().equals(planBatch));
    }

    public void addChosenRelatedPlanBatch() {
        if (isAlreadyAdded(chosenPlanBatch)) {
            ToastAssistant.showError(messagesBundle.getString("selectedPlanBatchAlreadyAdded"));
            return;
        }

        relatedPlanBatches.add(new RelatedPlanBatchWithQuantity(null, chosenPlanBatch, RelationType.CHILD));
    }

    public void removeRelatedPlanBatch(@NonNull RelatedPlanBatchWithQuantity relatedPlanBatch) {
        relatedPlanBatches.remove(relatedPlanBatch);
    }

    public BigDecimal getTotalRelatedPlanBatches() {
        return getTotal(relatedPlanBatches, RelatedPlanBatchWithQuantity::getQuantity);
    }

    public void linkAgentPlanBathes() {
        List<PlanBatchDto> agentPlanBatches = planBatchService.getAll(PlanBatchSearchCriteria.builder()
                        .username(currentUser.getUsername())
                        .planBatchTypes(List.of(PlanBatchType.AGENT_OIL))
                        .cargoType(planBatch.getCargoType())
                        .shippingPeriod(planBatch.getShippingPeriod())
                        .producerIds(planBatch.getProducer() == null
                                ? null
                                : List.of(planBatch.getProducer().getId()))
                        .salesPlacesId(extractField(planBatch.getSalesPlace(), SalesPlaceDto::getId))
                        .resourceOwner(getLukoilCounterparty())
                        .parentless(true)
                        .showDeleted(false)
                        .restricted(true)
                    .build())
                .stream()
                .filter(p -> !isAlreadyAdded(p))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(agentPlanBatches)) {
            ToastAssistant.showInfo(messagesBundle.getString("noSuitablePlanBatches"));
            return;
        }

        agentPlanBatches.forEach(p -> relatedPlanBatches.add(
                new RelatedPlanBatchWithQuantity(null, p, RelationType.CHILD)));
    }

    private boolean isSumChildPlanBatchesValid() {
        if (CollectionUtils.isEmpty(relatedPlanBatches) || planBatch.getPlanBatchType() != PURCHASING_BATCH) {
            return true;
        }

        BigDecimal sumChildPlanBatches = getTotalRelatedPlanBatches();
        return sumChildPlanBatches != null && sumChildPlanBatches.compareTo(volumeTon) == 0;
    }

    public boolean isCommissionOilWithTransportationBySea() {
        return PlanBatchTypeUtils.isCommissionOilWithTransportationBySea(planBatch);
    }

    public boolean isCommissionOilWithTransportationBySeaWithDestinationPoint() {
        return isCommissionOilWithTransportationBySea()
                && planBatch.getBusinessOperation().isDestinationPointRequired();
    }

    private void fillChosenTransshipmentAct(TransshipmentActTypeDto actType,
                                            ShipmentConditionDto shipmentCondition,
                                            RouteNodeDto transshipmentPoint,
                                            RouteNodeDto destinationPoint,
                                            TankerloadPositionDto tankerloadPosition) {
        TransshipmentActDto.TransshipmentActDtoBuilder actBuilder = TransshipmentActDto.builder();

        if (planBatch.getPlanBatchType() == AGENT_OIL) {
            actBuilder = buildTransshipmentActFromAgentPlanBatch(actType, actBuilder);
        }

        chosenTransshipmentAct = actBuilder
                .actType(actType)
                .cargoType(planBatch.getCargoType())
                .shipmentCondition(shipmentCondition)
                .transshipmentPoint(transshipmentPoint)
                .destinationPoint(destinationPoint)
                .build();

        if (actType.getActionType() != ActionType.COMMISSION_ACCEPTANCE) {
            String conversionTableNumber = extractField(planBatch.getSalesContract(),
                    ContractDto::getQuantityConversionTable);

            if (!StringUtils.isBlank(conversionTableNumber)) {
                VolumeWeightRecalculationParamDto conversionTableNumberParam =
                        VolumeWeightRecalculationParamDto.builder()
                                .qualityIndicator(QualityIndicator.CONVERSION_TABLE_NUMBER)
                                .stringValue(conversionTableNumber)
                                .build();

                chosenTransshipmentAct.getVolumeWeightRecalculationParams().add(conversionTableNumberParam);

                BarrelRoundingMode roundingMode = oilDensityMassConversionTables.findByCode(conversionTableNumber)
                        .map(OilDensityMassConversionTableDto::getRoundingMode)
                        .orElse(BarrelRoundingMode.DOWN);

                VolumeWeightRecalculationParamDto barrelRoundingModeParam = VolumeWeightRecalculationParamDto.builder()
                        .qualityIndicator(QualityIndicator.BARREL_ROUNDING_MODE)
                        .stringValue(roundingMode.name())
                        .build();

                chosenTransshipmentAct.getVolumeWeightRecalculationParams().add(barrelRoundingModeParam);
            }
        }

        if (planBatch.getPlanBatchType() == AGENT_OIL) {
            TransshipmentActPositionDto position = buildTransshipmentActPosition(tankerloadPosition,
                    chosenTransshipmentAct.getAmount(),
                    chosenTransshipmentAct.getAdditionalAmounts());

            chosenTransshipmentAct.getPositions().add(position);
            return;
        }

        TransshipmentActPositionDto position = buildTransshipmentActPosition(tankerloadPosition);

        position.setPrimaryPosition(true);

        chosenTransshipmentAct.getPositions().add(position);
    }

    private TransshipmentActDto.TransshipmentActDtoBuilder buildTransshipmentActFromAgentPlanBatch(
            TransshipmentActTypeDto actType, TransshipmentActDto.TransshipmentActDtoBuilder actBuilder) {
        String number = null;
        List<AmountDto> additionalAmounts = new ArrayList<>(Collections.emptyList());

        String routeTelegramNumber = extractField(shippingDocument, ShippingDocumentDto::getRouteTelegramNumber);
        LocalDate date = planBatch.getShippingPeriod().atEndOfMonth();

        if (routeTelegramNumber != null) {
            number = actType.isDispatch()
                    ? String.format("D/%s", routeTelegramNumber)
                    : String.format("R/%s", routeTelegramNumber);
        }

        MaterialTechnicalResourceNodeDto material = planBatch.getMaterial();
        BigDecimal volumeAmount = actType.isDispatch()
                ? extractField(shippingDocument, ShippingDocumentDto::getQuantityIn)
                : extractField(shippingDocument, ShippingDocumentDto::getQuantityOut);

        UomDto uom = uoms.getUomBy(planBatch.getShipmentCondition(), planBatch.getCargoType());

        AmountDto volume = volumeAmount == null
                ? null
                : AmountDto.builder()
                    .value(volumeAmount)
                    .uom(uom)
                    .build();

        if (volume != null) {
            additionalAmounts.add(volume);
        }

        return actBuilder
                .date(date)
                .number(number)
                .material(material)
                .amount(volume)
                .additionalAmounts(additionalAmounts);
    }

    private TransshipmentActPositionDto buildTransshipmentActPosition(TankerloadPositionDto tankerloadPosition) {
        return TransshipmentActPositionDto.builder()
                .transshipmentAct(chosenTransshipmentAct)
                .planBatch(planBatch)
                .tankerloadPosition(tankerloadPosition)
                .copyOrNew(true)
                .build();
    }

    private TransshipmentActPositionDto buildTransshipmentActPosition(TankerloadPositionDto tankerloadPosition,
                                                                      AmountDto amount,
                                                                      List<AmountDto> additionalAmounts) {
        return TransshipmentActPositionDto.builder()
                .transshipmentAct(chosenTransshipmentAct)
                .planBatch(planBatch)
                .tankerloadPosition(tankerloadPosition)
                .amount(amount)
                .additionalAmounts(additionalAmounts)
                .copyOrNew(true)
                .build();
    }

    private ShipmentConditionDto resolveFirstTransportLegShipmentCondition() {
        return planBatch.getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION
                || planBatch.getPlanBatchType() == PURCHASING_BATCH
                    ? planBatch.getBusinessOperation().getShipmentCondition()
                    : shipmentConditions.getByCode(PIPE);
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> createAcceptanceAct() {
        RouteNodeDto transshipmentPoint = null;
        RouteNodeDto destinationPoint = null;

        ShipmentConditionDto shipmentCondition = planBatch.getBusinessOperation().getShipmentCondition();
        Market market = planBatch.getBusinessOperation().getMarket();

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION && shipmentCondition.isSea()) {
            destinationPoint = transportHubService.findTransshipmentUnitFor(planBatch.getDeparturePort(),
                            PIPE,
                            planBatch.getCargoType())
                    .orElse(planBatch.getDeparturePort());
            transshipmentPoint = destinationPoint;
        }

        if ((planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION && shipmentCondition.isPipe())
                || (planBatch.getPlanBatchType() == AGENT_OIL && market == INTERNAL)
                || (planBatch.getPlanBatchType() == PURCHASING_BATCH)) {

            transshipmentPoint = planBatch.getDestinationPoint();
            destinationPoint = planBatch.getDestinationPoint();
        }

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITHOUT_TRANSPORTATION
                && (shipmentCondition.isPipe() || shipmentCondition.isRailway())) {

            transshipmentPoint = planBatch.getDeparturePoint();
            destinationPoint = planBatch.getDeparturePoint();
        }

        ShipmentConditionDto transshipmentActShipmentCondition = resolveFirstTransportLegShipmentCondition();
        var acceptanceActType = transshipmentActTypes.getByActionTypeAndShipmentCondition(
                ActionType.RECEIPT,
                transshipmentActShipmentCondition);

        fillChosenTransshipmentAct(acceptanceActType,
                transshipmentActShipmentCondition,
                transshipmentPoint,
                destinationPoint,
                null);

        return EditableData.of(chosenTransshipmentAct);
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> getTransshipmentAct(UUID transshipmentActId) {
        chosenTransshipmentAct = transshipmentActService.get(transshipmentActId);
        return EditableData.of(chosenTransshipmentAct);
    }

    public void addChosenAcceptanceAct() {
        if (chosenTransshipmentAct == null) {
            return;
        }

        acceptanceActs.add(buildPlanBatchTransshipmentAct(chosenTransshipmentAct));

        updatePlanBatchLinkedActPositionPostStatus(chosenTransshipmentAct);
    }

    public void updateAcceptanceActs() {
        acceptanceActs.removeIf(act -> act.transshipmentAct.equals(chosenTransshipmentAct));
        acceptanceActs.add(buildPlanBatchTransshipmentAct(chosenTransshipmentAct));

        updatePlanBatchLinkedActPositionPostStatus(chosenTransshipmentAct);
    }

    public boolean isPlanBatchContained(TransshipmentActDto transshipmentAct) {
        if (transshipmentAct == null) {
            return false;
        }

        return transshipmentAct.getPositions()
                .stream()
                .anyMatch(p -> planBatch.equals(p.getPlanBatch()));
    }

    public InspectionResult validateBeforeTransshipmentActEditing(
            @NonNull TankerloadPositionTransshipmentActDto position) {

        InspectionResult result = InspectionResult.createEmpty();

        TankerloadDto tankerload = position.getTankerloadPosition().getTankerload();
        if (tankerload.getTanker() != null && tankerload.getTanker().isDraft()) {
            result.addError(messagesBundle.getString("needToSelectTankerWithoutDraftAttribute"));
        }

        return result;
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> getActByTankerloadPosition(
            @NonNull TankerloadPositionTransshipmentActDto position) {
        chosenTankerloadPosition = position;

        if (chosenTankerloadPosition.getTransshipmentAct() != null) {
            chosenTransshipmentAct = chosenTankerloadPosition.getTransshipmentAct();

            if (!isPlanBatchContained(chosenTransshipmentAct)) {
                TransshipmentActPositionDto transshipmentActPosition =
                        buildTransshipmentActPosition(position.getTankerloadPosition());

                chosenTransshipmentAct.getPositions().add(transshipmentActPosition);
            }

            return EditableData.of(chosenTransshipmentAct);
        }

        ShipmentConditionDto seaShipmentCondition = shipmentConditions.getByCode(SEA);
        var shipmentActType = transshipmentActTypes.getByActionTypeAndShipmentCondition(
                ActionType.DISPATCH,
                seaShipmentCondition);

        RouteNodeDto transshipmentPoint = null;

        ShipmentConditionDto shipmentCondition = planBatch.getBusinessOperation().getShipmentCondition();
        if (isSeaTransportation()) {
            transshipmentPoint = planBatch.getDeparturePort();
        }

        if (!planBatch.getBusinessOperation().isTransportable() && shipmentCondition.isSea()) {
            transshipmentPoint = planBatch.getDeparturePoint();
        }

        fillChosenTransshipmentAct(shipmentActType,
                seaShipmentCondition,
                transshipmentPoint,
                null,
                position.getTankerloadPosition());

        return EditableData.of(chosenTransshipmentAct);
    }

    public void updateTankerloadPositionAct() {
        if (chosenTankerloadPosition == null || chosenTransshipmentAct == null) {
            return;
        }

        List<TransshipmentActPositionDto> positionsFromSavedAct = chosenTransshipmentAct.getPositions()
                .stream()
                .filter(pos -> Objects.equals(pos.getPlanBatch(), planBatch))
                .toList();

        tankerloadPositionActs.stream()
                .filter(tpa -> positionsFromSavedAct.stream()
                        .anyMatch(t -> Objects.equals(t.getTankerloadPosition(), tpa.getTankerloadPosition())))
                .forEach(this::updateTankerloadPositionAct);

        if (!CollectionUtils.isEmpty(positionsFromSavedAct)) {
            updatePlanBatchLinkedActPositionPostStatus(chosenTransshipmentAct);
        }
    }

    private void updateTankerloadPositionAct(TankerloadPositionTransshipmentActDto tankerloadPositionWrapper) {
        TankerloadPositionDto tankerloadPosition = tankerloadPositionWrapper.getTankerloadPosition();

        boolean presentActivePosition = chosenTransshipmentAct.getPositions()
                .stream()
                .filter(p -> !p.isDeleted())
                .map(TransshipmentActPositionDto::getTankerloadPosition)
                .filter(Objects::nonNull)
                .anyMatch(p -> Objects.equals(p, tankerloadPosition));

        if (planBatch.getCargoType() == CargoType.OIL) {
            var status = presentActivePosition
                    ? TankerloadPositionShipmentStatus.LOADED
                    : TankerloadPositionShipmentStatus.UNSPECIFIED;

            tankerloadPosition.setTankerloadPositionShipmentStatus(status);
        }

        if (presentActivePosition) {
            tankerloadPositionWrapper.setTransshipmentAct(chosenTransshipmentAct);
            tankerloadPositionWrapper.setVolume(getPositionVolume(chosenTransshipmentAct));
        } else {
            tankerloadPositionWrapper.setTransshipmentAct(null);
            tankerloadPositionWrapper.setVolume(getPositionVolume(null));
        }
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> createShipmentAct() {
        var actType = transshipmentActTypes.getByActionTypeAndShipmentCondition(
                ActionType.DISPATCH,
                planBatch.getShipmentCondition());

        RouteNodeDto transshipmentPoint;
        RouteNodeDto destinationPoint = null;

        if (planBatch.getPlanBatchType() == AGENT_OIL) {
            transshipmentPoint = planBatch.getDeparturePoint();
            destinationPoint = planBatch.getDestinationPoint();
        } else {
            transshipmentPoint = planBatch.getDestinationPoint();
        }

        fillChosenTransshipmentAct(actType,
                planBatch.getShipmentCondition(),
                transshipmentPoint,
                destinationPoint,
                null);

        return EditableData.of(chosenTransshipmentAct);
    }

    public void addChosenShipmentAct() {
        if (chosenTransshipmentAct == null) {
            return;
        }

        shipmentActs.add(buildPlanBatchTransshipmentAct(chosenTransshipmentAct));

        updatePlanBatchLinkedActPositionPostStatus(chosenTransshipmentAct);
    }

    public EditableData<TransshipmentActDto, TransshipmentActPositionDto> createAcceptanceToCommissionAct() {
        ShipmentConditionDto shipmentCondition = planBatch.getBusinessOperation().getShipmentCondition();
        RouteNodeDto destinationPoint = null;

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION && shipmentCondition.isPipe()) {
            destinationPoint = planBatch.getDestinationPoint();
        }

        if (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION && shipmentCondition.isSea()) {
            destinationPoint = transportHubService.findTransshipmentUnitFor(planBatch.getDeparturePort(),
                            PIPE,
                            planBatch.getCargoType())
                    .orElse(planBatch.getDeparturePort());
        }

        ShipmentConditionDto transshipmentActShipmentCondition = resolveFirstTransportLegShipmentCondition();
        var acceptanceActToCommissionType = transshipmentActTypes.getByActionTypeAndShipmentCondition(
                ActionType.COMMISSION_ACCEPTANCE,
                transshipmentActShipmentCondition);

        fillChosenTransshipmentAct(acceptanceActToCommissionType,
                transshipmentActShipmentCondition,
                planBatch.getDeparturePoint(),
                destinationPoint,
                null);

        return EditableData.of(chosenTransshipmentAct);
    }

    public void addChosenAcceptanceToCommissionAct() {
        if (chosenTransshipmentAct == null) {
            return;
        }

        acceptanceToCommissionActs.add(buildPlanBatchTransshipmentAct(chosenTransshipmentAct));

        updatePlanBatchLinkedActPositionPostStatus(chosenTransshipmentAct);
    }

    public void updateAcceptanceToCommissionActs() {
        acceptanceToCommissionActs.removeIf(act -> act.transshipmentAct.equals(chosenTransshipmentAct));
        acceptanceToCommissionActs.add(buildPlanBatchTransshipmentAct(chosenTransshipmentAct));

        updatePlanBatchLinkedActPositionPostStatus(chosenTransshipmentAct);
    }

    public BigDecimal getTotalAcceptanceActs() {
        return getTotal(acceptanceActs, PlanBatchTransshipmentActDto::getVolume);
    }

    private void updatePlanBatchLinkedActPositionPostStatus(TransshipmentActDto act) {
        if (act.isApproved()) {
            fillPlanBatchLinkedActPositionPostStatus();
        }
    }

    public BigDecimal getTotalTankerloadPositionActs() {
        List<TankerloadPositionTransshipmentActDto> positionsWithActs = tankerloadPositionActs.stream()
                .filter(t -> isPlanBatchContained(t.getTransshipmentAct()))
                .collect(Collectors.toList());

        return getTotal(positionsWithActs, TankerloadPositionTransshipmentActDto::getVolume);
    }

    public BigDecimal getTotalShipmentActs() {
        return getTotal(shipmentActs, PlanBatchTransshipmentActDto::getVolume);
    }

    public BigDecimal getTotalAcceptanceToCommissionActs() {
        return getTotal(acceptanceToCommissionActs, PlanBatchTransshipmentActDto::getVolume);
    }

    public void onSellerChange() {
        if (isPurchaseContractFieldAvailable()) {
            updatePurchaseContractData();
        }
    }

    public boolean isSellerFieldAvailable() {
        return planBatch != null
                && isPurchaseContractFieldAvailable()
                && planBatch.getProducer() != null
                && planBatch.getProducer().hasRole(Role.THIRD_PARTY);
    }

    public boolean isPurchaseContractDisabled() {
        return planBatch != null
                && (planBatch.getProducer() == null
                    || planBatch.getPlanBatchType() == PURCHASING_BATCH
                            ? planBatchHasLinkedActPositionWithPostStatus
                            : planBatchHasPostStatus);
    }

    public boolean isProducerDisabled() {
        if (planBatch != null
                && !planBatch.getPlanBatchType().isOilProduct()
                && !isExportAgentOil()) {

            return planBatch.isCommissionOilPlanBatch()
                    ? planBatchHasPostStatus
                    : planBatchHasLinkedActPositionWithPostStatus;
        }

        return false;
    }

    public boolean isSellerDisabled() {
        return planBatch != null
                && planBatch.getPlanBatchType() == PURCHASING_BATCH
                        ? planBatchHasLinkedActPositionWithPostStatus
                        : planBatchHasPostStatus;
    }

    public boolean isSalesDataContractDisabled() {
        return planBatch != null
                && ((planBatchHasLinkedActPositionWithPostStatus && !isExportAgentOil())
                    || (planBatch.getPlanBatchType() == AGENT_OIL && planBatch.getProducer() == null)
                    || (planBatch.getPlanBatchType() == AGENT_OIL_PRODUCTS && planBatch.getMarket() == INTERNAL
                        && (planBatch.getConsignee() == null || planBatch.getConsignee().hasRole(SUB_CONSIGNEE)
                            && planBatch.getContractServiceRecipient() == null)));
    }

    public boolean isSalesPlaceDisabled() {
        return planBatch != null
                && ((planBatch.isCommissionOilPlanBatch() && planBatchHasLinkedActPositionWithPostStatus)
                    || planBatch.getProducer() == null
                    || planBatch.getMarket() == null
                    || isShippingDocumentReceived());
    }

    public boolean isSalesPlaceUnavailable(SalesPlaceDto salesPlace) {
        return Objects.equals(unavailableSalesPlace, salesPlace);
    }

    public boolean isConsigneeDisabled() {
        return planBatch != null
                && ((planBatch.getPlanBatchType().isOilProduct()
                        || planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION)
                    && planBatchHasLinkedActPositionWithPostStatus);
    }

    private boolean isExportAgentOil() {
        return planBatch.getMarket() == EXPORT && planBatch.getPlanBatchType() == AGENT_OIL;
    }

    public boolean isPurchaseContractFieldAvailable() {
        return planBatch != null
                && (planBatch.isCommissionOilPlanBatch() || planBatch.getPlanBatchType() == PURCHASING_BATCH);
    }

    public boolean isSalesContractFieldAvailable() {
        return planBatch != null
                && (planBatch.isCommissionOilPlanBatch()
                || planBatch.getPlanBatchType() == AGENT_OIL
                || planBatch.getPlanBatchType() == AGENT_OIL_PRODUCTS);
    }

    public boolean isTransportationInfoAvailable() {
        return planBatch != null
                && planBatch.getPlanBatchType() != PURCHASING_BATCH
                && (planBatch.getId() != null || !planBatch.getBusinessOperation().isTransportable());
    }

    public boolean isOutsideTransportation() {
        return isTransportationInfoAvailable() && !planBatch.getBusinessOperation().isTransportable();
    }

    public boolean isSeaTransportation() {
        BusinessOperationDto businessOperation = planBatch.getBusinessOperation();
        return businessOperation.isTransportable() && businessOperation.getShipmentCondition().isSea();
    }

    public String getPaymentOrderStatus() {
        if (shippingDocument == null) {
            return null;
        }

        PaymentOrderStatus paymentOrderStatus = shippingDocument.getPaymentOrderStatus();

        return paymentOrderStatus == null
                ? null
                : getEnumDescriptionFromBundle(enumsBundle, paymentOrderStatus);
    }

    private void fillSearchBySupplyDirection() {
        SalesPlaceDto salesPlace = planBatch.getSalesPlace();

        if (salesPlace == null || !planBatch.isCommissionOilPlanBatch()) {
            searchBySupplyDirection = false;
            return;
        }

        searchBySupplyDirection = salesPlaceService.isPresentInSalesPlacesSupplyDirections(salesPlace.getId());
    }

    public String getTankerloadInfoDisplay(TankerloadDto tankerload) {
        if (tankerload == null) {
            return "";
        }

        TankerNameDto tankerName =
                getTankerNameDto(tankerload.getTanker(), tankerload.resolveTankerloadDateToTankerName());

        return Stream.of(tankerload.getLoadingOrderPosition(),
                        DateUtils.getDateInterval(tankerload.getShippingDateSince(), tankerload.getShippingDateTill()),
                        tankerName.getEnglishName())
                .filter(s -> !StringUtils.isBlank(s))
                .collect(Collectors.joining(", "));
    }

    public String getMtrCodeForSalesContractData() {
        PlanBatchType planBatchType = planBatch.getPlanBatchType();

        if (planBatchType == AGENT_OIL) {
            return KsssCodeConstants.MaterialTechnicalResources.AGENT_FEE_OIL_TRANSPORT;
        } else if (planBatchType == AGENT_OIL_PRODUCTS) {
            return KsssCodeConstants.MaterialTechnicalResources.AGENT_FEE_OIL_PRODUCTS_TRANSPORT;
        }

        return null;
    }

    public String getRowStyleClass(TankerloadPositionDto position) {
        if (position.isDeleted()) {
            return "deleted";
        }

        return position.isInitial()
                ? "initial-row"
                : "";
    }

    public boolean isRenderedExportScheduleFields() {
        return planBatch != null
                && planBatch.getBusinessOperation().isTransportable()
                && planBatch.getCargoType() == OIL
                && planBatch.getMarket() == EXPORT;
    }

    public void onVolumeTonChange() {
        updateNetVolumeInTankerloadPositions();
    }

    private void updateNetVolumeInTankerloadPositions() {
        val activeTankerloadPositions = planBatchTankerloadPositions.stream()
                .filter(wrapped -> !wrapped.getTankerloadPosition().isDeleted())
                .collect(Collectors.toList());

        int activeTankerloadPositionsQuantity = activeTankerloadPositions.size();

        if (activeTankerloadPositionsQuantity == 1 && activeTankerloadPositions.get(0).isCanBeEdited()) {
            activeTankerloadPositions.get(0).getTankerloadPosition().setNetVolume(volumeTon);
        } else if (activeTankerloadPositionsQuantity >= 1) {
            ToastAssistant.showInfo(messagesBundle.getString("needCheckMassNetToBeShippedOnTanker"));
        }
    }

    public CounterpartyDto getCcdRecipient() {
        if (planBatch.isCommissionOilPlanBatch()) {
            return planBatch.getCustomer();
        }

        if (planBatch.getCargoType() == OIL_PRODUCT) {
            return planBatch.getConsignee();
        }

        return null;
    }

    public String getCcdSalesContractNumber() {
        if (planBatch.isCommissionOilPlanBatch()) {
            val salesContract = planBatch.getSalesContract();
            val parentContractNumber = extractField(salesContract, ContractDto::getParentContractNumber);

            return !StringUtils.isBlank(parentContractNumber)
                    ? parentContractNumber
                    : extractField(salesContract, ContractDto::getFullNumber);
        }

        return null;
    }

    public String getCcdPurchaseContractNumber() {
        if (planBatch.isCommissionOilPlanBatch()) {
            val purchaseContract = planBatch.getPurchaseContract();
            val parentContractNumber = extractField(purchaseContract, ContractDto::getParentContractNumber);

            return !StringUtils.isBlank(parentContractNumber)
                    ? parentContractNumber
                    : extractField(purchaseContract, ContractDto::getFullNumber);
        }

        return null;
    }

    public CounterpartyDto getCcdProducer() {
        if (planBatch.isCommissionOilPlanBatch() || planBatch.getCargoType() == OIL_PRODUCT) {
            return planBatch.getProducer();
        }

        return null;
    }

    public boolean isCcdDisabled() {
        if (planBatch.isCommissionOilPlanBatch()) {
            return planBatch.getSalesContract() == null && planBatch.getPurchaseContract() == null;
        }

        if (planBatch.getCargoType() == OIL_PRODUCT) {
            return planBatch.getMarket() == EXPORT
                    && planBatch.getProducer() == null
                    && planBatch.getConsignee() == null;
        }

        return false;
    }

    public CargoFlowRestriction buildCargoFlowRestriction() {
        if (planBatch == null) {
            return null;
        }

        return CargoFlowRestriction.builder()
                .username(currentUser.getUsername())
                .businessOperationId(planBatch.getBusinessOperation().getId())
                .cargoType(planBatch.getCargoType())
                .market(planBatch.getMarket())
                .build();
    }

    @Getter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class OrderServicePaymentDto implements Serializable {
        Integer paymentAssignmentOrderNumber;
        String serviceProviderName;
        String serviceName;
        BigDecimal quantityIn;
        BigDecimal quantityOut;
        BigDecimal serviceCostForOneTon;
        BigDecimal tariffRate;
        BigDecimal paymentSum;
        BigDecimal taxSum;
        BigDecimal taxRate;
        BigDecimal totalSum;
        @Builder.Default
        String currency = "";
        int providerSerialNumber;
        int serviceSerialNumber;
        boolean relatedServicePayment;
    }

    @Getter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class ServicePaymentTotalSumDto implements Serializable {
        BigDecimal serviceCostForOneTonTotal;
        BigDecimal paymentSumTotal;
        BigDecimal taxSumTotal;
        BigDecimal totalSumTotal;
        String currency;
    }

    @Getter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class PlanBatchTransshipmentActDto implements Serializable {
        TransshipmentActDto transshipmentAct;
        Operation operation;
        String number;
        LocalDate date;
        String operationPointName;
        BigDecimal volume;
    }

    @Getter
    @Setter
    @Builder
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class TankerloadPositionTransshipmentActDto implements Serializable {
        TankerloadPositionDto tankerloadPosition;
        TransshipmentActDto transshipmentAct;
        BigDecimal volume;
    }

    @Value
    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class RelatedPlanBatchWithQuantity implements Serializable {
        UUID id;
        PlanBatchDto planBatch;
        RelationType relationType;

        public boolean isRemovable() {
            return relationType == RelationType.CHILD;
        }

        public BigDecimal getQuantity() {
            if (planBatch.getPlanBatchType() == AGENT_OIL
                    && planBatch.getShippingDocument() != null
                    && planBatch.getShippingDocument().getQuantityOut() != null) {

                return planBatch.getShippingDocument().getQuantityOut();
            }

            return AmountUtils.getVolumeByUomKsssCode(planBatch.getAmount(), TON);
        }
    }

    public enum RelationType {
        PARENT,
        CHILD
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    private enum PlanBatchEditorTab {
        EMPTY_VALIDATOR {
            @Override
            int resolveTabIndex(final PlanBatchDto planBatch) {
                return -1;
            }
        },
        GENERAL_INFO_TAB {
            @Override
            int resolveTabIndex(final PlanBatchDto planBatch) {
                return 0;
            }
        };

        abstract int resolveTabIndex(final PlanBatchDto planBatch);

        static PlanBatchEditorTab getByTabIndex(final PlanBatchDto planBatch, int tabIndex) {
            return Arrays.stream(PlanBatchEditorTab.values())
                    .filter(tab -> tab.resolveTabIndex(planBatch) == tabIndex)
                    .findAny()
                    .orElse(EMPTY_VALIDATOR);
        }
    }

    private interface RequiredFieldsValidator {
        void validate();
    }

    private class EmptyRequiredFieldValidator implements RequiredFieldsValidator {

        @Override
        public void validate() {
            // default implementation instead of throwing exception
        }
    }

    private class PlanBatchGeneralInfoRequiredFieldValidator implements RequiredFieldsValidator {

        @Override
        public void validate() {
            validateField(!isValidProducer(), getRequiredFieldMessageSupplier("producer"));

            validateField(!isValidPurchaseContract(), getRequiredFieldMessageSupplier("purchaseContract"));

            validateField(!isValidSalesContract(), getRequiredFieldMessageSupplier("salesAgencyContract"));

            validateField(!isValidSalesPlace(), getRequiredFieldMessageSupplier("salesPlace"));

            validateField(!(isValidOilType() && isValidMtr()), getRequiredFieldMessageSupplier("cargo"));

            validateField(!isValidVolumeTon(),
                    getRequiredFieldMessageSupplier(() -> applicationBundle.getString("massNet") + ", "
                            + applicationBundle.getString("tonnShort")));

            validateField(!isValidCargoFlow(), getRequiredFieldMessageSupplier("cargoFlow"));

            validateField(!isValidDeparturePoint(), getRequiredFieldMessageSupplier("departurePoint"));

            validateField(!isValidDeparturePort(), getRequiredFieldMessageSupplier("departurePort"));

            validateField(!isValidCountry(), getRequiredFieldMessageSupplier("country"));

            validateField(!isValidConsignor(), getRequiredFieldMessageSupplier("consignor"));

            validateField(!isValidSubConsignee(), getRequiredFieldMessageSupplier("consignee"));

            validateField(!isValidConsignee(),
                    getRequiredFieldMessageSupplier(() -> planBatch.getPlanBatchType().isOilProduct()
                            && planBatch.getMarket() == INTERNAL
                                ? applicationBundle.getString("consignee")
                                : "\"" + applicationBundle.getString("forLowerCase") + "\""));

            validateField(!isValidExporter(), getRequiredFieldMessageSupplier("exporter"));

            validateField(!isValidTransportationContract(), getRequiredFieldMessageSupplier("transportationContract"));

            validateField(!isValidTransportationTariffPayer(),
                    getRequiredFieldMessageSupplier("transportationTariffPayer"));

            validateField(!isValidScheduleOwner(), getRequiredFieldMessageSupplier("scheduleOwner"));

            validateField(!isValidContractServiceRecipient(),
                    getRequiredFieldMessageSupplier("contractServiceRecipient"));

            validateField(isPresentEmptyTankerloadInTankerloadsTable(),
                    () -> messagesBundle.getString("needToFillTankerloadFieldInTankerloadsTable"));

            validateField(isPresentEmptyPlannedNetLoadingMassInTankerloadsTable(),
                    () -> messagesBundle.getString("needToFillPlannedNetLoadingMassInTankerloadsTable"));

            validateField(!isValidMissCcdNote(), getRequiredFieldMessageSupplier("missCustomCargoDeclarationNote"));
        }

        private void validateField(boolean invalid, @NonNull Supplier<String> messageSupplier) {
            if (invalid) {
                ToastAssistant.showError(messageSupplier.get());
                Faces.validationFailed();
            }
        }

        private Supplier<String> getRequiredFieldMessageSupplier(@NonNull String fieldKey) {
            return () -> formatRequiredFieldMessage(applicationBundle.getString(fieldKey));
        }

        private Supplier<String> getRequiredFieldMessageSupplier(@NonNull Supplier<String> fieldNameSupplier) {
            return () -> formatRequiredFieldMessage(fieldNameSupplier.get());
        }

        private String formatRequiredFieldMessage(@NonNull String fieldName) {
            return MessageFormat.format(messagesBundle.getString("needToFillField"), fieldName);
        }

        private boolean isValidProducer() {
            if (!planBatch.getPlanBatchType().isOilProduct()) {
                return planBatch.getProducer() != null;
            }

            return true;
        }

        private boolean isValidPurchaseContract() {
            if (isComplete() && isPurchaseContractFieldAvailable()) {
                return purchaseContractData != null;
            }

            return true;
        }

        private boolean isValidSalesContract() {
            if (isComplete() && isSalesContractFieldAvailable()) {
                return salesContractData != null;
            }

            return true;
        }

        private boolean isValidSalesPlace() {
            if (isComplete() && !isSalesPlaceDisabled()) {
                return !StringUtils.isBlank(getValueFromRequestParameterMapByComponentId(
                        "planBatchEditorForm:planBatchEditor:planBatchTabs:salesPlace:selectId"));
            }

            return true;
        }

        private boolean isValidOilType() {
            if (isComplete() && planBatch.getCargoType() == OIL) {
                return !StringUtils.isBlank(getValueFromRequestParameterMapByComponentId(
                        "planBatchEditorForm:planBatchEditor:planBatchTabs:oilTypeSelectOneMenu:selectId"));
            }

            return true;
        }

        private boolean isValidMtr() {
            if (planBatch.getCargoType() != OIL && availableMtrNodes.isMtrAvailable(planBatch.getMaterial())) {
                return !StringUtils.isBlank(getValueFromRequestParameterMapByComponentId(
                        "planBatchEditorForm:planBatchEditor:planBatchTabs:mtrSelectOneMenu:selectId"));
            }

            return true;
        }

        private boolean isValidVolumeTon() {
            return !StringUtils.isBlank(getValueFromRequestParameterMapByComponentId(
                    "planBatchEditorForm:planBatchEditor:planBatchTabs:volumeTon:input"));
        }

        private boolean isValidCargoFlow() {
            if (isComplete()) {
                return planBatch.getCargoFlow() != null;
            }

            return true;
        }

        private boolean isValidDeparturePoint() {
            if (isComplete() && planBatch.getPlanBatchType() != PURCHASING_BATCH) {
                return planBatch.getDeparturePoint() != null;
            }

            return true;
        }

        private boolean isValidDeparturePort() {
            if (isSeaTransportation()) {
                return planBatch.getDeparturePort() != null;
            }

            return true;
        }

        private boolean isValidCountry() {
            if (isComplete() && planBatch.isCommissionOilPlanBatch()) {
                return planBatch.getDestinationCountry() != null;
            }

            return true;
        }

        private boolean isValidConsignor() {
            return planBatch.getConsignor() != null;
        }

        private boolean isValidSubConsignee() {
            if (isComplete()
                    && (planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION
                    || planBatch.getPlanBatchType() == AGENT_OIL
                    || (planBatch.getPlanBatchType().isOilProduct() && planBatch.getMarket() == EXPORT))) {
                return planBatch.getSubConsignee() != null;
            }

            return true;
        }

        private boolean isValidConsignee() {
            if (isComplete() && planBatch.getBusinessOperation().isTransportable() && planBatch.getMarket() != null) {
                return planBatch.getConsignee() != null;
            }

            return true;
        }

        private boolean isValidExporter() {
            if ((planBatch.getCargoType() == OIL_PRODUCT && planBatch.getMarket() == EXPORT)
                    || planBatch.getPlanBatchType() == COMMISSION_OIL_WITH_TRANSPORTATION) {
                return planBatch.getExporter() != null;
            }

            return true;
        }

        private boolean isValidTransportationContract() {
            if (planBatch.getBusinessOperation().isTransportable()) {
                return planBatch.getTransportationContract() != null;
            }

            return true;
        }

        private boolean isValidTransportationTariffPayer() {
            if (planBatch.getBusinessOperation().isTransportable()) {
                return planBatch.getTransportationTariffPayer() != null;
            }

            return true;
        }

        private boolean isValidScheduleOwner() {
            if (planBatch.getCargoType() == OIL
                    && planBatch.getMarket() == EXPORT
                    && planBatch.getBusinessOperation().isTransportable()) {
                return planBatch.getScheduleOwner() != null;
            }

            return true;
        }

        private boolean isValidContractServiceRecipient() {
            if (isComplete() && isRenderedContractServiceRecipient()) {
                return planBatch.getContractServiceRecipient() != null;
            }

            return true;
        }

        private boolean isPresentEmptyTankerloadInTankerloadsTable() {
            String template =
                    "planBatchEditorForm:planBatchEditor:planBatchTabs:tankerloadPositionsTable:%s:tankerload:selectId";
            return isPresentEmptyValueInTankerloadsTable(template);
        }

        private boolean isPresentEmptyPlannedNetLoadingMassInTankerloadsTable() {
            String template =
                    "planBatchEditorForm:planBatchEditor:planBatchTabs:tankerloadPositionsTable:%s:netVolume:input";
            return isPresentEmptyValueInTankerloadsTable(template);
        }

        private boolean isPresentEmptyValueInTankerloadsTable(String template) {
            if (CollectionUtils.isEmpty(planBatchTankerloadPositions)) {
                return false;
            }

            return IntStream.range(0, planBatchTankerloadPositions.size())
                    .filter(i -> planBatchTankerloadPositions.get(i).isCanBeEdited())
                    .mapToObj(i -> getValueFromRequestParameterMapByComponentId(String.format(template, i)))
                    .anyMatch(StringUtils::isBlank);
        }

        private boolean isValidMissCcdNote() {
            if (isComplete()
                    && planBatch.getMarket() == EXPORT
                    && planBatch.getPlanBatchType() != AGENT_OIL
                    && planBatch.getBusinessOperation().isTransportable()
                    && planBatch.getTemporaryCustomCargoDeclaration() == null) {

                String template = "planBatchEditorForm:planBatchEditor:planBatchTabs:missCcdNote:input";
                return !StringUtils.isBlank(getValueFromRequestParameterMapByComponentId(template));
            }

            return true;
        }

        private String getValueFromRequestParameterMapByComponentId(@NonNull String componentId) {
            return FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestParameterMap()
                    .get(componentId);
        }
    }
}
