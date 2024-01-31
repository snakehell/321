package com.icicall.lukoil.superproject.web.userrestrictions;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.ideal.portal.spring.core.user.UserRepresentationService;
import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static java.util.stream.Collectors.toList;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestrictionEditor implements EditorController<UserRestrictionDto> {
    final UserRestrictionService userRestrictionService;
    final UserRepresentationService userRepresentationService;

    @Getter
    List<String> availableUsernames = Collections.emptyList();

    @Getter
    boolean newEntry;

    @Getter
    UserRestrictionDto userRestriction;

    @Getter
    @Setter
    CounterpartyDto chosenProducer;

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

    public void addChosenProducer() {
        userRestriction.getPermittedProducers().add(chosenProducer);
    }

    public void removeProducer(CounterpartyDto producer) {
        userRestriction.getPermittedProducers().remove(producer);
    }
}
