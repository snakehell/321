package com.icicall.lukoil.superproject.db.responsiblepersons;

import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsReportQuery;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonReportDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.PrintedFormAuthorityConverter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.AUTHORITIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.responsiblepersons.ResponsiblePersonsView.buildCondition;
import static com.icicall.lukoil.superproject.db.tables.ResponsiblePersons.RESPONSIBLE_PERSONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ResponsiblePersonsReportQueryImpl implements ResponsiblePersonsReportQuery {
    Jooq jooq;
    PrintedFormAuthorityConverter printedFormAuthorityConverter = new PrintedFormAuthorityConverter();

    @Override
    public List<ResponsiblePersonReportDto> perform(ResponsiblePersonsSearchCriteria searchCriteria) {
        return jooq.create()
                .select(RESPONSIBLE_PERSONS.ID,
                        RESPONSIBLE_PERSONS.LAST_NAME,
                        RESPONSIBLE_PERSONS.NAME,
                        RESPONSIBLE_PERSONS.MIDDLE_NAME,
                        COUNTERPARTIES.NAME,
                        RESPONSIBLE_PERSONS.PHONE,
                        RESPONSIBLE_PERSONS.EMAIL,
                        RESPONSIBLE_PERSONS.LOGIN,
                        AUTHORITIES.PRINTED_FORM_AUTHORITY,
                        AUTHORITIES.BY_DEFAULT)
                .from(RESPONSIBLE_PERSONS)
                .leftJoin(COUNTERPARTIES).on(RESPONSIBLE_PERSONS.COMPANY_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(AUTHORITIES).on(RESPONSIBLE_PERSONS.ID.eq(AUTHORITIES.RESPONSIBLE_PERSON_ID))
                .where(buildCondition(searchCriteria))
                .fetch(r -> {
                    PrintedFormAuthority printedFormAuthority = r.get(
                            AUTHORITIES.PRINTED_FORM_AUTHORITY, printedFormAuthorityConverter);

                    return ResponsiblePersonReportDto.builder()
                            .id(r.get(RESPONSIBLE_PERSONS.ID))
                            .lastName(r.get(RESPONSIBLE_PERSONS.LAST_NAME))
                            .name(r.get(RESPONSIBLE_PERSONS.NAME))
                            .middleName(r.get(RESPONSIBLE_PERSONS.MIDDLE_NAME))
                            .companyName(r.get(COUNTERPARTIES.NAME))
                            .phone(r.get(RESPONSIBLE_PERSONS.PHONE))
                            .email(r.get(RESPONSIBLE_PERSONS.EMAIL))
                            .login(r.get(RESPONSIBLE_PERSONS.LOGIN))
                            .authorityByDefault(r.get(AUTHORITIES.BY_DEFAULT))
                            .printedFormAuthority(printedFormAuthority)
                            .build();
                });
    }
}
