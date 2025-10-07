package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.ideal.idealfaces.components.InspectionResult;
import com.icicall.ideal.idealfaces.components.settingstemplates.IFilters;
import com.icicall.ideal.portal.spring.core.account.WorkplaceFilter;
import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.ideal.portal.spring.web.account.workplacesettings.WorkplaceSettingsHolder;
import com.icicall.ideal.portal.spring.web.user.AccessLevels;
import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.externalencodingdictionaries.ExternalEncodingDictionaryService;
import com.icicall.lukoil.superproject.application.plannedorders.PlannedOrderService;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItem;
import com.icicall.lukoil.superproject.common.web.plannedorders.OrderItemData;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrdersSearchCriteria;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderExcelExporter;
import com.icicall.lukoil.superproject.web.downloadreports.plannedorders.PlannedOrderPrintedForm;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Ajax;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.LUKOIL_COUNTERPARTY_CODE;
import static com.icicall.lukoil.superproject.common.web.plannedorders.PlanningPeriodType.MONTH;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;
import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class PlannedOrdersManager implements Serializable {

    private final CounterpartyService counterpartyService;

    private final CargoFlowService cargoFlowService;

    @Getter
    private boolean editMode;

    @Getter
    private boolean viewIsCreated;

    final ResourceBundle messagesBundle;

    final ResourceBundle applicationBundle;

    final PlannedOrderCopyStrategy plannedOrderCopyStrategy;

    final PlannedOrderService plannedOrderService;

    final ExternalEncodingDictionaryService externalEncodingDictionaryService;

    final PlannedOrderExcelExporter excelExporter;

    final AccessLevels accessLevels;

    PlannedOrderPrintedForm printedForm;

    List<CargoFlowDto> cargoFlows = new ArrayList<>();

    @Getter
    PlannedOrderDto chosenPlannedOrder;

    @Getter
    PlannedOrderDto previousPlannedOrder;

    PlannedOrderDto lastPeriodPlannedOrder;

    @Getter
    final Filters filters;

    public void update() {
        viewIsCreated = true;

        clearData();
        editMode = false;
        filters.handleVersions();
        fillPlannedOrders();

        if (chosenPlannedOrder != null) {
            initiateMainTable();
        }

        filters.save();
        initKeyboardNavigation();
    }

    public void onPeriodChange() {
        onFiltersClear();
        filters.fillVersions();
    }

    public void onVersionChange() {
        onFiltersClear();
    }

    public void onFiltersClear() {
        viewIsCreated = false;

        clearData();
    }

    public void exitWithoutSaving() {
        editMode = false;

        filters.fillVersions();
        update();
    }

    public PlannedOrderDto editPlannedOrder() {
        fillItemsData();

        return chosenPlannedOrder;
    }

    public InspectionResult inspectBeforeCreation() {
        InspectionResult result = InspectionResult.createEmpty();
        update();

        if (chosenPlannedOrder != null) {
            result.addError(messagesBundle.getString("recordWithSuchPeriodAlreadyExists"));

            // Обновляем версию на случай, если существует не только первоначальная заявка, но и ее корректировки
            filters.fillVersions();
            update();
        }

        return result;
    }

    public PlannedOrderDto createPlannedOrder() {
        val searchCriteria = PlannedOrdersSearchCriteria.builder()
                .type(MONTH)
                .period(filters.getPeriod().minusMonths(1))
                .cargoType(filters.getCargoType())
                .build();

        plannedOrderService.find(searchCriteria)
                .ifPresentOrElse(
                        po -> {
                            lastPeriodPlannedOrder = po;
                            chosenPlannedOrder = plannedOrderCopyStrategy.copy(po, filters.getPeriod());
                        },
                        () -> {
                            lastPeriodPlannedOrder = null;
                            chosenPlannedOrder = createNewPlannedOrder();
                        });

        return chosenPlannedOrder;
    }

    public boolean isPlannedOrderExists() {
        return chosenPlannedOrder != null && chosenPlannedOrder.isInitiated();
    }

    public boolean isEditable() {
        return isPlannedOrderExists()
                && !editMode
                && isLastVersion();
    }

    private void clearData() {
        clearCache();
        chosenPlannedOrder = null;
    }

    protected abstract void clearCache();

    private void fillPlannedOrders() {
        lastPeriodPlannedOrder = null;
        previousPlannedOrder = null;
        chosenPlannedOrder = plannedOrderService.find(filters.toSearchCriteria(!accessLevels.canWrite()))
                .orElse(null);

        if (chosenPlannedOrder != null && !chosenPlannedOrder.isFirstVersion()) {
            val searchCriteria = PlannedOrdersSearchCriteria.builder()
                    .type(MONTH)
                    .period(filters.getPeriod())
                    .cargoType(filters.getCargoType())
                    .version(chosenPlannedOrder.getChangeNumber() - 1)
                    .readOnly(!accessLevels.canWrite())
                    .username(filters.getUsername())
                    .build();

            previousPlannedOrder = plannedOrderService.find(searchCriteria)
                    .orElse(null);
        }
    }

    protected abstract void initiateMainTable();

    public void initiateMainTableAfterSetup() {
        editMode = true;
        initiateMainTable();
    }

    public abstract void initiateMainTableAfterEdit();

    protected abstract void updateReports();

    protected void fillCargoFlows() {
        cargoFlows.clear();

        cargoFlows = cargoFlowService.findCargoFlowsForPlannedOrders(filters.getCargoType());
    }

    protected boolean existsInCargoFlows(PlannedOrderItemDto item) {
        return cargoFlows.stream()
                .anyMatch(c -> Objects.equals(item.getProducer(), c.getProducer())
                        && Objects.equals(item.getDeparturePoint(), c.getDeparturePoint())
                        && Objects.equals(item.getSalesPlace(), c.getSalesPlace())
                        && c.hasProductMatching(p -> Objects.equals(p, item.getProduct())));
    }

    protected abstract boolean isItemDisabled(PlannedOrderItemDto item);

    public void edit() {
        update();

        if (handleNewerVersionCheck()) {
            filters.fillVersions();
            return;
        }

        editMode = true;
    }

    protected boolean handleNewerVersionCheck() {
        if (plannedOrderService.isNextVersionExists(chosenPlannedOrder)) {
            ToastAssistant.showInfo(messagesBundle.getString("recordWithNewerVersionForPeriodAlreadyExists"));
            return true;
        }

        return false;
    }

    public void save() {
        String emptyFieldValidationResult = validateEmptyFields();
        if (emptyFieldValidationResult != null) {
            ToastAssistant.showError(emptyFieldValidationResult);
            Faces.validationFailed();
            return;
        }

        fillItemsData();

        String emptyAmountFieldValidationResult = validateEmptyAmountFields();
        if (emptyAmountFieldValidationResult != null) {
            ToastAssistant.showError(emptyAmountFieldValidationResult);
            Faces.validationFailed();
            return;
        }

        RequestResult<PlannedOrderDto> result = plannedOrderService.save(chosenPlannedOrder);

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));
            ToastAssistant.showError(messagesBundle.getString(messages));
            Messages.addGlobalError(messages);
            return;
        }

        editMode = false;
        update();
    }

    protected String validateEmptyFields() {
        List<String> emptyFieldNames = new ArrayList<>();
        if (!StringUtils.hasText(chosenPlannedOrder.getOutgoingNumber())) {
            emptyFieldNames.add(applicationBundle.getString("outgoingNumber"));
        }

        if (chosenPlannedOrder.getLetterDate() == null) {
            emptyFieldNames.add(applicationBundle.getString("plannedOrderDate"));
        }

        if (chosenPlannedOrder.getAuthorityDocument() == null) {
            emptyFieldNames.add(applicationBundle.getString("signatory"));
            emptyFieldNames.add(applicationBundle.getString("powerOfAttorney"));
        }

        if (!emptyFieldNames.isEmpty()) {
            String errorMessage = messagesBundle.getString("plannedOrderFieldsNotFilled");
            return format(errorMessage, String.join(", ", emptyFieldNames));
        }

        return null;
    }

    protected OrderItem getPreviousItem(PlannedOrderItemDto plannedOrderItem) {
        if (previousPlannedOrder == null) {
            return null;
        }

        return previousPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(plannedOrderItem::equals)
                .findFirst()
                .map(this::buildPreviousItem)
                .orElse(null);
    }

    protected abstract OrderItemData buildPreviousItem(PlannedOrderItemDto p);

    protected String validateEmptyAmountFields() {
        Set<String> emptyFieldNames = new HashSet<>();

        chosenPlannedOrder.getPlannedOrderItems()
                .stream()
                .filter(i -> i.getAmount() == null && isRequiredAmountType(i))
                .map(this::resolveItemTypeBundleKey)
                .forEach(key -> emptyFieldNames.add(applicationBundle.getString(key)));

        if (!emptyFieldNames.isEmpty()) {
            return format(getEmptyAmountValidationMessage(), String.join(", ", emptyFieldNames));
        }

        return null;
    }

    protected abstract boolean isRequiredAmountType(PlannedOrderItemDto item);

    protected abstract String resolveItemTypeBundleKey(PlannedOrderItemDto item);

    protected abstract String getEmptyAmountValidationMessage();

    protected abstract void fillItemsData();

    protected abstract List<String> getColumnsClassesForKeyboardNavigation();

    protected void initKeyboardNavigation() {
        String columnsClassesString = getColumnsClassesForKeyboardNavigation().stream()
                .map(cls -> "'" + cls + "'")
                .collect(Collectors.joining(","));

        Ajax.oncomplete("initKeyboardNavigation([" + columnsClassesString + "]);");
    }

    private PlannedOrderDto createNewPlannedOrder() {
        return PlannedOrderDto.builder()
                .cargoType(filters.getCargoType())
                .type(MONTH)
                .period(filters.getPeriod())
                .changeNumber(0)
                .consignor(counterpartyService.getByCode(LUKOIL_COUNTERPARTY_CODE))
                .build();
    }

    private boolean isLastVersion() {
        return filters.getLastVersion().equals(chosenPlannedOrder.getChangeNumber());
    }

    public abstract void prepareReport();

    protected void clickHiddenDownloadButton() {
        String query = "document.getElementById('hiddenDownloadButton').click()";
        Ajax.oncomplete(query);
    }

    public void downloadReport() throws IOException {
        if (printedForm != null) {
            excelExporter.downloadReport(printedForm);
        }

        printedForm = null;
    }

    public void createCorrection() {
        if (handleNewerVersionCheck()) {
            filters.fillVersions();
            update();
            return;
        }

        PlannedOrderDto copy = plannedOrderCopyStrategy.copy(chosenPlannedOrder);
        previousPlannedOrder = chosenPlannedOrder;
        chosenPlannedOrder = copy;
        clearCache();

        initiateMainTableAfterSetup();

        int nextChangeNumber = chosenPlannedOrder.getChangeNumber();
        filters.getVersions().add(nextChangeNumber);
        filters.setVersion(nextChangeNumber);
    }

    public boolean isPreviousLetterDataFilled() {
        return Optional.ofNullable(chosenPlannedOrder)
                .map(order -> !chosenPlannedOrder.isFirstVersion()
                        || (order.getChangedDate() != null && StringUtils.hasText(order.getChangedOutgoingNumber())))
                .orElse(false);
    }

    public String getPreviousLetterData() {
        return chosenPlannedOrder.getChangedDate() != null
                    && StringUtils.hasText(chosenPlannedOrder.getChangedOutgoingNumber())
                ? formatLetterData(chosenPlannedOrder.getChangedDate(), chosenPlannedOrder.getChangedOutgoingNumber())
                : formatLetterData(previousPlannedOrder.getLetterDate(), previousPlannedOrder.getOutgoingNumber());
    }

    private String formatLetterData(LocalDate letterDate, String outgoingNumber) {
        return format(applicationBundle.getString("numberFromDateFormat"),
                outgoingNumber,
                DateUtils.getDateFormatter().format(letterDate));
    }

    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public abstract static class Filters implements IFilters, Serializable {
        final WorkplaceSettingsHolder workplaceSettings;
        final WorkplaceFilter<YearMonth> periodFilter;
        final PlannedOrderService plannedOrderService;
        final String username;
        final List<Integer> versions = new ArrayList<>();

        YearMonth period;
        int version;
        CargoType cargoType;

        protected Filters(WorkplaceSettingsHolder workplaceSettings,
                          PlannedOrderService plannedOrderService,
                          User currentUser,
                          CargoType cargoType) {
            this.workplaceSettings = workplaceSettings;
            this.plannedOrderService = plannedOrderService;
            this.username = currentUser.getUsername();
            this.cargoType = cargoType;

            periodFilter = WorkplaceFilter.ofYearMonth("periodFilter");

            setFiltersValues();
        }

        public boolean isCorrection() {
            return version != 0;
        }

        public void setFiltersValues() {
            period = workplaceSettings.getFilterValue(periodFilter)
                    .orElseGet(YearMonth::now);

            fillVersions();
        }

        protected void handleVersions() {
            getCurrentVersions();

            if (!versions.contains(version)) {
                version = getLastVersion();
            }
        }

        protected void fillVersions() {
            getCurrentVersions();
            version = getLastVersion();
        }

        protected void getCurrentVersions() {
            versions.clear();

            val searchCriteria = PlannedOrdersSearchCriteria.builder()
                    .cargoType(cargoType)
                    .type(MONTH)
                    .period(period)
                    .build();

            Collection<Integer> versions = plannedOrderService.getVersions(searchCriteria);

            this.versions.addAll(versions.isEmpty()
                    ? List.of(0)
                    : versions);

            this.versions.sort(Comparator.reverseOrder());
        }

        protected Integer getLastVersion() {
            return versions.stream()
                    .max(Integer::compareTo)
                    .orElseThrow(() -> new NoSuchElementException("No versions available"));
        }

        public void save() {
            workplaceSettings.setFilterValue(periodFilter, period);
            workplaceSettings.save();
        }

        @Override
        public void clear() {
            period = YearMonth.now();
            fillVersions();

            Ajax.oncomplete("onFiltersClear();");
        }

        public PlannedOrdersSearchCriteria toSearchCriteria(boolean readOnly) {
            return PlannedOrdersSearchCriteria.builder()
                    .version(version)
                    .cargoType(cargoType)
                    .type(MONTH)
                    .period(period)
                    .readOnly(readOnly)
                    .username(username)
                    .build();
        }
    }
}
