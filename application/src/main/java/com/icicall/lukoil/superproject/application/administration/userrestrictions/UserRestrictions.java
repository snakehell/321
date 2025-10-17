package com.icicall.lukoil.superproject.application.administration.userrestrictions;

import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestriction;
import lombok.NonNull;

import java.util.Collection;

public interface UserRestrictions {

    Collection<UserRestriction> getAll(@NonNull UserRestrictionsSearchCriteria searchCriteria);

    Collection<String> getUsersWithRestrictions();

    UserRestriction get(@NonNull String username);

    UserRestriction add(UserRestriction userRestriction);

    boolean isRestrictionExists(@NonNull UserRestrictionsSearchCriteria searchCriteria);
}
