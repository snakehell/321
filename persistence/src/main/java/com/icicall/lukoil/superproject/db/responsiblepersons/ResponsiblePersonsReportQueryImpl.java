package com.icicall.lukoil.superproject.db.responsiblepersons;

import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsReportQuery;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonReportDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.PrintedFormAuthorityConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.AUTHORITIES;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS_COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.RESPONSIBLE_PERSONS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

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

    private Condition buildCondition(ResponsiblePersonsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());
            condition = condition.and(RESPONSIBLE_PERSONS.LAST_NAME.likeIgnoreCase(template)
                    .or(RESPONSIBLE_PERSONS.NAME.likeIgnoreCase(template))
                    .or(RESPONSIBLE_PERSONS.MIDDLE_NAME.likeIgnoreCase(template))
                    .or(RESPONSIBLE_PERSONS.LOGIN.likeIgnoreCase(template)));
        }

        if (searchCriteria.getCounterpartyId() != null) {
            condition = condition.and(exists(
                    selectOne()
                            .from(AUTHORITY_DOCUMENTS_COUNTERPARTIES)
                            .join(AUTHORITY_DOCUMENTS).on(AUTHORITY_DOCUMENTS.ID
                                    .eq(AUTHORITY_DOCUMENTS_COUNTERPARTIES.AUTHORITY_DOCUMENT_ID))
                            .where(AUTHORITY_DOCUMENTS_COUNTERPARTIES.COUNTERPARTY_ID.eq(
                                    searchCriteria.getCounterpartyId()))
                            .and(AUTHORITY_DOCUMENTS.AUTHORITY_ID.eq(AUTHORITIES.ID))));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPrintedFormAuthorities())) {
            List<String> printedFormAuthorities = searchCriteria.getPrintedFormAuthorities().stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(
                    AUTHORITIES.PRINTED_FORM_AUTHORITY.in(printedFormAuthorities));
        }

        return condition;
    }
}
