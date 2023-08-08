package com.icicall.lukoil.superproject.db.countries;

import com.icicall.lukoil.superproject.application.countries.Countries;
import com.icicall.lukoil.superproject.common.web.countries.CountrySearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.COUNTRIES;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CountriesImpl implements Countries {
    Jooq jooq;

    @Override
    public Collection<Country> getAll(@NonNull CountrySearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(COUNTRIES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Country.class);
    }

    @Override
    public Optional<Country> findByCode(String code) {
        var query = jooq.create()
                .selectFrom(COUNTRIES)
                .where(COUNTRIES.CODE.eq(code));

        return jooq.fetchOptional(query, Country.class);
    }

    private Condition buildCondition(CountrySearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNameTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(COUNTRIES.NAME.likeIgnoreCase(template)
                    .or(COUNTRIES.ENGLISH_NAME.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(COUNTRIES.CODE.eq(searchCriteria.getCode()));
        }

        return condition;
    }
}
