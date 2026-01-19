package com.icicall.lukoil.superproject.web.plannedorders.oil;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlowService;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentsService;
import com.icicall.lukoil.superproject.common.contracts.Division;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderItemDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeGroupKey;
import com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderSettingsManager;
import com.icicall.lukoil.superproject.web.plannedorders.SettingCopyStrategy;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.omnifaces.util.Faces;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection.EAEU;
import static com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection.EXPORT;
import static com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection.INTERNAL_MARKET;
import static com.icicall.lukoil.superproject.common.web.plannedorders.SalesPlaceDirection.OTHERS;
import static com.icicall.lukoil.superproject.web.plannedorders.PlannedOrderUtils.findSalesPlace;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrderSettingsManagerByOil extends PlannedOrderSettingsManager {

    @Getter
    final List<SalesPlaceDirection> availableDirections = List.of(INTERNAL_MARKET, EAEU, EXPORT, OTHERS);

    public PlannedOrderSettingsManagerByOil(AuthorityDocumentsService authorityDocumentsService,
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
                                p.getProducer(), null, p.getSortNumber(), true, plannedOrder.getLetterDate()));
                        p.setSelected(true);
                    });

            setting.getGroupedSalesPlaces().forEach(g -> g.setSelected(true));
            setting.setShowSalesPlaces(true);
        });

        return settings;
    }

    @Override
    protected void fillSettingsDataWithSalesPlaces(List<SettingDto> settings, List<CargoFlowDto> cargoFlows) {
        settings.forEach(s -> {
            s.getProducerRouteNodes()
                    .stream()
                    .filter(ProducerRouteNodeDto::isSelected)
                    .map(p -> findSalesPlace(p.getProducer(), p.getDeparturePoint(), s.getProduct(), cargoFlows))
                    .flatMap(Collection::stream)
                    .filter(p -> !s.getGroupedSalesPlaces().contains(p))
                    .forEach(s.getGroupedSalesPlaces()::add);

            s.updateSelectedAllSalesPlaces();
        });
    }

    @Override
    public void validate() {
        super.validate();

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

        if (!isProducerSortNumberUnique()) {
            ToastAssistant.showError(messagesBundle.getString("producersSortNumberMustBeUnique"));
            Faces.validationFailed();
        }
    }

    private boolean isProducerSortNumberUnique() {
        val groupKeyStream = settings.stream()
                .flatMap(setting -> setting.getProducerRouteNodes().stream())
                .filter(ProducerRouteNodeDto::isSelected)
                .map(ProducerRouteNodeDto::getProducerRouteNodeGroupKey)
                .distinct();

        return isSortNumberUnique(groupKeyStream, ProducerRouteNodeGroupKey::getSortNumber);
    }

    @Override
    public void onSalesPlaceItemSelected(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        setting.updateSelectedAllSalesPlaces();
    }

    @Override
    public void sortNumberChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        filteredItemsByGroup(setting, groupKey)
                .forEach(item -> {
                    item.setSortNumber(groupKey.getSortNumber());
                    item.getProducerRouteNodeGroupKey().setSortNumber(groupKey.getSortNumber());
                });
    }

    @Override
    public boolean isAnyItemChosen(SettingDto setting, ProducerRouteNodeGroupKey groupKey) {
        return filteredItemsByGroup(setting, groupKey)
                .anyMatch(ProducerRouteNodeDto::isSelected);
    }

    @Override
    public void onProducerGroupSelected(SettingDto setting,
                                        ProducerRouteNodeGroupKey groupKey) {
        filteredItemsByGroup(setting, groupKey)
                .filter(s -> setting.isSelectedAllProducerRouteNodes()
                        || !isProducerRouteNodeBlocked(s, setting))
                .forEach(item -> item.setSelected(groupKey.isSelectedGroup()));
        setting.updateSelectedAllProducerRouteNodes();
    }

    @Override
    public void onAllProducersGroupsSelected(SettingDto setting) {
        setting.getProducerRouteNodes()
                .stream()
                .filter(s -> setting.isSelectedAllProducerRouteNodes()
                        || !isProducerRouteNodeBlocked(s, setting))
                .peek(p -> p.setSelected(setting.isSelectedAllProducerRouteNodes()))
                .map(ProducerRouteNodeDto::getProducerRouteNodeGroupKey)
                .forEach(g -> g.setSelectedGroup(setting.isSelectedAllProducerRouteNodes()));
    }

    @Override
    public boolean isSalesPlaceBlocked(SettingSalesPlaceDto groupedSalesPlace, SettingDto setting) {
        return isSalesPlaceBlocked(
                groupedSalesPlace,
                setting,
                i -> !BigDecimalUtils.isNullOrZero(i.getAmount()));
    }

    @Override
    public boolean isProducerRouteNodeBlocked(ProducerRouteNodeDto producerRouteNode, SettingDto setting) {
        return isProducerRouteNodeBlocked(
                producerRouteNode,
                setting,
                i -> !BigDecimalUtils.isNullOrZero(i.getAmount()));
    }

    @Override
    protected ProducerRouteNodeDto convert(SettingDto setting, CargoFlowDto cargoFlow) {
        return ProducerRouteNodeDto.builder()
                .id(UUID.randomUUID())
                .producer(cargoFlow.getProducer())
                .departurePoint(cargoFlow.getDeparturePoint())
                .selected(false)
                .producerRouteNodeGroupKey(getGroupKey(setting, cargoFlow.getProducer()))
                .sortNumber(getSortNumberFromGroup(setting, cargoFlow.getProducer()))
                .build();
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
                        && Objects.equals(i.getProducer(), producerRouteNode.getProducer())
                        && Objects.equals(i.getDeparturePoint(), producerRouteNode.getDeparturePoint()))
                .anyMatch(predicate);
    }

    @Override
    protected boolean hasSalesPlaceMatchingCondition(PlannedOrderDto order,
                                                     SettingSalesPlaceDto groupedSalesPlace,
                                                     MaterialTechnicalResourceNodeDto product,
                                                     Predicate<PlannedOrderItemDto> predicate) {

        return order.getPlannedOrderItems()
                .stream()
                .filter(i -> i.getSalesPlace() != null
                        && Objects.equals(i.getSalesPlace(), groupedSalesPlace.getSalesPlace()))
                .anyMatch(predicate);
    }

    @Override
    protected List<SettingSalesPlaceDto> getSelectedGroupedSalesPlaces(SettingDto setting) {
        return setting.getGroupedSalesPlaces()
                .stream()
                .filter(SettingSalesPlaceDto::isSelected)
                .collect(Collectors.toList());
    }

    @Override
    protected List<ProducerRouteNodeDto> getSelectedProducerRouteNodes(SettingDto setting) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(ProducerRouteNodeDto::isSelected)
                .collect(Collectors.toList());
    }

    @Override
    protected Division resolveContractDivision() {
        return Division.OIL;
    }

    private ProducerRouteNodeGroupKey getGroupKey(SettingDto setting,
                                                  CounterpartyDto producer) {
        Integer sortNumber = getSortNumberFromGroup(setting, producer);

        if (CollectionUtils.isEmpty(setting.getProducerRouteNodes())) {
            return new ProducerRouteNodeGroupKey(producer, null, sortNumber, false, plannedOrder.getLetterDate());
        }

        ProducerRouteNodeGroupKey groupKey = setting.getProducerRouteNodes()
                .stream()
                .filter(p -> Objects.equals(producer, p.getProducer()))
                .map(ProducerRouteNodeDto::getProducerRouteNodeGroupKey)
                .findFirst()
                .orElseGet(() ->
                        new ProducerRouteNodeGroupKey(producer, null, sortNumber, false, plannedOrder.getLetterDate()));

        groupKey.setSelectedGroup(false);

        return groupKey;
    }

    private Integer getSortNumberFromGroup(SettingDto setting, CounterpartyDto producer) {
        return setting.getProducerRouteNodes()
                .stream()
                .filter(p -> Objects.equals(p.getProducer(), producer))
                .map(ProducerRouteNodeDto::getSortNumber)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }
}
