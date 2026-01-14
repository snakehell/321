package com.icicall.lukoil.superproject.db.tariffsections;

import com.icicall.lukoil.superproject.application.tariffsections.TariffSections;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.tables.TariffSections.TARIFF_SECTIONS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionsImpl implements TariffSections {

    EntityManager em;
    Jooq jooq;

    @Override
    public Collection<TariffSection> getForChooser(@NonNull TariffSectionSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(TARIFF_SECTIONS)
                .join(COUNTERPARTIES).on(COUNTERPARTIES.ID.eq(TARIFF_SECTIONS.SERVICE_PROVIDER_ID))
                .where(buildConditionForChooser(searchCriteria));

        return jooq.fetch(query, TariffSection.class);
    }

    private Condition buildConditionForChooser(TariffSectionSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTariffSectionName())) {
            val tariffSectionName = QueryUtils.getPatternToLikeCondition(searchCriteria.getTariffSectionName());
            condition = condition.and(TARIFF_SECTIONS.NAME.likeIgnoreCase(tariffSectionName));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(TARIFF_SECTIONS.CODE.eq(searchCriteria.getCode()));
        }

        if (StringUtils.hasText(searchCriteria.getServiceProviderName())) {
            val counterpartyName = QueryUtils.getPatternToLikeCondition(searchCriteria.getServiceProviderName());
            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(counterpartyName));
        }

        if (searchCriteria.getActive() != null) {
            condition = condition.and(TARIFF_SECTIONS.ACTIVE.eq(searchCriteria.getActive()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TARIFF_SECTIONS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getExcludedTariffSections())) {
            condition = condition.and(TARIFF_SECTIONS.ID.notIn(searchCriteria.getExcludedTariffSections()));
        }

        return condition;
    }

    @Override
    public TariffSection get(@NonNull UUID id) {
        return em.find(TariffSection.class, id);
    }

    @Override
    @Transactional
    public TariffSection add(TariffSection tariffSection) {
        return em.merge(tariffSection);
    }

    @Override
    public Optional<TariffSection> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(TARIFF_SECTIONS)
                .where(TARIFF_SECTIONS.CODE.eq(code));

        return jooq.fetchOptional(query, TariffSection.class);
    }
}
