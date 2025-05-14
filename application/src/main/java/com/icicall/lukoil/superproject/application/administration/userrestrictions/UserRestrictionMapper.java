package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.administration.userrestrictions.routenodepairs.UserRestrictionRouteNodesService;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditionService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionElementDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionRouteNodesDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionType;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestriction;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionElement;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.BeforeMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_CARGO_TYPES;
import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_PRODUCERS;
import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_PRODUCT;
import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_ROUTE_NODES;
import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_SALES_PLACES;
import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_SHIPMENT_CONDITION;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.CARGO_TYPE;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.PRODUCER;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.PRODUCT;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.ROUTE_NODES;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.SALES_PLACE;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.SHIPMENT_CONDITION;
import static java.util.stream.Collectors.toList;

@Mapper(uses = {UserRestrictionElementMapper.class})
public abstract class UserRestrictionMapper
        extends AbstractEntityMapper<UserRestriction, UserRestrictionDto, String>
        implements DtoMapper<UserRestriction, UserRestrictionDto> {

    @Autowired
    CounterpartyService counterpartyService;
    @Autowired
    SalesPlaceService salesPlaceService;
    @Autowired
    MaterialTechnicalResourceNodeService mtrService;
    @Autowired
    UserRestrictionRouteNodesService routeNodesService;
    @Autowired
    ShipmentConditionService shipmentConditionService;

    @Override
    @Mapping(target = "permittedCargoTypes", source = "elements", qualifiedByName = EXTRACT_CARGO_TYPES)
    @Mapping(target = "permittedProducers", source = "elements", qualifiedByName = EXTRACT_PRODUCERS)
    @Mapping(target = "permittedSalesPlaces", source = "elements", qualifiedByName = EXTRACT_SALES_PLACES)
    @Mapping(target = "permittedProducts", source = "elements", qualifiedByName = EXTRACT_PRODUCT)
    @Mapping(target = "permittedRouteNodes", source = "elements", qualifiedByName = EXTRACT_ROUTE_NODES)
    @Mapping(target = "permittedShipmentConditions", source = "elements", qualifiedByName = EXTRACT_SHIPMENT_CONDITION)
    public abstract UserRestrictionDto mapToDto(UserRestriction userRestriction);

    @Override
    @FullMapping
    @Mapping(target = "elements", qualifiedBy = FullMapping.class)
    public abstract UserRestriction mapToEntity(UserRestrictionDto dto);

    @BeforeMapping
    protected void synchronizeElementsCollection(UserRestrictionDto userRestriction) {
        synchronizeElements(userRestriction);
    }

    private void synchronizeElements(UserRestrictionDto userRestriction) {
        updateRestrictionElements(
                UserRestrictionType.CARGO_TYPE,
                userRestriction,
                UserRestrictionDto::getPermittedCargoTypes,
                Enum::name);

        updateRestrictionElements(
                UserRestrictionType.PRODUCER,
                userRestriction,
                UserRestrictionDto::getPermittedProducers,
                counterparty -> counterparty.getId().toString());

        updateRestrictionElements(
                UserRestrictionType.SALES_PLACE,
                userRestriction,
                UserRestrictionDto::getPermittedSalesPlaces,
                salesPlace -> salesPlace.getId().toString());

        updateRestrictionElements(
                UserRestrictionType.PRODUCT,
                userRestriction,
                UserRestrictionDto::getPermittedProducts,
                mtr -> mtr.getId().toString());

        updateRestrictionElements(
                UserRestrictionType.ROUTE_NODES,
                userRestriction,
                UserRestrictionDto::getPermittedRouteNodes,
                rnp -> rnp.getId().toString());

        updateRestrictionElements(
                UserRestrictionType.SHIPMENT_CONDITION,
                userRestriction,
                UserRestrictionDto::getPermittedShipmentConditions,
                sc -> sc.getId().toString());
    }

    private <T> void updateRestrictionElements(UserRestrictionType type,
                                               UserRestrictionDto userRestriction,
                                               Function<UserRestrictionDto, List<T>> listByTypeMapper,
                                               Function<T, String> extractValue) {
        List<String> updatableValues = listByTypeMapper.apply(userRestriction)
                .stream()
                .map(extractValue)
                .collect(Collectors.toList());

        synchronizeDeletedElements(userRestriction.getElements(), updatableValues, type);
        synchronizeAddedElements(userRestriction.getElements(), updatableValues, type);
    }

    // Чтобы удалить элементы из основной коллекции elements,
    // нам нужно найти все элементы в сохраненной коллекции (elements), которых нету в сохраняемой (permittedCargoTypes)
    // найденные элементы подлежат удалению из основной коллекции elements.
    private void synchronizeDeletedElements(List<UserRestrictionElementDto> sourceElements,
                                            List<String> updatableValues,
                                            UserRestrictionType type) {
        var removable = sourceElements.stream()
                .filter(e -> e.getType() == type && !updatableValues.contains(e.getValue()))
                .collect(toList());

        sourceElements.removeAll(removable);
    }

    // Чтобы добавить новые элементы в основную коллекцию elements,
    // нам нужно удалить пересечения сохраняемой коллекции (к примеру permittedCargoTypes) с сохраненной (elements),
    // оставшиеся элементы подлежат добавлению в основную коллекцию elements.
    private void synchronizeAddedElements(List<UserRestrictionElementDto> sourceElements,
                                          List<String> updatableValues,
                                          UserRestrictionType type) {
        var filteredElementsByType = sourceElements.stream()
                .filter(e -> e.getType() == type)
                .map(UserRestrictionElementDto::getValue)
                .collect(toList());

        updatableValues.removeAll(filteredElementsByType);

        updatableValues.stream()
                .map(value -> buildUserRestrictionElementDto(type, value))
                .forEach(sourceElements::add);
    }

    private UserRestrictionElementDto buildUserRestrictionElementDto(UserRestrictionType type, String value) {
        return UserRestrictionElementDto.builder()
                .type(type)
                .value(value)
                .build();
    }

    @Named(EXTRACT_CARGO_TYPES)
    List<CargoType> extractCargoTypes(List<UserRestrictionElement> elements) {
        return extractValueFromElement(
                elements,
                element -> element.getType() == CARGO_TYPE,
                CargoType::valueOf);
    }

    @Named(EXTRACT_PRODUCERS)
    List<CounterpartyDto> extractProducers(List<UserRestrictionElement> elements) {
        return extractValueFromElement(
                elements,
                element -> element.getType() == PRODUCER,
                str -> counterpartyService.get(UUID.fromString(str)));
    }

    @Named(EXTRACT_SALES_PLACES)
    List<SalesPlaceDto> extractSalesPlaces(List<UserRestrictionElement> elements) {
        return extractValueFromElement(
                elements,
                element -> element.getType() == SALES_PLACE,
                str -> salesPlaceService.get(UUID.fromString(str)));
    }

    @Named(EXTRACT_PRODUCT)
    List<MaterialTechnicalResourceNodeDto> extractProduct(List<UserRestrictionElement> elements) {
        return extractValueFromElement(
                elements,
                element -> element.getType() == PRODUCT,
                str -> mtrService.get(UUID.fromString(str)));
    }

    @Named(EXTRACT_ROUTE_NODES)
    List<UserRestrictionRouteNodesDto> extractRouteNodePair(List<UserRestrictionElement> elements) {
        return extractValueFromElement(
                elements,
                element -> element.getType() == ROUTE_NODES,
                str -> routeNodesService.get(UUID.fromString(str)));
    }

    @Named(EXTRACT_SHIPMENT_CONDITION)
    List<ShipmentConditionDto> extractShipmentCondition(List<UserRestrictionElement> elements) {
        return extractValueFromElement(
                elements,
                element -> element.getType() == SHIPMENT_CONDITION,
                str -> shipmentConditionService.get(UUID.fromString(str)));
    }

    private <T> List<T> extractValueFromElement(Collection<UserRestrictionElement> elements,
                                                Predicate<UserRestrictionElement> filter,
                                                Function<String, T> valueConverter) {
        return elements.stream()
                .filter(filter)
                .map(UserRestrictionElement::getValue)
                .filter(Objects::nonNull)
                .map(valueConverter)
                .collect(toList());
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_CARGO_TYPES = "extractCargoTypes";
        static final String EXTRACT_PRODUCERS = "extractProducers";
        static final String EXTRACT_SALES_PLACES = "extractSalesPlaces";
        static final String EXTRACT_PRODUCT = "extractProduct";
        static final String EXTRACT_ROUTE_NODES = "extractRouteNodes";
        static final String EXTRACT_SHIPMENT_CONDITION = "extractShipmentCondition";
    }
}
