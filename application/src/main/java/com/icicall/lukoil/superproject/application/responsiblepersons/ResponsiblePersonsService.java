package com.icicall.lukoil.superproject.application.responsiblepersons;

import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonReportDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ResponsiblePersonsService {
    ResponsiblePersons responsiblePersons;
    ResponsiblePersonsMapper mapper;
    ResponsiblePersonsReportQuery reportQuery;

    public List<ResponsiblePersonReportDto> getReports(@NonNull ResponsiblePersonsSearchCriteria searchCriteria) {
        return reportQuery.perform(searchCriteria);
    }

    public List<ResponsiblePersonDto> getAll(@NonNull ResponsiblePersonsSearchCriteria searchCriteria) {
        return responsiblePersons.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public boolean isAllResponsiblePersonsMatchCriteria(@NonNull Collection<ResponsiblePersonDto> responsiblePersons,
                                                        @NonNull PrintedFormAuthority printedFormAuthority,
                                                        boolean loginFilled) {

        if (responsiblePersons.isEmpty()) {
            return false;
        }

        val responsiblePersonIds = responsiblePersons.stream()
                .map(ResponsiblePersonDto::getId)
                .collect(Collectors.toSet());

        val responsiblePersonsSearchCriteria = ResponsiblePersonsSearchCriteria.builder()
                .responsiblePersonIds(responsiblePersonIds)
                .printedFormAuthority(printedFormAuthority)
                .loginFilled(loginFilled)
                .build();

        return this.responsiblePersons.isAllResponsiblePersonsMatchCriteria(responsiblePersonsSearchCriteria);
    }

    public Optional<ResponsiblePersonDto> findByLogin(String login) {
        return responsiblePersons.findByLogin(login)
                .map(mapper::mapToDto);
    }

    @Transactional
    public ResponsiblePerson save(ResponsiblePersonDto responsiblePerson) {
        return responsiblePersons.save(mapper.mapToEntity(responsiblePerson));
    }

    public ResponsiblePersonDto get(UUID id) {
        return mapper.mapToDto(responsiblePersons.get(id));
    }

    public List<PrintedFormAuthority> findPrintedFormAuthoritiesByDefault(
            Set<PrintedFormAuthority> printedFormAuthoritiesByDefault, UUID responsiblePersonIdToExclude) {

        return responsiblePersons.findPrintedFormAuthoritiesByDefault(
                printedFormAuthoritiesByDefault, responsiblePersonIdToExclude);
    }
}
