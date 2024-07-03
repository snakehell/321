package com.icicall.lukoil.superproject.db.responsiblepersons;

import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersons;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.PrintedFormAuthorityConverter;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.AUTHORITIES;
import static com.icicall.lukoil.superproject.db.Tables.RESPONSIBLE_PERSONS;
import static com.icicall.lukoil.superproject.db.responsiblepersons.ResponsiblePersonsView.buildCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ResponsiblePersonsImpl implements ResponsiblePersons {

    Jooq jooq;
    EntityManager em;
    PrintedFormAuthorityConverter printedFormAuthorityConverter = new PrintedFormAuthorityConverter();

    @Override
    public Collection<ResponsiblePerson> getAll(@NonNull ResponsiblePersonsSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(RESPONSIBLE_PERSONS)
                .leftJoin(AUTHORITIES)
                    .on(AUTHORITIES.RESPONSIBLE_PERSON_ID.eq(RESPONSIBLE_PERSONS.ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, ResponsiblePerson.class);
    }

    @Override
    @Transactional
    public ResponsiblePerson save(ResponsiblePerson entity) {
        return em.merge(entity);
    }

    @Override
    public ResponsiblePerson get(UUID id) {
        return em.find(ResponsiblePerson.class, id);
    }

    @Override
    public Optional<ResponsiblePerson> findByLogin(String login) {
        val query = jooq.create()
                .selectFrom(RESPONSIBLE_PERSONS)
                .where(RESPONSIBLE_PERSONS.LOGIN.eq(login));

        return jooq.fetchOptional(query, ResponsiblePerson.class);
    }

    @Override
    public List<PrintedFormAuthority> findPrintedFormAuthoritiesByDefault(
            Set<PrintedFormAuthority> printedFormAuthoritiesByDefault, UUID responsiblePersonIdToExclude) {

        List<String> printedFormAuthorities = printedFormAuthoritiesByDefault.stream()
                .map(Enum::name)
                .collect(Collectors.toList());

        Condition condition = AUTHORITIES.BY_DEFAULT.isTrue()
                .and(AUTHORITIES.PRINTED_FORM_AUTHORITY.in(printedFormAuthorities));

        if (responsiblePersonIdToExclude != null) {
            condition = condition.and(RESPONSIBLE_PERSONS.ID.notEqual(responsiblePersonIdToExclude));
        }

        return jooq.create()
                .select(AUTHORITIES.PRINTED_FORM_AUTHORITY)
                .from(AUTHORITIES)
                .join(RESPONSIBLE_PERSONS).on(RESPONSIBLE_PERSONS.ID.eq(AUTHORITIES.RESPONSIBLE_PERSON_ID))
                .where(condition)
                .fetch(r -> r.get(AUTHORITIES.PRINTED_FORM_AUTHORITY, printedFormAuthorityConverter));
    }
}
