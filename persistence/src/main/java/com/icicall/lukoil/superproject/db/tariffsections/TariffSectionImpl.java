package com.icicall.lukoil.superproject.db.tariffsections;

import com.icicall.lukoil.superproject.application.tariffsections.TariffSections;
import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.TariffSections.TARIFF_SECTIONS;
import static org.jooq.impl.DSL.noCondition;

@Component
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionImpl implements TariffSections {

    EntityManager em;
    Jooq jooq;

    @Override
    public Collection<TariffSection> getAll(@NonNull SearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(TARIFF_SECTIONS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, TariffSection.class);
    }

    private Condition buildCondition(SearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());

            condition = condition.and(TARIFF_SECTIONS.NAME.likeIgnoreCase(template));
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
}
