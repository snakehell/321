package com.icicall.lukoil.superproject.application.responsiblepersons.authorities;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import lombok.NonNull;

import javax.validation.constraints.NotNull;
import java.util.Collection;

public interface AuthorityDocuments {
    Collection<AuthorityDocument> getAll(@NotNull AuthorityDocumentSearchCriteria searchCriteria);

    boolean isAuthorityExists(@NonNull AuthorityDocumentSearchCriteria searchCriteria);
}
