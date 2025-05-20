package com.icicall.lukoil.superproject.web.userrestrictions;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.UserRepresentationService;
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionRouteNodesDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.keycloak.representations.idm.UserRepresentation;
import org.omnifaces.util.Faces;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestrictionEditor implements EditorController<UserRestrictionDto> {
    final UserRestrictionService userRestrictionService;
    final UserRepresentationService userRepresentationService;
    final ResourceBundle messagesBundle;

    @Getter
    List<String> availableUsernames = Collections.emptyList();

    @Getter
    boolean newEntry;

    @Getter
    UserRestrictionDto userRestriction;

    @Getter
    @Setter
    CounterpartyDto chosenProducer;

    @Getter
    @Setter
    SalesPlaceDto chosenSalesPlace;

    @Getter
    @Setter
    MaterialTechnicalResourceNodeDto chosenProduct;

    @Override
    public void prepare(UserRestrictionDto userRestriction) {
        this.userRestriction = userRestriction;
        newEntry = StringUtils.isBlank(userRestriction.getUsername());

        updateAvailableUsernames();
    }

    private void updateAvailableUsernames() {
        if (StringUtils.isBlank(userRestriction.getUsername())) {
            Collection<String> usersWithRestrictions = userRestrictionService.getUsersWithRestrictions();

            availableUsernames = userRepresentationService.getAll()
                    .stream()
                    .map(UserRepresentation::getUsername)
                    .filter(username -> !usersWithRestrictions.contains(username))
                    .collect(toList());
        } else {
            availableUsernames = List.of(userRestriction.getUsername());
        }
    }

    @Override
    public void save() {
        userRestrictionService.save(userRestriction);

        availableUsernames = Collections.emptyList();
    }

    public void validate() {
        List<UserRestrictionRouteNodesDto> nodes = userRestriction.getPermittedRouteNodes();

        boolean hasEmptyPair = nodes.stream()
                .anyMatch(rnp -> rnp.getDestinationPoint() == null && rnp.getDeparturePoint() == null);

        if (hasEmptyPair) {
            ToastAssistant.showError(messagesBundle.getString("needToFillAtLeastOneFieldForRouteNodes"));
            Faces.validationFailed();
        }

        record RoutePair(RouteNodeDto departure, RouteNodeDto destination) {}

        boolean hasDuplicates = nodes.stream()
                .map(node -> new RoutePair(node.getDeparturePoint(), node.getDestinationPoint()))
                .distinct()
                .count() != nodes.size();

        if (hasDuplicates) {
            ToastAssistant.showError(messagesBundle.getString("duplicateRouteNodePairsFound"));
            Faces.validationFailed();
        }
    }

    public void addChosenProducer() {
        addRestriction(userRestriction.getPermittedProducers(), chosenProducer);
    }

    public void removeProducer(CounterpartyDto producer) {
        userRestriction.getPermittedProducers().remove(producer);
    }

    public void addChosenSalesPlace() {
        addRestriction(userRestriction.getPermittedSalesPlaces(), chosenSalesPlace);
    }

    public void removeSalesPlace(SalesPlaceDto salesPlace) {
        userRestriction.getPermittedSalesPlaces().remove(salesPlace);
    }

    public void addChosenProduct() {
        addRestriction(userRestriction.getPermittedProducts(), chosenProduct);
    }

    public void removeProduct(MaterialTechnicalResourceNodeDto product) {
        userRestriction.getPermittedProducts().remove(product);
    }

    public void createEmptyRouteNodes() {
        UserRestrictionRouteNodesDto routeNodes = UserRestrictionRouteNodesDto.builder()
                .id(UUID.randomUUID())
                .build();

        userRestriction.getPermittedRouteNodes().add(routeNodes);
    }

    public void removeRouteNodes(UserRestrictionRouteNodesDto routeNodesPair) {
        userRestriction.getPermittedRouteNodes().remove(routeNodesPair);
    }

    private <T> void addRestriction(Collection<T> restrictions, T item) {
        if (restrictions.contains(item)) {
            ToastAssistant.showError(messagesBundle.getString("selectedUserRestrictionAlreadyExists"));
        } else {
            restrictions.add(item);
        }
    }
}
