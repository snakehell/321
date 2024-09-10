package com.icicall.lukoil.superproject.db.buyerrequirements;

import com.icicall.lukoil.superproject.application.buyerrequirements.BuyerRequirements;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.buyerrequirements.BuyerRequirement;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.BUYER_REQUIREMENTS;
import static com.icicall.lukoil.superproject.db.buyerrequirements.BuyerRequirementInfoView.buildCondition;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.trim;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuyerRequirementsImpl implements BuyerRequirements {

    Jooq jooq;

    EntityManager entityManager;

    @Override
    public List<BuyerRequirement> getAll(@NonNull BuyerRequirementSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select(BUYER_REQUIREMENTS.asterisk())
                .from(BUYER_REQUIREMENTS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, BuyerRequirement.class);
    }

    @Override
    public BuyerRequirement get(@NonNull UUID id) {
        return entityManager.find(BuyerRequirement.class, id);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        entityManager.remove(get(id));
    }

    @Override
    @Transactional
    public BuyerRequirement add(@NonNull BuyerRequirement buyerRequirement) {
        return entityManager.merge(buyerRequirement);
    }

    @Override
    public boolean isNameUsed(@NonNull UUID excludeId, @NotBlank String name) {
        return jooq.create()
                .fetchExists(selectOne()
                            .from(BUYER_REQUIREMENTS)
                            .where(BUYER_REQUIREMENTS.ID.ne(excludeId))
                            .and(trim(BUYER_REQUIREMENTS.NAME).eq(name.strip())));
    }
}
