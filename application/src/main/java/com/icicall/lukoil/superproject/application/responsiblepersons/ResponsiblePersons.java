package com.icicall.lukoil.superproject.application.responsiblepersons;

import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ResponsiblePersons {
    ResponsiblePerson save(ResponsiblePerson entity);

    ResponsiblePerson get(UUID id);

    List<PrintedFormAuthority> findPrintedFormAuthoritiesByDefault(
            Set<PrintedFormAuthority> printedFormAuthoritiesByDefault, UUID responsiblePersonIdToExclude);
}
