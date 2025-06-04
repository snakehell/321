package com.icicall.lukoil.superproject.application.responsiblepersons;

import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ResponsiblePersons {
    ResponsiblePerson save(ResponsiblePerson entity);

    ResponsiblePerson get(UUID id);

    List<PrintedFormAuthority> findPrintedFormAuthoritiesByDefault(
            Set<PrintedFormAuthority> printedFormAuthoritiesByDefault, UUID responsiblePersonIdToExclude);

    Collection<ResponsiblePerson> getAll(@NonNull ResponsiblePersonsSearchCriteria searchCriteria);

    boolean isAllResponsiblePersonsMatchCriteria(@NonNull ResponsiblePersonsSearchCriteria searchCriteria);

    Optional<ResponsiblePerson> findByLogin(String login);
}
