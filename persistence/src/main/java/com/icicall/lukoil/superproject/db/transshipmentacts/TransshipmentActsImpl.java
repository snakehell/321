package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotEmpty;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static org.jooq.impl.DSL.selectDistinct;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsImpl implements TransshipmentActs {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<TransshipmentAct> get(@NotEmpty Collection<UUID> ids) {
        val query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .where(TRANSSHIPMENT_ACTS.ID.in(ids));
        return jooq.fetch(query, TransshipmentAct.class);
    }

    @Override
    public Collection<TransshipmentActPosition> getPositions(Collection<UUID> ids) {
        val query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE.in(
                        selectDistinct(TRANSSHIPMENT_ACT_POSITIONS.EXTERNAL_CODE)
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.in(ids))
                ));
        return jooq.fetch(query, TransshipmentActPosition.class);
    }

    @Override
    public TransshipmentActPosition getPosition(UUID id) {
        return entityManager.find(TransshipmentActPosition.class, id);
    }

    @Override
    @Transactional
    public TransshipmentActPosition add(TransshipmentActPosition position) {
        return entityManager.merge(position);
    }
}
