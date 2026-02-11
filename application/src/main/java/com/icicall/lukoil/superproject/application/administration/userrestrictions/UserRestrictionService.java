package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsByDocumentParamsQuery;
import com.icicall.lukoil.superproject.application.userrestrictions.UserRestrictionsDocumentParams;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionDto;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestriction;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRestrictionService {
    UserRestrictions userRestrictions;
    UserRestrictionMapper mapper;
    UserRestrictionsByDocumentParamsQuery userRestrictionsByDocumentParamsQuery;

    public List<UserRestrictionDto> getAll(@NonNull UserRestrictionsSearchCriteria searchCriteria) {
        return userRestrictions.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public UserRestrictionDto get(@NonNull String username) {
        return mapper.mapToDto(userRestrictions.get(username));
    }

    @Transactional
    public UserRestriction save(UserRestrictionDto userRestriction) {
        return userRestrictions.add(mapper.mapToEntity(userRestriction));
    }

    @Transactional
    public UserRestriction ensure(@NonNull String username) {
        UserRestriction userRestriction = userRestrictions.get(username);

        if (userRestriction == null) {
            userRestriction = userRestrictions.add(new UserRestriction(username));
        }

        return userRestriction;
    }

    public Collection<String> getUsersWithRestrictions() {
        return userRestrictions.getUsersWithRestrictions();
    }

    public List<String> checkAvailableUsernames(Set<UserRestrictionsDocumentParams> params,
                                                Collection<String> usernames) {
        return userRestrictionsByDocumentParamsQuery.perform(params, usernames);
    }
}
