package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionElementDto;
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

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_CARGO_TYPES;
import static com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionMapper.MethodNames.EXTRACT_PRODUCERS;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.CARGO_TYPE;
import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.PRODUCER;
import static java.util.stream.Collectors.toList;

@Mapper(uses = {UserRestrictionElementMapper.class})
public abstract class UserRestrictionMapper
        extends AbstractEntityMapper<UserRestriction, UserRestrictionDto, String>
        implements DtoMapper<UserRestriction, UserRestrictionDto> {

    @Autowired
    CounterpartyService counterpartyService;

    @Override
    @Mapping(target = "permittedCargoTypes", source = "elements", qualifiedByName = EXTRACT_CARGO_TYPES)
    @Mapping(target = "permittedProducers", source = "elements", qualifiedByName = EXTRACT_PRODUCERS)
    public abstract UserRestrictionDto mapToDto(UserRestriction userRestriction);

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
        return elements.stream()
                .filter(element -> element.getType() == CARGO_TYPE)
                .map(UserRestrictionElement::getValue)
                .filter(Objects::nonNull)
                .map(CargoType::valueOf)
                .collect(Collectors.toList());
    }

    @Named(EXTRACT_PRODUCERS)
    List<CounterpartyDto> extractProducers(List<UserRestrictionElement> elements) {
        return elements.stream()
                .filter(element -> element.getType() == PRODUCER)
                .map(UserRestrictionElement::getValue)
                .filter(Objects::nonNull)
                .map(UUID::fromString)
                .map(counterpartyService::get)
                .collect(Collectors.toList());
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_CARGO_TYPES = "extractCargoTypes";
        static final String EXTRACT_PRODUCERS = "extractProducers";
    }


    @Override
    protected UserRestriction newInstance() {
        return new UserRestriction();
    }
}
