package com.icicall.lukoil.superproject.db.signingconditions;

import com.icicall.lukoil.superproject.application.singningconditions.SigningConditions;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.signingconditions.SigningCondition;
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

import static com.icicall.lukoil.superproject.db.Tables.SIGNING_CONDITIONS;
import static com.icicall.lukoil.superproject.db.signingconditions.SigningConditionsInfoView.buildCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SigningConditionsImpl implements SigningConditions {

    Jooq jooq;
    EntityManager entityManager;

    @Override
    public List<SigningCondition> getAll(@NonNull SigningConditionsSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(SIGNING_CONDITIONS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, SigningCondition.class);
    }

    @Override
    public SigningCondition get(@NonNull UUID id) {
        return entityManager.find(SigningCondition.class, id);
    }

    @Override
    public boolean isNameUsed(@NonNull UUID excludedId, @NotBlank String name) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(SIGNING_CONDITIONS)
                        .where(SIGNING_CONDITIONS.NAME.eq(name)
                                .and(SIGNING_CONDITIONS.ID.ne(excludedId))));
    }

    @Transactional
    @Override
    public void remove(@NonNull UUID id) {
        val entity = get(id);

        if (entity == null) {
            return;
        }

        entityManager.remove(entity);
    }

    @Transactional
    @Override
    public void add(SigningCondition signingCondition) {
        entityManager.merge(signingCondition);
    }
}
