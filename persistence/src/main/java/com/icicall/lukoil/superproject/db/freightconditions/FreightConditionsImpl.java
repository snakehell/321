package com.icicall.lukoil.superproject.db.freightconditions;

import com.icicall.lukoil.superproject.application.freightconditions.FreightConditions;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.freightconditions.FreightCondition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.FREIGHT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.freightconditions.FreightConditionsInfoView.buildCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightConditionsImpl implements FreightConditions {

    Jooq jooq;
    EntityManager entityManager;

    @Override
    public List<FreightCondition> getAll(@NonNull FreightConditionsSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(FREIGHT_CONDITIONS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, FreightCondition.class);
    }

    @Override
    public FreightCondition get(@NonNull UUID id) {
        return entityManager.find(FreightCondition.class, id);
    }

    @Override
    public boolean isNameUsed(@NonNull UUID excludedId, @NotBlank String name) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(FREIGHT_CONDITIONS)
                        .where(FREIGHT_CONDITIONS.NAME.eq(name)
                                .and(FREIGHT_CONDITIONS.ID.ne(excludedId))));
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        val entity = get(id);

        if (entity == null) {
            return;
        }

        entityManager.remove(entity);
    }

    @Override
    @Transactional
    public void add(FreightCondition freightCondition) {
        entityManager.merge(freightCondition);
    }
}
