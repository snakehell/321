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
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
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
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import javax.faces.view.ViewScoped;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Counterparties.TRANSNEFT_COUNTERPARTY_CODE;
import static java.text.MessageFormat.format;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrderSettingsManager {

    final CargoFlowService cargoFlowService;
    final AuthorityDocumentsService authorityDocumentsService;
    final ResourceBundle messagesBundle;
    final ContractService contractService;
    final SettingCopyStrategy settingCopyStrategy;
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
    PlannedOrderDto plannedOrder;
    PlannedOrderDto previousPlannedOrder;
    @Getter
    @Setter
    ResponsiblePersonDto signatory;
    AuthorityDocumentDto oldAuthorityDocument;

    // кэш, в рамках которого выбираются столбцы и строки по всем продуктам
    List<CargoFlowDto> cargoFlows = new ArrayList<>();

    @Getter
    List<SettingDto> settings = new ArrayList<>();

    public boolean prepare(PlannedOrderDto plannedOrder,
                           PlannedOrderDto previousPlannedOrder) {
        settings.clear();

        if (plannedOrder.getCargoType() == CargoType.OIL) {
            this.plannedOrder = plannedOrder;
            this.previousPlannedOrder = previousPlannedOrder;

            fillCargoFlows(plannedOrder);

            if (!CollectionUtils.isEmpty(plannedOrder.getSettings())) {
                fillSettingsDataFromOrder(plannedOrder);
            }

            fillSettingsDataWithProducts();
            fillSettingsDataWithProducerRouteNodes();
            fillSettingsDataWithSalesPlaces();
        }
        fillTransportationContract();
        fillAuthoritiesData();
        fillExecutors();

        return true;
    }

    private void fillSettingsDataWithSalesPlaces() {
        settings.forEach(s -> {
            s.getProducerRouteNodes()
                    .stream()
                    .filter(ProducerRouteNodeDto::isSelected)
                    .map(p -> findSalesPlace(p.getProducer(), p.getDeparturePoint()))
                    .flatMap(Collection::stream)
                    .forEach(p -> {
                        var salesPlaces = s.getGroupedSalesPlaces();

                        if (!salesPlaces.contains(p)) {
                            salesPlaces.add(p);
                        }
                    });

            s.updateSelectedAllSalesPlaces();
        });
    }

    private void fillSettingsDataWithProducerRouteNodes() {
        // добавляем в кеш данные из грузопотоков, которые не были в настройках ранее, но доступны для выбора
        settings.forEach(s -> {
            s.getProducerRouteNodes().addAll(getDataFromNewCargoFlows(s,  s.getProduct()));

            val sorted = s.getProducerRouteNodes()
                    .stream()
                    .sorted()
                    .collect(Collectors.toList());

            s.setProducerRouteNodes(sorted);
        });
    }

    private void fillSettingsDataWithProducts() {
        Set<MaterialTechnicalResourceNodeDto> products = cargoFlows.stream()
                .map(CargoFlowDto::getProducts)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());

        // добавляем новые продукты по необходимости
        products.stream()
                .filter(p -> settings.stream()
                        .noneMatch(s -> Objects.equals(s.getProduct(), p)))
                .forEach(p -> settings.add(buildSetting(p)));
    }

    private SettingDto buildSetting(MaterialTechnicalResourceNodeDto product) {
        return SettingDto.builder()
                .product(product)
                .build();
    }

    private void fillSettingsDataFromOrder(PlannedOrderDto plannedOrder) {
        // добавляем в кеш, с которым работаем, настройки из бд,
        settings = plannedOrder.getSettings()
                .stream()
                .map(settingCopyStrategy::copy)
                .collect(Collectors.toList());

        // проставляем у них признак активности
        settings.forEach(setting -> {
            setting.getProducerRouteNodes()
                    .forEach(p -> {
                        p.setGroupKey(new ProducerRouteNodeGroupKey(
                                p.getProducer(), p.getSortNumber(), true));
                        p.setSelected(true);
                    });

            setting.getGroupedSalesPlaces().forEach(g -> g.setSelected(true));
            setting.setShowSalesPlaces(true);
        });
    }

    private void fillCargoFlows(PlannedOrderDto plannedOrder) {
        cargoFlows.clear();

        val searchCriteria = CargoFlowSearchCriteria.builder()
                .transportable(true)
                .active(true)
                .cargoType(plannedOrder.getCargoType())
                .build();

        this.cargoFlows = cargoFlowService.getAll(searchCriteria);
    }

    public void validate() {
        if (settings.stream()
                .map(SettingDto::getProducerRouteNodes)
                .flatMap(Collection::stream)
                .noneMatch(ProducerRouteNodeDto::isSelected)) {
            ToastAssistant.showError(messagesBundle.getString("routeNodeNotSelected"));
            Faces.validationFailed();
        }

        if (settings.stream()
                .map(SettingDto::getGroupedSalesPlaces)
                .flatMap(Collection::stream)
                .noneMatch(SettingSalesPlaceDto::isSelected)) {
            ToastAssistant.showError(messagesBundle.getString("salesPlaceNotSelected"));
            Faces.validationFailed();
        }
    }

    public void applyChanges() {
        settings.forEach(setting -> {
            var pr = setting.getProducerRouteNodes()
                    .stream()
                    .filter(ProducerRouteNodeDto::isSelected)
                    .collect(Collectors.toList());

            setting.setProducerRouteNodes(pr);

            var sp = setting.getGroupedSalesPlaces()
                    .stream()
                    .filter(SettingSalesPlaceDto::isSelected)
                    .collect(Collectors.toList());

            setting.setGroupedSalesPlaces(sp);
        });

        plannedOrder.setInitiated(true);
        plannedOrder.setSettings(List.copyOf(settings));
    }

    public void sortNumberChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        filteredItemsByGroup(setting, groupKey)
                .forEach(item -> {
                    item.setSortNumber(groupKey.getSortNumber());
                    item.getGroupKey().setSortNumber(groupKey.getSortNumber());
                });
    }

    private List<ProducerRouteNodeDto> filteredItemsByGroup(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(item -> item.getGroupKey().equals(groupKey))
                .collect(Collectors.toList());
    }

    public boolean isAnyItemChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        return filteredItemsByGroup(setting, groupKey).stream().anyMatch(ProducerRouteNodeDto::isSelected);
    }

    public void onProducerRouteNodeSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        val groupItems = filteredItemsByGroup(setting, groupKey);

        boolean allItemsSelected = groupItems.stream()
                .allMatch(ProducerRouteNodeDto::isSelected);

        groupItems.forEach(i -> i.getGroupKey().setSelectedGroup(allItemsSelected));
        setting.updateSelectedAllProducerRouteNodes();
    }

    public void onProducerGroupSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        filteredItemsByGroup(setting, groupKey).stream()
                .filter(s -> setting.isSelectedAllProducerRouteNodes() || !isProducerRouteNodeBlocked(s))
                .forEach(item -> item.setSelected(groupKey.isSelectedGroup()));
        setting.updateSelectedAllProducerRouteNodes();
    }

    public void onAllProducersGroupsSelected(SettingDto setting) {
        setting.getProducerRouteNodes()
                .stream()
                .filter(s -> setting.isSelectedAllProducerRouteNodes() || !isProducerRouteNodeBlocked(s))
                .peek(p -> p.setSelected(setting.isSelectedAllProducerRouteNodes()))
                .map(ProducerRouteNodeDto::getGroupKey)
                .forEach(g -> g.setSelectedGroup(setting.isSelectedAllProducerRouteNodes()));
    }

    public void onSalesPlaceItemSelected(SettingDto setting) {
        setting.updateSelectedAllSalesPlaces();
    }

    public void onAllSalesPlacesSelected(SettingDto setting) {
        setting.getGroupedSalesPlaces()
                .stream()
                .filter(s -> setting.isSelectedAllSalesPlaces() || !isSalesPlaceBlocked(s))
                .forEach(s -> s.setSelected(setting.isSelectedAllSalesPlaces()));
    }

    private Set<ProducerRouteNodeDto> getDataFromNewCargoFlows(SettingDto setting,
                                                               MaterialTechnicalResourceNodeDto product) {
        return cargoFlows.stream()
                .filter(c -> c.getProducts().contains(product))
                .filter(c -> !setting.producerRouteNodeExists(c.getProducer(), c.getDeparturePoint()))
                .map(c -> convert(setting, c))
                .collect(Collectors.toSet());
    }

    private ProducerRouteNodeDto convert(SettingDto setting, CargoFlowDto cargoFlow) {
        ProducerRouteNodeGroupKey groupKey = getGroupKey(setting, cargoFlow.getProducer());

        return ProducerRouteNodeDto.builder()
                .producer(cargoFlow.getProducer())
                .departurePoint(cargoFlow.getDeparturePoint())
                .id(UUID.randomUUID())
                .selected(false)
                .groupKey(groupKey)
                .sortNumber(groupKey.getSortNumber())
                .build();
    }

    private ProducerRouteNodeGroupKey getGroupKey(SettingDto setting, CounterpartyDto producer) {
        if (CollectionUtils.isEmpty(setting.getProducerRouteNodes())) {
            return new ProducerRouteNodeGroupKey(producer, null, false);
        }

        return  setting.getProducerRouteNodes()
                .stream()
                .filter(p -> Objects.equals(producer, p.getProducer()))
                .map(ProducerRouteNodeDto::getGroupKey)
                .peek(g -> g.setSelectedGroup(false))
                .findFirst()
                .orElse(new ProducerRouteNodeGroupKey(producer, null, false));
    }

    private Set<SettingSalesPlaceDto> findSalesPlace(@NotNull CounterpartyDto producer,
                                                     @NotNull RouteNodeDto departurePoint) {
        return cargoFlows.stream()
                .filter(c -> producer.equals(c.getProducer()) && departurePoint.equals(c.getDeparturePoint()))
                .map(CargoFlowDto::getSalesPlace)
                .distinct()
                .map(this::convertSalesPlace)
                .collect(Collectors.toSet());
    }

    private SettingSalesPlaceDto convertSalesPlace(SalesPlaceDto salesPlace) {
        return SettingSalesPlaceDto.builder()
                .salesPlace(salesPlace)
                .selected(false)
                .build();
    }

    public boolean isSalesPlaceBlocked(SettingSalesPlaceDto groupedSalesPlace) {
        return hasSalesPlaceMatchingCondition(plannedOrder, groupedSalesPlace, i -> i.getAmount() != null)
                || previousPlannedOrder != null
                    && hasSalesPlaceMatchingCondition(previousPlannedOrder,
                        groupedSalesPlace,
                        i -> !BigDecimalUtils.isNullOrZero(i.getAmount()));
    }

    private boolean hasSalesPlaceMatchingCondition(PlannedOrderDto order,
                                                   SettingSalesPlaceDto groupedSalesPlace,
                                                   Predicate<PlannedOrderItemDto> predicate) {

        return order.getPlannedOrderItems()
                .stream()
                .filter(i -> i.getSalesPlace() != null
                        && Objects.equals(i.getSalesPlace(), groupedSalesPlace.getSalesPlace()))
                .anyMatch(predicate);
    }

    public boolean isProducerRouteNodeBlocked(ProducerRouteNodeDto producerRouteNode) {
        return hasProduceRouteNodeMatchingCondition(plannedOrder, producerRouteNode, i -> i.getAmount() != null)
                || previousPlannedOrder != null
                    && hasProduceRouteNodeMatchingCondition(previousPlannedOrder,
                        producerRouteNode,
                        i -> !BigDecimalUtils.isNullOrZero(i.getAmount()));
    }

    private boolean hasProduceRouteNodeMatchingCondition(PlannedOrderDto order,
                                                         ProducerRouteNodeDto producerRouteNode,
                                                         Predicate<PlannedOrderItemDto> predicate) {

        return order.getPlannedOrderItems()
                .stream()
                .filter(i -> i.getDeparturePoint() != null
                        && i.getProducer() != null
                        && Objects.equals(i.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(i.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .anyMatch(predicate);
    }

    public void producersRouteNodeSelected(SettingDto setting) {
        setting.setShowSalesPlaces(true);

        val newSalesPlaces = setting.getProducerRouteNodes()
                .stream()
                .filter(ProducerRouteNodeDto::isSelected)
                .map(p -> findSalesPlace(p.getProducer(), p.getDeparturePoint()))
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());

        val toDelete = setting.getGroupedSalesPlaces()
                        .stream()
                        .filter(s -> !isSalesPlaceBlocked(s))
                        .filter(s -> !newSalesPlaces.contains(s))
                        .collect(Collectors.toSet());

        setting.getGroupedSalesPlaces().removeAll(toDelete);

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
        resetAuthorityDocument();

        signatory = AuthoritiesUtils.chooseAppropriatePerson(availableSignatories,
                PrintedFormAuthority.PLANNED_ORDER_SIGNATORY);

        fillAuthorityDocuments();
        plannedOrder.setAuthorityDocument(AuthoritiesUtils.chooseAppropriateAuthorityDocument(authorityDocuments));
    }

    public void onSignatoryChange() {
        resetAuthorityDocument();
        fillAuthorityDocuments();
        plannedOrder.setAuthorityDocument(AuthoritiesUtils.chooseAppropriateAuthorityDocument(authorityDocuments));
    }

    private void resetAuthorityDocument() {
        plannedOrder.setAuthorityDocument(null);
        oldAuthorityDocument = null;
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
}
