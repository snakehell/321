package com.icicall.lukoil.superproject.db.responsiblepersons;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.NonNull;
import lombok.val;
import org.jooq.Condition;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.AUTHORITIES;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.AUTHORITY_DOCUMENTS_COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.RESPONSIBLE_PERSONS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

class ResponsiblePersonsView {
    protected static Condition buildCondition(@NonNull ResponsiblePersonsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!CollectionUtils.isEmpty(searchCriteria.getResponsiblePersonIds())) {
            condition = condition.and(RESPONSIBLE_PERSONS.ID.in(searchCriteria.getResponsiblePersonIds()));
        }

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
                            .join(AUTHORITY_DOCUMENTS)
                                .on(AUTHORITY_DOCUMENTS.ID.eq(AUTHORITY_DOCUMENTS_COUNTERPARTIES.AUTHORITY_DOCUMENT_ID))
                            .where(AUTHORITY_DOCUMENTS_COUNTERPARTIES.COUNTERPARTY_ID.eq(
                                    searchCriteria.getCounterpartyId()))
                            .and(AUTHORITY_DOCUMENTS.AUTHORITY_ID.eq(AUTHORITIES.ID))));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPrintedFormAuthorities())) {
            List<String> printedFormAuthorities = searchCriteria.getPrintedFormAuthorities().stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(AUTHORITIES.PRINTED_FORM_AUTHORITY.in(printedFormAuthorities));
        }

        if (searchCriteria.isLoginFilled()) {
            condition = condition.and(RESPONSIBLE_PERSONS.LOGIN.isNotNull());
        }

        return condition;
    }
}
