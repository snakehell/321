package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.application.administration.userrestrictions.routenodepairs.UserRestrictionRouteNodesService;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsByDocumentParamsQuery;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionElementDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionType;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestriction;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionElement;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

import static com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType.ROUTE_NODES;
import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRestrictionService {
    UserRestrictions userRestrictions;
    UserRestrictionMapper mapper;
    UserRestrictionRouteNodesService routeNodesService;
    UserRestrictionsByDocumentParamsQuery userRestrictionsByDocumentParamsQuery;

    public List<UserRestrictionDto> getAll(@NonNull UserRestrictionsSearchCriteria searchCriteria) {
        return userRestrictions.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public boolean isRestrictionExists(@NonNull UserRestrictionsSearchCriteria searchCriteria) {
        return userRestrictions.isRestrictionExists(searchCriteria);
    }

    public UserRestrictionDto get(@NonNull String username) {
        return mapper.mapToDto(userRestrictions.get(username));
    }

    @Transactional
    public UserRestriction save(UserRestrictionDto userRestriction) {
        List<String> beforeSaveRouteNodesElements = extractValuesFromElements(userRestriction.getElements(),
                e -> e.getType() == UserRestrictionType.ROUTE_NODES, UserRestrictionElementDto::getValue);

        UserRestriction savedUserRestriction = userRestrictions.add(mapper.mapToEntity(userRestriction));

        saveUserRestrictionRouteNodes(userRestriction);
        removeUserRestrictionRouteNodes(beforeSaveRouteNodesElements, savedUserRestriction);

        return savedUserRestriction;
    }

    @Transactional
    public UserRestriction ensure(@NonNull String username) {
        UserRestriction userRestriction = userRestrictions.get(username);

        if (userRestriction == null) {
            userRestriction = userRestrictions.add(new UserRestriction(username));
        }

        return userRestriction;
    }

    private void saveUserRestrictionRouteNodes(UserRestrictionDto userRestriction) {
        userRestriction.getPermittedRouteNodes()
                .stream()
                .filter(Objects::nonNull)
                .forEach(routeNodesService::save);
    }

    private void removeUserRestrictionRouteNodes(List<String> beforeSaveRouteNodes,
                                                 UserRestriction savedUserRestriction) {
        List<String> savedRouteNodesPairs = extractValuesFromElements(savedUserRestriction.getElements(),
                e -> e.getType() == ROUTE_NODES, UserRestrictionElement::getValue);

        beforeSaveRouteNodes.stream()
                .filter(rn -> !savedRouteNodesPairs.contains(rn))
                .map(UUID::fromString)
                .forEach(routeNodesService::remove);
    }

    private <T> List<String> extractValuesFromElements(List<T> elements,
                                                       Predicate<T> filterElements,
                                                       Function<T, String> extractValue) {
        return elements.stream()
                .filter(filterElements)
                .map(extractValue)
                .collect(toList());
    }

    public Collection<String> getUsersWithRestrictions() {
        return userRestrictions.getUsersWithRestrictions();
    }

    public List<String> checkAvailableUsernames(Set<UserRestrictionsDocumentParams> params, List<String> usernames) {
        return userRestrictionsByDocumentParamsQuery.perform(params, usernames);
    }
}
