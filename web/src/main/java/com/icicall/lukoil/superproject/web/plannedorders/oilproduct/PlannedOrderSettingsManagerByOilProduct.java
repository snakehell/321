package com.icicall.lukoil.superproject.web.plannedorders.oilproduct;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentsService;
import com.icicall.lukoil.superproject.common.contracts.Division;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ItemType;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderSettingsManager;
import com.icicall.lukoil.superproject.web.plannedorders.SettingCopyStrategy;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.findSalesPlace;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrderSettingsManagerByOilProduct extends PlannedOrderSettingsManager {

    public PlannedOrderSettingsManagerByOilProduct(AuthorityDocumentsService authorityDocumentsService,
                                                   ResourceBundle messagesBundle,
                                                   ContractService contractService,
                                                   CargoFlowService cargoFlowService,
                                                   SettingCopyStrategy settingCopyStrategy,
                                                   @Qualifier("plannedOrderSignatories")
                                                   List<ResponsiblePersonDto> availableSignatories,
                                                   @Qualifier("plannedOrderExecutors")
                                                   List<ResponsiblePersonDto> availableExecutors,
                                                   ResourceBundle applicationBundle,
                                                   ResourceBundle plannedOrdersBundle) {
        super(authorityDocumentsService,
                messagesBundle,
                applicationBundle,
                plannedOrdersBundle,
                contractService,
                cargoFlowService,
                settingCopyStrategy,
                availableSignatories,
                availableExecutors);
    }

    @Override
    protected List<SettingDto> fillSettingsDataFromOrder(PlannedOrderDto plannedOrder) {
        List<SettingDto> settings = plannedOrder.getSettings()
                .stream()
                .map(settingCopyStrategy::copy)
                .collect(Collectors.toList());

        settings.forEach(setting -> {
            setting.getProducerRouteNodes()
                    .forEach(p -> {
                        p.setProducerRouteNodeGroupKey(new ProducerRouteNodeGroupKey(
                                p.getProducer(),
                                p.getDeparturePoint(),
                                p.getSortNumber(),
                                true,
                                plannedOrder.getLetterDate()));
                        p.setSelected(true);

                        val sortedSales = getSalesPlacesByProducerRouteNode(p, setting.getGroupedSalesPlaces())
                                .sorted(Comparator.comparing(SettingSalesPlaceDto::isSelected,
                                                Comparator.nullsLast(Comparator.naturalOrder()))
                                        .thenComparing(SettingSalesPlaceDto::getSortNumber,
                                                Comparator.nullsLast(Comparator.naturalOrder())))
                                .collect(Collectors.toCollection(LinkedHashSet::new));

                        p.setGroupedSalesPlaces(sortedSales);
                        p.getGroupedSalesPlaces()
                                .forEach(s -> {
                                    val pr = s.getProducerRouteNode();

                                    s.setSelected(true);
                                    pr.setProducerRouteNodeGroupKey(p.getProducerRouteNodeGroupKey());
                                    pr.setSelected(true);
                                });
                    });

            setting.getProducerRouteNodes()
                    .sort(Comparator.comparing(
                            ProducerRouteNodeDto::getProducerRouteNodeGroupKey, nullsLast(naturalOrder())));
        });

        return settings;
    }

    @Override
    protected void fillSettingsDataWithSalesPlaces(List<SettingDto> settings, List<CargoFlowDto> cargoFlows) {
        settings.forEach(setting -> {
            for (val producerRouteNode : setting.getProducerRouteNodes()) {
                val salesPlaces = findSalesPlace(
                        producerRouteNode.getProducer(),
                        producerRouteNode.getDeparturePoint(),
                        setting.getProduct(),
                        cargoFlows);
                val sortedSalesPlaces = salesPlaces.stream()
                        .peek(s -> s.setProducerRouteNode(producerRouteNode))
                        .sorted(Comparator.comparing(SettingSalesPlaceDto::isSelected, nullsLast(naturalOrder()))
                                .thenComparing(SettingSalesPlaceDto::getSortNumber, nullsLast(naturalOrder())))
                        .collect(Collectors.toCollection(LinkedHashSet::new));

                producerRouteNode.getGroupedSalesPlaces().addAll(sortedSalesPlaces);
                onSalesPlaceItemSelected(setting, producerRouteNode.getProducerRouteNodeGroupKey());
            }
        });
    }

    @Override
    public void sortNumberChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        setting.getProducerRouteNodes()
                .stream()
                .filter(item -> item.getProducerRouteNodeGroupKey().equals(groupKey))
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .forEach(s -> {
                    s.setSortNumber(groupKey.getSortNumber());
                    s.getProducerRouteNode().getProducerRouteNodeGroupKey().setSortNumber(groupKey.getSortNumber());
                    s.getProducerRouteNode().setSortNumber(groupKey.getSortNumber());
                });
    }

    @Override
    public void validate() {
        super.validate();

        if (!isAnySalesPlaceChosen()) {
            ToastAssistant.showError(messagesBundle.getString("materialTechnicalResourceIsRequired"));
            Faces.validationFailed();
        }

        if (!isProductSortNumberUnique()) {
            ToastAssistant.showError(messagesBundle.getString("materialTechnicalResourceNumberShouldBeUnique"));
            Faces.validationFailed();
        }

        if (!isProducerRouteNodeSortNumberUnique()) {
            ToastAssistant.showError(messagesBundle.getString("producerRouteNodeSortNumberShouldBeUniqueInProduct"));
            Faces.validationFailed();
        }

        if (!isSettingSalesPlaceSortNumberUnique()) {
            ToastAssistant.showError(messagesBundle.getString("settingSalesPlaceSortNumberShouldBeUnique"));
            Faces.validationFailed();
        }
    }

    private boolean isAnySalesPlaceChosen() {
        return settings.stream()
                .flatMap(setting -> setting.getProducerRouteNodes().stream())
                .flatMap(producerRouteNode -> producerRouteNode.getGroupedSalesPlaces().stream())
                .anyMatch(SettingSalesPlaceDto::isSelected);
    }

    private boolean isProductSortNumberUnique() {
        val settingsStream = settings.stream()
                .filter(setting -> setting.getSortNumber() != null);

        return isSortNumberUnique(settingsStream, SettingDto::getSortNumber);
    }

    private boolean isProducerRouteNodeSortNumberUnique() {
        return settings.stream()
                .filter(setting -> setting.getSortNumber() != null)
                .allMatch(setting -> {
                    val producerRouteNodesStream = setting.getProducerRouteNodes()
                            .stream()
                            .filter(producerRouteNode -> producerRouteNode.getSortNumber() != null);

                    return isSortNumberUnique(producerRouteNodesStream, ProducerRouteNodeDto::getSortNumber);
                });
    }

    private boolean isSettingSalesPlaceSortNumberUnique() {
        return settings.stream()
                .filter(setting -> setting.getSortNumber() != null)
                .flatMap(setting -> setting.getProducerRouteNodes().stream())
                .filter(producerRouteNode -> producerRouteNode.getSortNumber() != null)
                .allMatch(producerRouteNode -> {
                    val salesPlacesStream = producerRouteNode.getGroupedSalesPlaces()
                            .stream()
                            .filter(salesPlace -> salesPlace.getSortNumber() != null);

                    return isSortNumberUnique(salesPlacesStream, SettingSalesPlaceDto::getSortNumber);
                });
    }

    @Override
    public void onSalesPlaceItemSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        val salesPlacesStream = setting.getProducerRouteNodes()
                .stream()
                .filter(p -> p.getProducerRouteNodeGroupKey().equals(groupKey))
                .flatMap(p -> p.getGroupedSalesPlaces().stream());

        boolean allItemsSelected = salesPlacesStream.allMatch(SettingSalesPlaceDto::isSelected);

        setting.getProducerRouteNodes()
                .stream()
                .filter(p -> p.getProducerRouteNodeGroupKey().equals(groupKey))
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .forEach(s ->
                        s.getProducerRouteNode().getProducerRouteNodeGroupKey().setSelectedGroup(allItemsSelected));
        setting.updateSelectedAllProducerRouteNodes();
    }

    @Override
    public boolean isAnyItemChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(item -> item.getProducerRouteNodeGroupKey().equals(groupKey))
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .anyMatch(SettingSalesPlaceDto::isSelected);
    }

    @Override
    public void onProducerGroupSelected(SettingDto setting,
                                        ProducerRouteNodeGroupKey groupKey) {
        setting.getProducerRouteNodes()
                .stream()
                .filter(item -> item.getProducerRouteNodeGroupKey().equals(groupKey))
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .filter(s -> groupKey.isSelectedGroup()
                        || !isProducerRouteNodeBlocked(
                                s.getProducerRouteNode(), setting))
                .forEach(item -> item.setSelected(groupKey.isSelectedGroup()));
        setting.updateSelectedAllProducerRouteNodes();
    }

    @Override
    public void onAllProducersGroupsSelected(SettingDto setting) {
        setting.getProducerRouteNodes()
                .stream()
                .filter(p -> setting.isSelectedAllProducerRouteNodes()
                        || !isProducerRouteNodeBlocked(p, setting))
                .peek(p -> p.setSelected(setting.isSelectedAllProducerRouteNodes()))
                .forEach(producerRouteNode -> {
                    val groupKey = producerRouteNode.getProducerRouteNodeGroupKey();
                    groupKey.setSelectedGroup(setting.isSelectedAllProducerRouteNodes());

                    producerRouteNode.getGroupedSalesPlaces()
                            .stream()
                            .filter(s -> !isProducerRouteNodeBlocked(
                                    s.getProducerRouteNode(), setting))
                            .forEach(item -> item.setSelected(setting.isSelectedAllProducerRouteNodes()));
                });
    }

    @Override
    protected boolean hasProduceRouteNodeMatchingCondition(PlannedOrderDto order,
                                                           ProducerRouteNodeDto producerRouteNode,
                                                           MaterialTechnicalResourceNodeDto product,
                                                           Predicate<PlannedOrderItemDto> predicate) {

        return order.getPlannedOrderItems()
                .stream()
                .filter(i -> i.getDeparturePoint() != null
                        && i.getProducer() != null
                        && i.getProduct() != null
                        && Objects.equals(i.getProduct(), product)
                        && Objects.equals(i.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(i.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .anyMatch(predicate);
    }

    @Override
    protected boolean hasSalesPlaceMatchingCondition(PlannedOrderDto order,
                                                     SettingSalesPlaceDto salesPlace,
                                                     MaterialTechnicalResourceNodeDto product,
                                                     Predicate<PlannedOrderItemDto> predicate) {

        return order.getPlannedOrderItems()
                .stream()
                .filter(i -> i.getSalesPlace() != null
                        && i.getProducer() != null
                        && i.getDeparturePoint() != null
                        && i.getProduct() != null
                        && Objects.equals(i.getProduct(), product)
                        && Objects.equals(i.getSalesPlace(), salesPlace.getSalesPlace())
                        && Objects.equals(i.getProducer(),
                            extractField(salesPlace.getProducerRouteNode(), ProducerRouteNodeDto::getProducer))
                        && Objects.equals(i.getDeparturePoint(),
                            extractField(salesPlace.getProducerRouteNode(), ProducerRouteNodeDto::getDeparturePoint)))
                .anyMatch(predicate);
    }

    private Stream<SettingSalesPlaceDto> getSalesPlacesByProducerRouteNode(
            ProducerRouteNodeDto producerRouteNode, List<SettingSalesPlaceDto> groupedSalesPlaces) {

        return groupedSalesPlaces.stream()
                .filter(s -> Objects.equals(s.getProducerRouteNode(), producerRouteNode))
                .distinct();
    }

    @Override
    public boolean isSalesPlaceBlocked(SettingSalesPlaceDto groupedSalesPlace, SettingDto setting) {
        return isSalesPlaceBlocked(
                groupedSalesPlace,
                setting,
                i -> isBlockingType(i) && !BigDecimalUtils.isNullOrZero(i.getAmount()));
    }

    @Override
    public boolean isProducerRouteNodeBlocked(ProducerRouteNodeDto producerRouteNode, SettingDto setting) {
        return isProducerRouteNodeBlocked(
                producerRouteNode,
                setting,
                i -> isBlockingType(i) && !BigDecimalUtils.isNullOrZero(i.getAmount()));
    }

    private boolean isBlockingType(PlannedOrderItemDto item) {
        return item.getType() == ItemType.START_OF_THE_PERIOD_REMAINS
                || item.getType() == ItemType.ACCEPTANCE_OGL
                || item.getType() == ItemType.DELIVERY;
    }

    @Override
    protected ProducerRouteNodeDto convert(SettingDto setting, CargoFlowDto cargoFlow) {
        ProducerRouteNodeGroupKey producerGroupKey = getGroupKey(
                setting, cargoFlow.getProducer(), cargoFlow.getDeparturePoint());

        return ProducerRouteNodeDto.builder()
                .id(UUID.randomUUID())
                .producer(cargoFlow.getProducer())
                .departurePoint(cargoFlow.getDeparturePoint())
                .selected(false)
                .producerRouteNodeGroupKey(producerGroupKey)
                .sortNumber(producerGroupKey.getSortNumber())
                .build();
    }

    @Override
    protected List<SettingSalesPlaceDto> getSelectedGroupedSalesPlaces(SettingDto setting) {
        return setting.getProducerRouteNodes()
                .stream()
                .flatMap(p -> p.getGroupedSalesPlaces().stream())
                .filter(SettingSalesPlaceDto::isSelected)
                .collect(Collectors.toList());
    }

    @Override
    protected List<ProducerRouteNodeDto> getSelectedProducerRouteNodes(SettingDto setting) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(p -> p.getGroupedSalesPlaces()
                        .stream()
                        .anyMatch(SettingSalesPlaceDto::isSelected))
                .collect(Collectors.toList());
    }

    @Override
    protected Division resolveContractDivision() {
        return Division.OIL_PRODUCT;
    }

    private ProducerRouteNodeGroupKey getGroupKey(SettingDto setting,
                                                  CounterpartyDto producer,
                                                  RouteNodeDto routeNode) {
        if (CollectionUtils.isEmpty(setting.getProducerRouteNodes())) {
            return new ProducerRouteNodeGroupKey(producer, routeNode, null, false, plannedOrder.getLetterDate());
        }

        ProducerRouteNodeGroupKey groupKey = setting.getProducerRouteNodes()
                .stream()
                .filter(p -> Objects.equals(producer, p.getProducer())
                        && Objects.equals(routeNode, p.getDeparturePoint()))
                .map(ProducerRouteNodeDto::getProducerRouteNodeGroupKey)
                .findFirst()
                .orElseGet(() ->
                        new ProducerRouteNodeGroupKey(producer, routeNode, null, false, plannedOrder.getLetterDate()));

        groupKey.setSelectedGroup(false);

        return groupKey;
    }
}
