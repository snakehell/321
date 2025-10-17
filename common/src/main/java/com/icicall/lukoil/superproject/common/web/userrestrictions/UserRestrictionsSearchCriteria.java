package com.icicall.lukoil.superproject.common.web.userrestrictions;

import lombok.Value;

@Value
public class UserRestrictionsSearchCriteria {
    String username;
    UserRestrictionType typePresence;
}
