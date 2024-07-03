package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.downloadreports.transportationorderplacements.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentsService;
import com.icicall.lukoil.superproject.application.transportationorders.MultipleTransportationOrderHasSameMonthRequestNumberQuery;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementService;
import com.icicall.lukoil.superproject.common.externalencoding.ExternalDescriptionsMatchingHelper;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.utils.AuthoritiesUtils;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.OrderPlacementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.orderplacements.PlanBatchOrderPlacementGroupRow;
import com.icicall.lukoil.superproject.web.externalencodingdictionaries.TransportationOrderHelper;
import com.icicall.lukoil.superproject.web.planbatches.PlanBatchesManager;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementHolder;
import com.icicall.lukoil.superproject.web.transportationorders.orderplacements.TransportationOrderPlacementProcessor;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderMultiplePlacementPopup implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderPlacementService orderPlacementService;
    final TransportationOrderPlacementQuery orderPlacementQuery;
    final MultipleTransportationOrderHasSameMonthRequestNumberQuery transportationOrderHasSameMonthRequestNumberQuery;
    final TransportationOrderPlacementExcelExporter orderPlacementExporter;
    final TransportationOrderPlacementProcessor placementProcessor;
    final ResourceBundle transportationOrderPlacementBundle;
    final ResourceBundle messagesBundle;
    final ConsigneeNamingHelper consigneeNamingHelper;
    final TransportationOrderHelper transportationOrderHelper;
    final ExternalEncodingDictionaryService externalEncodingDictionaryService;
    final ResponsiblePersonsService responsiblePersonsService;
    final AuthorityDocumentsService authorityDocumentsService;
    User currentUser;

    @Getter
    @Setter
    CargoType cargoType;

    @Getter
    @Setter
    YearMonth shippingPeriod;

    @Getter
    @Setter
    ResponsiblePersonDto selectedSignatory;

    @Getter
    @Setter
    AuthorityDocumentDto selectedAuthorityDocument;

    @Getter
    TransportationOrderOperationType operationType;

    @Getter
    List<PlanBatchOrderPlacementDto> items = new ArrayList<>();

    @Getter
    List<AuthorityDocumentDto> availableAuthorityDocuments = new ArrayList<>();

    @Getter
    List<ResponsiblePersonDto> availableSignatories = new ArrayList<>();

    List<AuthorityDocumentDto> authorityDocuments = new ArrayList<>();

    TransportationOrderPlacementHolder orderPlacementHolder;
    @Getter
    ResponsiblePersonDto executive;

    public boolean prepare(PlanBatchesManager.Filters filters,
                           TransportationOrderDto order,
                           Integer planBatchId) {
        if (order == null) {
            prepareToCreate(filters);
        } else {
            prepareToCorrect(filters);
        }

        checkSelectedItemFromGeneralTable(planBatchId);
        updateAuthorities();

        return true;
    }

    private void fillExecutive() {
        executive = responsiblePersonsService.findByLogin(currentUser.getUsername())
                .filter(this::isExecutiveValid)
                .orElse(null);
    }

    private boolean isExecutiveValid(ResponsiblePersonDto executive) {
        return transportationOrderHelper.isAllExecutiveDataFilled(executive);
    }

    public boolean prepareToCreate(PlanBatchesManager.Filters filters) {
        this.operationType = TransportationOrderOperationType.CREATION;

        prepareFilters(filters);
        prepareItems();

        findInitialAuthorities();
        fillExecutive();

        return true;
    }

    public boolean prepareToCorrect(PlanBatchesManager.Filters filters) {
        this.operationType = TransportationOrderOperationType.CORRECTION;

        prepareFilters(filters);
        prepareItems();

        findInitialAuthorities();
        fillExecutive();

        return true;
    }

    public boolean transportationOrderButtonsDisabled() {
        return selectedSignatory == null || selectedAuthorityDocument == null || executive == null;
    }

    private void prepareItems() {
        Predicate<PlanBatchOrderPlacementDto> modifyDeterminerFilter =
                operationType == TransportationOrderOperationType.CORRECTION
                        ? PlanBatchOrderPlacementDto::isModified
                        : planBatch -> true;

        var planBatches = orderPlacementQuery.perform(toSearchCriteria())
                .stream()
                .filter(modifyDeterminerFilter)
                .sorted(Comparator.comparing(PlanBatchOrderPlacementDto::getId, Comparator.naturalOrder()))
                .collect(Collectors.toList());

        planBatches.stream()
                .collect(Collectors.groupingBy(PlanBatchOrderPlacementDto::getGroupKey))
                .forEach((key, value) -> value.forEach(planBatch -> planBatch.setGroupKey(key)));

        items.clear();
        items.addAll(planBatches);
    }

    private AuthorityDocumentDto getAuthorityDocumentFromSelectedPlanBatches() {
        Set<AuthorityDocumentDto> existingAuthorityDocuments = getSelectedPlanBatches()
                .stream()
                .map(PlanBatchOrderPlacementDto::getAuthorityDocument)
                .filter(a -> a.getId() != null)
                .collect(Collectors.toSet());

        if (existingAuthorityDocuments.size() == 1) {
            return existingAuthorityDocuments.iterator()
                    .next();
        }

        return null;
    }

    private void updateAuthorities() {
        if (getSelectedPlanBatches().size() > 0) {
            fillSignatories();

        } else {
            selectedSignatory = null;
            selectedAuthorityDocument = null;
        }
    }

    /**
     * Данный метод необходим для формирования "кэша", в рамках которого мы предварительно достаем данные подписантов
     * транспортных заказов и данные доверенностей.
     */
    private void findInitialAuthorities() {
        //очищаем все старые данные подписанта
        selectedSignatory = null;

        val signatoriesSearchCriteria = ResponsiblePersonsSearchCriteria.builder()
                .printedFormAuthorities(List.of(PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY))
                .build();

        //ищем подписантов
        availableSignatories = responsiblePersonsService.getAll(signatoriesSearchCriteria);

        //очищаем все старые данные доверенностей
        selectedAuthorityDocument = null;
        availableAuthorityDocuments.clear();

        Set<UUID> signatoriesIds = availableSignatories.stream()
                .map(ResponsiblePersonDto::getId)
                .collect(Collectors.toSet());

        val searchCriteria = AuthorityDocumentSearchCriteria.builder()
                .printedFormAuthority(PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY)
                .date(LocalDate.now())
                .responsiblePersonsIds(signatoriesIds)
                .counterpartyRole(Role.NPZ)
                .documentType(DocumentType.POWER_OF_ATTORNEY)
                .build();

        //ищем доверенности (предварительно)
        authorityDocuments = authorityDocumentsService.getAll(searchCriteria);
    }

    private void fillSignatories() {
        //в случае, если подписант не выбран или уже не является актуальным, ищем его в пп
        if (selectedSignatory == null || !availableSignatories.contains(selectedSignatory)) {
            var pbAuthorityDocument = getAuthorityDocumentFromSelectedPlanBatches();

            if (pbAuthorityDocument != null) {
                var pbSignatory = extractField(pbAuthorityDocument.getAuthority(), AuthorityDto::getResponsiblePerson);

                //если в пп был найден подписант и он все еще актуален, подставляем его, если нет - null
                selectedSignatory = availableSignatories.contains(pbSignatory)
                        ? pbSignatory
                        : null;

                if (selectedSignatory != null) {
                    setSelectedAuthorityDocument(pbAuthorityDocument);
                }
            }
        }

        //если не получилось найти подписанта ранее, ищем его в найденном списке
        if (selectedSignatory == null) {
            selectedSignatory = AuthoritiesUtils.chooseAppropriatePerson(availableSignatories,
                    PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY);
        }

        if (selectedSignatory != null) {
            fillPowerOfAttorneys();
        }
    }

    public void onSignatoryChange() {
        if (selectedSignatory != null) {
            // если получилось выбрать подписанта, сразу ищем его доверенности
            fillPowerOfAttorneys();
        } else {
            selectedAuthorityDocument = null;
        }
    }

    private void fillPowerOfAttorneys() {
        availableAuthorityDocuments.clear();

        //формируем список производителей из выбранных пп
        Set<CounterpartyDto> counterparties = getSelectedPlanBatches()
                .stream()
                .map(PlanBatchOrderPlacementDto::getProducer)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        //формируем список доступных в попапе доверенностей, которые зависят от списка производителей
        // и выбранного подписанта
        availableAuthorityDocuments = authorityDocuments.stream()
                .filter(a -> new HashSet<>(a.getCounterparties()).containsAll(counterparties)
                        && selectedSignatory.equals(extractField(a.getAuthority(), AuthorityDto::getResponsiblePerson)))
                .collect(Collectors.toList());

        //достаем доверенность из пп, если она еще не выбрана, либо если выбранная уже не актуальна
        if ((selectedAuthorityDocument == null || !availableAuthorityDocuments.contains(selectedAuthorityDocument))) {
            AuthorityDocumentDto planBatchAuthorityDocument = getAuthorityDocumentFromSelectedPlanBatches();

            //если в пп была найдена доверенность и она все еще актуальна, подставляем ее, если нет - null
            selectedAuthorityDocument = planBatchAuthorityDocument != null
                    && availableAuthorityDocuments.contains(planBatchAuthorityDocument)
                        ? planBatchAuthorityDocument
                        : null;
        }

        //если не получилось найти доверенность ранее, ищем ее в найденном списке
        if (selectedAuthorityDocument == null) {
            selectedAuthorityDocument =
                    AuthoritiesUtils.chooseAppropriateAuthorityDocument(availableAuthorityDocuments);
        }
    }

    private void checkSelectedItemFromGeneralTable(Integer planBatchId) {
        items.stream()
                .filter(item -> item.getId().equals(planBatchId))
                .findFirst()
                .ifPresent(item -> {
                    item.setSelected(true);
                    onGroupItemSelected(item.getGroupKey());
                });
    }

    public void update() {
        prepareItems();
    }

    public void placeOrders() {
        String validationMessage = getValidationMessage();
        if (validationMessage != null) {
            ToastAssistant.showError(validationMessage);
            processOncompleteToRemoveDisabledButtonAttribute();

            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());
        setAuthorityDocumentToPlanBatches(planBatches);

        var placementConfig = getPlacementConfig(operationType);

        var placedOrders = orderPlacementService.placeOrders(planBatches, placementConfig);

        val matches = getTransportationOrdersDescriptions(planBatches);

        transportationOrderHelper.displayMatchesWarningMessages(matches, planBatches);

        orderPlacementHolder = placementProcessor.prepareToDownloadTransportationOrders(
                placedOrders,
                placementConfig,
                consigneeNamingHelper,
                new ExternalDescriptionsMatchingHelper(matches));

        clickHiddenDownloadButton();

        closePopup();
    }

    private void setAuthorityDocumentToPlanBatches(List<PlanBatchDto> planBatches) {
        planBatches.forEach(p -> {
            if (p.getTransportationOrderAuthorityDocument() == null
                    || !p.getTransportationOrderAuthorityDocument().equals(selectedAuthorityDocument)) {
                p.setTransportationOrderAuthorityDocument(selectedAuthorityDocument);
            }
        });
    }

    private void processOncompleteToRemoveDisabledButtonAttribute() {
        String disabledBlock = "document.getElementById("
                + "'transportationOrderMultiplePlacementPopup"
                + ":transportationOrderMultiplePlacementPopupForm"
                + ":unloadTransportationOrders').attr('disabled', 'false')";
        Ajax.oncomplete(disabledBlock);
    }

    private Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>>
            getTransportationOrdersDescriptions(List<PlanBatchDto> planBatches) {

        Map<String, List<ExternalEncodingDictionaryDto>> materials = new HashMap<>();

        Map<ExternalEncodingDictionaryDocumentType,
                Map<String, List<ExternalEncodingDictionaryDto>>> result = new HashMap<>();

        if (!planBatches.isEmpty() && planBatches.get(0).getCargoType() == CargoType.OIL_PRODUCT) {
            materials = getDescriptions(planBatches, ExternalEncodingDictionaryDocumentType.PRODUCT);
            result.put(ExternalEncodingDictionaryDocumentType.PRODUCT, materials);
        }

        val consignee = getDescriptions(
                planBatches, ExternalEncodingDictionaryDocumentType.COUNTERPARTY);

        result.put(ExternalEncodingDictionaryDocumentType.COUNTERPARTY, consignee);

        val routeNodes = getDescriptions(
                planBatches, ExternalEncodingDictionaryDocumentType.ROUTE_NODE);

        result.put(ExternalEncodingDictionaryDocumentType.ROUTE_NODE, routeNodes);

        return result;
    }

    private Map<String, List<ExternalEncodingDictionaryDto>> getDescriptions(
            List<PlanBatchDto> planBatches, ExternalEncodingDictionaryDocumentType type) {
        ExternalEncodingDictionarySearchCriteria searchCriteria =
                transportationOrderHelper.getSearchCriteria(planBatches, type);

        if (searchCriteria == null) {
            return Collections.emptyMap();
        }

        return externalEncodingDictionaryService.getGroupedByDictionaryCodes(searchCriteria);
    }

    public void unloadMultipleTransportationOrdersAsDraft() {
        String validationMessage = getValidationMessage();
        if (validationMessage != null) {
            ToastAssistant.showError(validationMessage);
            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());
        setAuthorityDocumentToPlanBatches(planBatches);

        var placementConfig = getPlacementConfig(operationType);

        var draftOrders = planBatches.stream()
                .map(planBatch -> orderPlacementService.buildDraftTransportationOrder(
                        planBatch, getLastOrderFromSelectedPlanBatches(planBatch.getId()), placementConfig))
                .collect(Collectors.toList());

        val matches = getTransportationOrdersDescriptions(planBatches);

        transportationOrderHelper.displayMatchesWarningMessages(matches, planBatches);

        orderPlacementHolder = placementProcessor.prepareToDownloadTransportationOrders(
                draftOrders,
                placementConfig,
                consigneeNamingHelper,
                true,
                new ExternalDescriptionsMatchingHelper(matches));

        clickHiddenDownloadButton();
    }

    private String getValidationMessage() {
        List<PlanBatchOrderPlacementDto> selectedPlanBatches = getSelectedPlanBatches();
        if (CollectionUtils.isEmpty(selectedPlanBatches)) {
            return messagesBundle.getString("needChooseAtLeastOnePlanBatch");
        }

        if (isPresentInconsistentField(selectedPlanBatches)) {
            return messagesBundle.getString("selectedPlanBatchesAreInDifferentGroups");
        }

        if (operationType == TransportationOrderOperationType.CORRECTION) {
            var differentMonthlyRequestNumbers = selectedPlanBatches.stream()
                    .limit(1)
                    .map(PlanBatchOrderPlacementDto::getLastUnloadedOrder)
                    .noneMatch(lastOrder -> transportationOrderHasSameMonthRequestNumberQuery.perform(
                            lastOrder.getOutgoingNumber(), lastOrder.getNumber()));

            if (differentMonthlyRequestNumbers) {
                return messagesBundle.getString("allPlanBatchesFromFirstMultipleOrderMustHaveSameMonthRequestNumber");
            }
        }

        return null;
    }

    private boolean isPresentInconsistentField(List<PlanBatchOrderPlacementDto> planBatches) {
        return planBatches.stream()
                .map(PlanBatchOrderPlacementDto::getGroupKey)
                .distinct()
                .count() > 1;
    }

    private PlanBatchSearchCriteria buildSearchCriteria() {
        var ids = getSelectedPlanBatches()
                .stream()
                .map(PlanBatchOrderPlacementDto::getId)
                .collect(Collectors.toList());

        return PlanBatchSearchCriteria
                .builder()
                .ids(ids)
                .username(currentUser.getUsername())
                .build();
    }

    private void clickHiddenDownloadButton() {
        if (!FacesContext.getCurrentInstance().isValidationFailed()) {
            String clickDownloadButtonScript = "document.getElementById("
                    + "'transportationOrderMultiplePlacementPopup"
                    + ":transportationOrderMultiplePlacementPopupForm"
                    + ":hiddenDownloadMultiplePlacementOrder').click()";
            Ajax.oncomplete(clickDownloadButtonScript);

            Ajax.oncomplete("updatePlanBatches()");
        }
    }

    public void downloadTransportationOrderPlacement() throws IOException {
        orderPlacementExporter.downloadReport(orderPlacementHolder);
    }

    private TransportationOrderDto getLastOrderFromSelectedPlanBatches(Integer planBatchId) {
        return getSelectedPlanBatches()
                .stream()
                .filter(selectedItem -> selectedItem.getId().equals(planBatchId))
                .map(PlanBatchOrderPlacementDto::getLastUnloadedOrder)
                .filter(Objects::nonNull)
                .findAny()
                .orElse(null);
    }

    private void prepareFilters(PlanBatchesManager.Filters filters) {
        this.currentUser = filters.getCurrentUser();
        this.cargoType = filters.getCargoTypes().get(0);
        this.shippingPeriod = filters.getShippingPeriod();
    }

    public List<PlanBatchOrderPlacementDto> getSelectedPlanBatches() {
        return items.stream()
                .filter(PlanBatchOrderPlacementDto::isSelected)
                .collect(Collectors.toList());
    }

    private void closePopup() {
        Ajax.oncomplete(
                "M.Modal.getInstance(document.getElementById('transportationOrderMultiplePlacementPopup')).close();"
        );
    }

    public String getTitleBundle() {
        return operationType == TransportationOrderOperationType.CREATION
                ? "selectTransportationOrdersToCreateOrders"
                : "selectTransportationOrdersToCorrectOrders";
    }

    private TransportationOrderPlacementConfig getPlacementConfig(TransportationOrderOperationType operationType) {
        return placementProcessor.getPlacementConfig(
                executive,
                TransportationOrderType.MULTIPLE,
                operationType,
                transportationOrderPlacementBundle);
    }

    private OrderPlacementSearchCriteria toSearchCriteria() {
        return OrderPlacementSearchCriteria.builder()
                .username(currentUser.getUsername())
                .shippingPeriod(shippingPeriod)
                .operationType(operationType)
                .build();
    }

    public String getOutgoingNumberDescription(PlanBatchOrderPlacementDto planBatchOrderPlacement) {
        TransportationOrderDto lastUnloadedOrder = planBatchOrderPlacement.getLastUnloadedOrder();
        if (lastUnloadedOrder == null || lastUnloadedOrder.getOutgoingNumber() == null) {
            return null;
        }

        return String.format("%s-%s-%s",
                transportationOrderPlacementBundle.getString("oilProductOutgoingNumber"),
                DateUtils.getDateFormatter(DateUtils.DatePattern.MM).format(lastUnloadedOrder.getShippingPeriod()),
                lastUnloadedOrder.getOutgoingNumber());
    }

    public boolean isConfirmationPopupDisabled() {
        if (operationType == TransportationOrderOperationType.CORRECTION) {
            return true;
        }

        List<PlanBatchOrderPlacementDto> selectedPlanBatches = getSelectedPlanBatches();

        return selectedPlanBatches.isEmpty()
                || isPresentInconsistentField(selectedPlanBatches)
                || selectedPlanBatches.stream()
                .map(PlanBatchOrderPlacementDto::getGroupKey)
                .findAny()
                .stream()
                .flatMap(group -> items.stream()
                        .filter(item -> item.getGroupKey().equals(group)))
                .noneMatch(PlanBatchOrderPlacementDto::isDraft);
    }

    public void onGroupItemSelected(PlanBatchOrderPlacementGroupRow groupRow) {
        var allItemsSelected = filteredItemsByGroup(groupRow).allMatch(PlanBatchOrderPlacementDto::isSelected);

        if (allItemsSelected || groupRow.isCheckedGroup()) {
            groupRow.setCheckedGroup(!groupRow.isCheckedGroup());
        }
        updateAuthorities();
    }

    public void onGroupSelected(PlanBatchOrderPlacementGroupRow groupRow) {
        filteredItemsByGroup(groupRow).forEach(item -> item.setSelected(groupRow.isCheckedGroup()));
        updateAuthorities();
    }

    private Stream<PlanBatchOrderPlacementDto> filteredItemsByGroup(PlanBatchOrderPlacementGroupRow groupRow) {
        return items.stream()
                .filter(item -> item.getReadinessStatus() == ReadinessStatus.COMPLETE)
                .filter(item -> item.getGroupKey().equals(groupRow));
    }
}
