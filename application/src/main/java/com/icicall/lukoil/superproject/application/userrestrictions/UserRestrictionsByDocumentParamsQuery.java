package com.icicall.lukoil.superproject.application.userrestrictions;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface UserRestrictionsByDocumentParamsQuery {
    List<String> perform(Set<UserRestrictionsDocumentParams> params, Collection<String> usernames);
}
