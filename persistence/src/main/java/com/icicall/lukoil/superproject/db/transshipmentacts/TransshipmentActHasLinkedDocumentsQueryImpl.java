package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActHasLinkedDocumentsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static org.jooq.impl.DSL.exists;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActHasLinkedDocumentsQueryImpl implements TransshipmentActHasLinkedDocumentsQuery {
    Jooq jooq;

    @Override
    public boolean perform(UUID actId) {
        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(TRANSSHIPMENT_ACTS.ID);

        var query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .where(TRANSSHIPMENT_ACTS.ID.eq(actId)
                        .and(exists(linkedNextTransshipmentActPositions)));
        return jooq.create().fetchExists(query);
    }
}
