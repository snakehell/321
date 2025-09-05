package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentsService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractType;
import com.icicall.lukoil.superproject.common.contracts.Division;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.utils.AuthoritiesUtils;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.omnifaces.util.Messages;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.TRANSNEFT_COUNTERPARTY_CODE;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.findSalesPlace;
import static java.text.MessageFormat.format;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsFirst;
import static java.util.Comparator.nullsLast;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class PlannedOrderSettingsManager {

    final AuthorityDocumentsService authorityDocumentsService;
    protected final ResourceBundle messagesBundle;
    final ResourceBundle applicationBundle;
    final ContractService contractService;
    final CargoFlowService cargoFlowService;
    protected final SettingCopyStrategy settingCopyStrategy;

    @Getter
    @Qualifier("plannedOrderSignatories")
    final List<ResponsiblePersonDto> availableSignatories;
    @Getter
    final List<AuthorityDocumentDto> authorityDocuments = new ArrayList<>();
    @Qualifier("plannedOrderExecutors")
    final List<ResponsiblePersonDto> availableExecutors;
    @Getter
    final List<ResponsiblePersonDto> selectableExecutors = new ArrayList<>();

    @Getter
    protected PlannedOrderDto plannedOrder;
    protected PlannedOrderDto previousPlannedOrder;
    @Getter
    @Setter
    ResponsiblePersonDto signatory;
    AuthorityDocumentDto oldAuthorityDocument;

    // кэш, в рамках которого выбираются столбцы и строки по всем продуктам
    List<CargoFlowDto> cargoFlows = new ArrayList<>();

    @Getter
    protected List<SettingDto> settings = new ArrayList<>();

    public boolean prepare(PlannedOrderDto plannedOrder,
                           PlannedOrderDto previousPlannedOrder) {
        this.plannedOrder = plannedOrder;
        this.previousPlannedOrder = previousPlannedOrder;

        fillCargoFlows(plannedOrder);
        fillSettings();
        fillTransportationContract();
        fillAuthoritiesData();
        fillExecutors();
        sortComments();

        return true;
    }

    private void fillSettings() {
        settings.clear();

        if (!CollectionUtils.isEmpty(plannedOrder.getSettings())) {
            settings = fillSettingsDataFromOrder(plannedOrder);
        }

        settings = fillSettingsFromCargoFlows(settings, cargoFlows);
        settings.sort(Comparator.comparing(SettingDto::getSortNumber, nullsLast(naturalOrder())));
    }

    private void fillCargoFlows(PlannedOrderDto plannedOrder) {
        cargoFlows.clear();
        cargoFlows = cargoFlowService.findCargoFlowsForPlannedOrders(plannedOrder.getCargoType());
    }

    public void createComment() {
        val comment = new PlannedOrderCommentDto();
        comment.setId(UUID.randomUUID());
        plannedOrder.getComments().add(0, comment);
    }

    public void removeComment(PlannedOrderCommentDto comment) {
        plannedOrder.getComments().remove(comment);
    }

    public boolean isCommentCanBeDeleted(PlannedOrderCommentDto comment) {
        return settings.stream()
                .flatMap(s -> s.getProducerRouteNodes().stream())
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .noneMatch(s -> s.getComment() != null && Objects.equals(comment, s.getComment()));
    }

    public void validate() {
        val previousLetterEmptyFields = validatePreviousLetterEmptyFields();
        if (previousLetterEmptyFields != null) {
            String errorMessage = messagesBundle.getString("plannedOrderFieldsNotFilled");
            ToastAssistant.showError(MessageFormat.format(errorMessage, previousLetterEmptyFields));
            Faces.validationFailed();
        }

        if (!isCommentSortNumberUnique()) {
            ToastAssistant.showError(messagesBundle.getString("plannedOrderCommentSortNumberShouldBeUnique"));
            Faces.validationFailed();
        }
    }

    private String validatePreviousLetterEmptyFields() {
        List<String> emptyFieldNames = new ArrayList<>();

        if (!StringUtils.hasText(plannedOrder.getChangedOutgoingNumber())) {
            emptyFieldNames.add(getPreviousLetterFormattedFieldName(applicationBundle.getString("outgoingNumber")));
        }

        if (plannedOrder.getChangedDate() == null) {
            emptyFieldNames.add(getPreviousLetterFormattedFieldName(applicationBundle.getString("plannedOrderDate")));
        }

        return emptyFieldNames.size() == 1
                ? emptyFieldNames.get(0)
                : null;
    }

    private String getPreviousLetterFormattedFieldName(String fieldName) {
        return String.format("%s %s", fieldName, applicationBundle.getString("changed"));
    }

    public void applyChanges() {
        settings.forEach(setting -> {
            List<SettingSalesPlaceDto> sp = new ArrayList<>();
            List<ProducerRouteNodeDto> pr = new ArrayList<>();

            if (plannedOrder.getCargoType() == CargoType.OIL) {
                sp = setting.getGroupedSalesPlaces()
                        .stream()
                        .filter(SettingSalesPlaceDto::isSelected)
                        .collect(Collectors.toList());

                pr = setting.getProducerRouteNodes()
                        .stream()
                        .filter(ProducerRouteNodeDto::isSelected)
                        .collect(Collectors.toList());
            }

            if (plannedOrder.getCargoType() == CargoType.OIL_PRODUCT) {
                setting.getProducerRouteNodes()
                        .stream()
                        .flatMap(p -> p.getGroupedSalesPlaces().stream())
                        .filter(SettingSalesPlaceDto::isSelected)
                        .forEach(sp::add);

                setting.getProducerRouteNodes()
                        .stream()
                        .filter(p ->
                                p.getGroupedSalesPlaces()
                                        .stream()
                                        .anyMatch(SettingSalesPlaceDto::isSelected))
                        .forEach(pr::add);
            }

            setting.setGroupedSalesPlaces(sp);
            setting.setProducerRouteNodes(pr);
        });

        plannedOrder.setInitiated(true);
        plannedOrder.setSettings(List.copyOf(settings));
    }

    public abstract void sortNumberChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey);

    protected Stream<ProducerRouteNodeDto> filteredItemsByGroup(SettingDto setting,
                                                                ProducerRouteNodeGroupKey groupKey) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(item -> item.getProducerRouteNodeGroupKey().equals(groupKey));
    }

    public abstract boolean isAnyItemChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey);

    public void onProducerRouteNodeSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        boolean allItemsSelected = filteredItemsByGroup(setting, groupKey).allMatch(ProducerRouteNodeDto::isSelected);

        filteredItemsByGroup(setting, groupKey)
                .forEach(i -> i.getProducerRouteNodeGroupKey().setSelectedGroup(allItemsSelected));
        setting.updateSelectedAllProducerRouteNodes();
    }

    public abstract void onProducerGroupSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey);

    public abstract void onAllProducersGroupsSelected(SettingDto setting);

    public abstract void onSalesPlaceItemSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey);

    public void onAllSalesPlacesSelected(SettingDto setting) {
        setting.getGroupedSalesPlaces()
                .stream()
                .filter(s -> setting.isSelectedAllSalesPlaces()
                        || !isSalesPlaceBlocked(s, setting))
                .forEach(s -> s.setSelected(setting.isSelectedAllSalesPlaces()));
    }

    public abstract boolean isSalesPlaceBlocked(SettingSalesPlaceDto groupedSalesPlace, SettingDto setting);

    protected boolean isSalesPlaceBlocked(SettingSalesPlaceDto groupedSalesPlace,
                                          SettingDto setting,
                                          Predicate<PlannedOrderItemDto> previousOrderPredicate) {

        return hasSalesPlaceMatchingCondition(
                plannedOrder, groupedSalesPlace, setting.getProduct(),  i -> i.getAmount() != null)
                    || previousPlannedOrder != null
                        && hasSalesPlaceMatchingCondition(
                                previousPlannedOrder, groupedSalesPlace, setting.getProduct(), previousOrderPredicate);
    }

    public abstract boolean isProducerRouteNodeBlocked(ProducerRouteNodeDto producerRouteNode, SettingDto setting);

    protected boolean isProducerRouteNodeBlocked(ProducerRouteNodeDto producerRouteNode,
                                                 SettingDto setting,
                                                 Predicate<PlannedOrderItemDto> previousOrderPredicate) {
        return hasProduceRouteNodeMatchingCondition(
                plannedOrder, producerRouteNode, setting.getProduct(), i -> i.getAmount() != null)
                    || previousPlannedOrder != null
                        && hasProduceRouteNodeMatchingCondition(
                                previousPlannedOrder, producerRouteNode, setting.getProduct(), previousOrderPredicate);
    }

    protected abstract boolean hasProduceRouteNodeMatchingCondition(PlannedOrderDto order,
                                                                    ProducerRouteNodeDto producerRouteNode,
                                                                    MaterialTechnicalResourceNodeDto product,
                                                                    Predicate<PlannedOrderItemDto> predicate);

    protected abstract boolean hasSalesPlaceMatchingCondition(PlannedOrderDto order,
                                                              SettingSalesPlaceDto salesPlace,
                                                              MaterialTechnicalResourceNodeDto product,
                                                              Predicate<PlannedOrderItemDto> predicate);

    public void onProducersRouteNodeSelected(SettingDto setting) {
        setting.setShowSalesPlaces(true);

        val newSalesPlaces = setting.getProducerRouteNodes()
                .stream()
                .filter(ProducerRouteNodeDto::isSelected)
                .map(p -> findSalesPlace(p.getProducer(), p.getDeparturePoint(), setting.getProduct(), cargoFlows))
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());

        setting.getGroupedSalesPlaces()
                .removeIf(s -> !isSalesPlaceBlocked(s, setting) && !newSalesPlaces.contains(s));

        newSalesPlaces.stream()
                .filter(s -> !setting.getGroupedSalesPlaces().contains(s))
                .forEach(s -> setting.getGroupedSalesPlaces().add(s));

        setting.updateSelectedAllSalesPlaces();
    }

    private void fillTransportationContract() {
        if (plannedOrder.getId() == null) {
            updateTransportationContract();
        }
    }

    private void fillAuthoritiesData() {
        oldAuthorityDocument = null;
        signatory = null;
        authorityDocuments.clear();

        if (plannedOrder.getLetterDate() != null
                && plannedOrder.getAuthorityDocument() != null) {

            handleExistingAuthorityDocument(plannedOrder.getAuthorityDocument());
        }
    }

    private void handleExistingAuthorityDocument(AuthorityDocumentDto savedAuthorityDocument) {
        signatory = savedAuthorityDocument.getAuthority().getResponsiblePerson();
        fillAuthorityDocuments();

        if (!authorityDocuments.contains(savedAuthorityDocument)) {
            oldAuthorityDocument = savedAuthorityDocument;
            authorityDocuments.add(savedAuthorityDocument);
            ToastAssistant.showInfo(messagesBundle.getString("authorityDocumentDataWasChanged"));
        }
    }

    private void fillAuthorityDocuments() {
        authorityDocuments.clear();

        Optional.ofNullable(signatory)
                .ifPresent(s -> {
                    val searchCriteria = AuthorityDocumentSearchCriteria.builder()
                            .printedFormAuthority(PrintedFormAuthority.PLANNED_ORDER_SIGNATORY)
                            .date(plannedOrder.getLetterDate())
                            .responsiblePersonsIds(Set.of(s.getId()))
                            .documentType(DocumentType.POWER_OF_ATTORNEY)
                            .build();
                    authorityDocuments.addAll(authorityDocumentsService.getAll(searchCriteria));
                });
    }

    private void fillExecutors() {
        selectableExecutors.clear();
        selectableExecutors.addAll(availableExecutors);

        if (!CollectionUtils.isEmpty(plannedOrder.getExecutors())
                && !new HashSet<>(availableExecutors).containsAll(plannedOrder.getExecutors())) {

            plannedOrder.getExecutors()
                    .stream()
                    .filter(e -> !availableExecutors.contains(e))
                    .forEach(e -> {
                        selectableExecutors.add(e);
                        ToastAssistant.showInfo(format(messagesBundle.getString("executorDataWasChanged"),
                                e.getFormattedNameEndingWithInitials()));
                    });
        }
    }

    public boolean isProductSortNumberRequired(SettingDto setting) {
        return setting.getProducerRouteNodes()
                .stream()
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .anyMatch(SettingSalesPlaceDto::isSelected);
    }

    private void updateTransportationContract() {
        Division division;
        switch (plannedOrder.getCargoType()) {
            case OIL:
                division = Division.OIL;
                break;

            case OIL_PRODUCT:
                division = Division.OIL_PRODUCT;
                break;
            default:
                return;
        }

        List<ContractDto> transportationContracts = contractService.getAll(ContractSearchCriteria.builder()
                        .contractType(ContractType.MM)
                        .customerCode(TRANSNEFT_COUNTERPARTY_CODE)
                        .division(division)
                        .startDate(plannedOrder.getPeriod().atDay(1))
                        .endDate(plannedOrder.getPeriod().atEndOfMonth())
                        .skipDeleted(true)
                        .onlyActive(true)
                        .build());

        if (transportationContracts.size() == 1) {
            plannedOrder.setTransportationContract(transportationContracts.get(0));
        } else {
            plannedOrder.setTransportationContract(null);
        }
    }

    public void onLetterDateChange() {
        oldAuthorityDocument = null;

        if (signatory == null || !availableSignatories.contains(signatory)) {
            signatory = AuthoritiesUtils.chooseAppropriatePerson(availableSignatories,
                    PrintedFormAuthority.PLANNED_ORDER_SIGNATORY);
        }

        fillAuthorityDocuments();

        val authorityDocument = plannedOrder.getAuthorityDocument();
        if (authorityDocument == null || !authorityDocuments.contains(authorityDocument)) {
            plannedOrder.setAuthorityDocument(AuthoritiesUtils.chooseAppropriateAuthorityDocument(authorityDocuments));
        }
    }

    public void onSignatoryChange() {
        plannedOrder.setAuthorityDocument(null);
        oldAuthorityDocument = null;

        fillAuthorityDocuments();
        plannedOrder.setAuthorityDocument(AuthoritiesUtils.chooseAppropriateAuthorityDocument(authorityDocuments));
    }

    public boolean isAuthorityDocumentUnavailable(AuthorityDocumentDto authorityDocument) {
        return Objects.equals(authorityDocument, oldAuthorityDocument);
    }

    public Validator<Collection<ResponsiblePersonDto>> getExecutorValidator() {
        return (context, component, executors) -> {
            if (CollectionUtils.isEmpty(executors)) {
                return;
            }

            if (!new HashSet<>(this.availableExecutors).containsAll(executors)) {
                throw new ValidatorException(Messages.createError(messagesBundle.getString("outdatedValuesPresent")));
            }
        };
    }

    private void sortComments() {
        plannedOrder.getComments()
                .sort(Comparator.comparing(PlannedOrderCommentDto::getSortNumber, nullsLast(naturalOrder())));
    }

    protected abstract List<SettingDto> fillSettingsDataFromOrder(PlannedOrderDto plannedOrder);

    public List<SettingDto> fillSettingsFromCargoFlows(List<SettingDto> settings,
                                                       List<CargoFlowDto> cargoFlows) {
        fillSettingsDataWithProducts(settings, cargoFlows);
        fillSettingsDataWithProducerRouteNodes(settings, cargoFlows);
        fillSettingsDataWithSalesPlaces(settings, cargoFlows);

        return settings;
    }

    protected abstract void fillSettingsDataWithSalesPlaces(List<SettingDto> settings, List<CargoFlowDto> cargoFlows);

    private void fillSettingsDataWithProducts(List<SettingDto> settings,
                                              List<CargoFlowDto> cargoFlows) {
        Set<MaterialTechnicalResourceNodeDto> products = cargoFlows.stream()
                .map(CargoFlowDto::getProducts)
                .flatMap(Collection::stream)
                .filter(MaterialTechnicalResourceNodeDto::isSelectableAndAvailableForPlanning)
                .collect(Collectors.toSet());

        // добавляем новые продукты по необходимости
        products.stream()
                .filter(p -> settings.stream()
                        .noneMatch(s -> Objects.equals(s.getProduct(), p)))
                .forEach(p -> settings.add(buildSetting(p)));

        settings.sort(Comparator.comparing(SettingDto::getSortNumber, nullsFirst(Comparator.naturalOrder())));
    }

    private void fillSettingsDataWithProducerRouteNodes(List<SettingDto> settings,
                                                        List<CargoFlowDto> cargoFlows) {
        // добавляем в кеш данные из грузопотоков, которые не были в настройках ранее, но доступны для выбора
        settings.forEach(setting -> {
            setting.getProducerRouteNodes().addAll(getProducerRouteNodesFromNewCargoFlows(setting, cargoFlows));

            val sorted = setting.getProducerRouteNodes()
                    .stream()
                    .sorted()
                    .collect(Collectors.toList());

            setting.setProducerRouteNodes(sorted);
        });
    }

    private SettingDto buildSetting(MaterialTechnicalResourceNodeDto product) {
        return SettingDto.builder()
                .product(product)
                .build();
    }

    private Set<ProducerRouteNodeDto> getProducerRouteNodesFromNewCargoFlows(SettingDto setting,
                                                                             List<CargoFlowDto> cargoFlows) {
        return cargoFlows.stream()
                .filter(c -> c.hasProductMatching(p -> Objects.equals(p, setting.getProduct())))
                .filter(c -> !setting.producerRouteNodeExists(c.getProducer(), c.getDeparturePoint()))
                .map(c -> convert(setting, c))
                .collect(Collectors.toSet());
    }

    protected abstract ProducerRouteNodeDto convert(SettingDto setting, CargoFlowDto cargoFlow);

    private boolean isCommentSortNumberUnique() {
        return isSortNumberUnique(plannedOrder.getComments().stream(), PlannedOrderCommentDto::getSortNumber);
    }

    protected  <T> boolean isSortNumberUnique(Stream<T> toValidate, ToIntFunction<T> sortNumberExtractFunction) {
        return toValidate
                .collect(Collectors.groupingBy(sortNumberExtractFunction::applyAsInt))
                .values()
                .stream()
                .noneMatch(list -> list.size() > 1);
    }
}
