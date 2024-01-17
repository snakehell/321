package com.icicall.lukoil.superproject.web.userrestrictions;

import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictionService;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionElementDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionType;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestrictionsManager implements Serializable {
    final UserRestrictionService userRestrictionService;

    @Getter
    final UserRestrictionsManager.Filters filters;
    @Getter
    List<UserRestrictionDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = userRestrictionService.getAll(filters.toSearchCriteria());
    }

    public UserRestrictionDto create() {
        return UserRestrictionDto.builder()
                .build();
    }

    public UserRestrictionDto get(@NonNull String username) {
        return userRestrictionService.get(username);
    }

    public String getUserRestrictionCargoTypes(UserRestrictionDto userRestriction) {
        return userRestriction.getElements()
                .stream()
                .filter(e -> e.getType() == UserRestrictionType.CARGO_TYPE)
                .map(UserRestrictionElementDto::getValue)
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String username;

        public UserRestrictionsSearchCriteria toSearchCriteria() {
            return new UserRestrictionsSearchCriteria(username);
        }
    }
}
