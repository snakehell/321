package com.icicall.lukoil.superproject.application.userrestrictions;

import java.util.List;
import java.util.Set;

public interface UserRestrictionsByDocumentParamsQuery {
    List<String> perform(Set<UserRestrictionsDocumentParams> params, List<String> usernames);
}
