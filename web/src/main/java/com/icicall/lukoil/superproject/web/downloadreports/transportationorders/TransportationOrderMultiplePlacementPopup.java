package com.icicall.lukoil.superproject.web.downloadreports.transportationorders;

import com.icicall.ideal.idealfaces.el.Functions;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentsService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderPlacementQuery;
import com.icicall.lukoil.superproject.application.transportationorders.placements.TransportationOrderPlacementService;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.utils.AuthoritiesUtils;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderOperationType;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderType;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.TransportationOrderPlacementContext;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlacementOrderSearchCriteria;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.placements.multiple.PlanBatchOrderPlacementGroupRow;
import com.icicall.lukoil.superproject.web.downloadreports.PrintedFormHelper;
import com.icicall.lukoil.superproject.web.externalencodingdictionaries.TransportationOrderHelper;
import com.icicall.lukoil.superproject.web.planbatches.PlanBatchesManager;
import com.icicall.lukoil.superproject.web.utils.ConsigneeNamingHelper;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority.TRANSPORTATION_ORDER_EXECUTIVE;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractIds;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.getLocalizedYearMonth;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderMultiplePlacementPopup implements Serializable {
    final PlanBatchService planBatchService;
    final TransportationOrderPlacementService orderPlacementService;
    final TransportationOrderPlacementQuery transportationOrderPlacementQuery;
    final ResourceBundle transportationOrderPlacementBundle;
    final ResourceBundle messagesBundle;
    final ConsigneeNamingHelper consigneeNamingHelper;
    final PrintedFormHelper printedFormHelper;
    final TransportationOrderHelper transportationOrderHelper;
    final ResponsiblePersonsService responsiblePersonsService;
    final AuthorityDocumentsService authorityDocumentsService;
    final LocaleController localeController;
    final PlannedOrderService plannedOrderService;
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

    UploadDocumentDto transportationOrderUploadDocument;
    @Getter
    ResponsiblePersonDto executive;

    @Getter
    PlannedOrderDto latestPlannedOrder;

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
                .filter(e -> transportationOrderHelper.isExecutiveValid(e, List.of(TRANSPORTATION_ORDER_EXECUTIVE)))
                .orElse(null);
    }

    private void fillPlannedOrderData() {
        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .cargoType(cargoType)
                .period(shippingPeriod)
                .type(PlanningPeriodType.MONTH)
                .build();

        latestPlannedOrder = plannedOrderService.find(searchCriteria)
                .orElse(null);
    }

    public boolean prepareToCreate(PlanBatchesManager.Filters filters) {
        this.operationType = TransportationOrderOperationType.CREATION;

        prepareData(filters);

        return true;
    }

    public boolean prepareToCorrect(PlanBatchesManager.Filters filters) {
        this.operationType = TransportationOrderOperationType.CORRECTION;

        prepareData(filters);

        return true;
    }

    private void prepareData(PlanBatchesManager.Filters filters) {
        prepareFilters(filters);
        prepareItems();

        findInitialAuthorities();
        fillExecutive();
        fillPlannedOrderData();
    }

    public boolean transportationOrderButtonsDisabled() {
        return selectedSignatory == null || selectedAuthorityDocument == null || executive == null;
    }

    private void prepareItems() {
        Predicate<PlanBatchOrderPlacementDto> modifyDeterminerFilter = isCorrection()
                ? PlanBatchOrderPlacementDto::isModified
                : planBatch -> true;

        var planBatches = transportationOrderPlacementQuery.perform(toSearchCriteria())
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
                .printedFormAuthority(PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY)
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
        fillPlannedOrderData();
    }

    public void placeOrders() throws IOException {
        fillPlannedOrderData();

        String validationMessage = getValidationMessage();
        if (validationMessage != null) {
            ToastAssistant.showError(validationMessage);
            processOncompleteToRemoveDisabledButtonAttribute();

            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());

        String complianceError = checkPlanBatchesCompliance(planBatches);
        if (complianceError != null) {
            ToastAssistant.showError(complianceError);
            return;
        }

        setAuthorityDocumentToPlanBatches(planBatches);

        var placementContext = TransportationOrderPlacementContext.builder()
                .placementConfig(getPlacementConfig())
                .planBatches(planBatches)
                .plannedOrder(latestPlannedOrder)
                .build();

        val placementResult = orderPlacementService.placeOrder(placementContext);
        transportationOrderUploadDocument = placementResult.getTransportationOrderUploadDocument();

        transportationOrderHelper.displayMatchesWarningMessages(placementResult.getMatches(), planBatches);

        clickHiddenDownloadButton();

        closePopup();
    }

    public void unloadMultipleTransportationOrdersAsDraft() throws IOException {
        fillPlannedOrderData();

        String validationMessage = getValidationMessage();
        if (validationMessage != null) {
            ToastAssistant.showError(validationMessage);
            return;
        }

        var planBatches = planBatchService.getAll(buildSearchCriteria());

        String complianceError = checkPlanBatchesCompliance(planBatches);
        if (complianceError != null) {
            ToastAssistant.showError(complianceError);
            return;
        }

        setAuthorityDocumentToPlanBatches(planBatches);

        var placementContext = TransportationOrderPlacementContext.builder()
                .placementConfig(getDraftPlacementConfig())
                .planBatches(planBatches)
                .selectedPlanBatches(getSelectedPlanBatches())
                .plannedOrder(latestPlannedOrder)
                .build();

        val placementResult = orderPlacementService.buildDraft(placementContext);
        transportationOrderUploadDocument = placementResult.getTransportationOrderUploadDocument();

        transportationOrderHelper.displayMatchesWarningMessages(placementResult.getMatches(), planBatches);

        clickHiddenDownloadButton();
    }

    /**
     * Проверяет, что все выбранные плановые партии присутствуют в результирующем списке.
     *
     * @param planBatches список плановых партий для проверки
     * @return строку с сообщением об ошибке, если не все выбранные партии найдены в {@code planBatches},
     *         или {@code null}, если все выбранные партии присутствуют
     */
    private String checkPlanBatchesCompliance(List<PlanBatchDto> planBatches) {
        var planBatchIds = new HashSet<>(extractIds(planBatches));
        var selectedPlanBatchIds = extractIds(getSelectedPlanBatches());

        return !planBatchIds.containsAll(selectedPlanBatchIds)
                ? messagesBundle.getString("planBatchesDataNoLongerValid")
                : null;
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
        downloadFile(transportationOrderUploadDocument);
        transportationOrderUploadDocument = null;
    }

    private void downloadFile(UploadDocumentDto uploadDocument) throws IOException {
        Faces.sendFile(uploadDocument.getContent(), uploadDocument.getHeader().getFileName(), true);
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

    private String getValidationMessage() {
        List<PlanBatchOrderPlacementDto> selectedPlanBatches = getSelectedPlanBatches();
        if (CollectionUtils.isEmpty(selectedPlanBatches)) {
            return messagesBundle.getString("needChooseAtLeastOnePlanBatch");
        }

        if (isPresentInconsistentField(selectedPlanBatches)) {
            return messagesBundle.getString("selectedPlanBatchesAreInDifferentGroups");
        }

        if (latestPlannedOrder == null) {
            return format(messagesBundle.getString("missingMonthlyPlannedOrder"),
                    getLocalizedYearMonth(shippingPeriod, localeController.getLocale()));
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
        return PlanBatchSearchCriteria
                .builder()
                .ids(extractIds(getSelectedPlanBatches()))
                .username(currentUser.getUsername())
                .showDeleted(isCorrection())
                .restricted(true)
                .build();
    }

    private boolean isCorrection() {
        return operationType == TransportationOrderOperationType.CORRECTION;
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

    private TransportationOrderPlacementConfig getPlacementConfig() {
        return orderPlacementService.getPlacementConfig(
                executive,
                TransportationOrderType.MULTIPLE,
                operationType,
                transportationOrderPlacementBundle,
                Functions::getEnumDescriptionFromBundle,
                consigneeNamingHelper,
                printedFormHelper::generateFileName);
    }

    private TransportationOrderPlacementConfig getDraftPlacementConfig() {
        return orderPlacementService.getDraftPlacementConfig(
                executive,
                TransportationOrderType.MULTIPLE,
                operationType,
                transportationOrderPlacementBundle,
                Functions::getEnumDescriptionFromBundle,
                consigneeNamingHelper,
                printedFormHelper::generateFileName);
    }

    private PlacementOrderSearchCriteria toSearchCriteria() {
        return PlacementOrderSearchCriteria.builder()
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
        if (isCorrection()) {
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
