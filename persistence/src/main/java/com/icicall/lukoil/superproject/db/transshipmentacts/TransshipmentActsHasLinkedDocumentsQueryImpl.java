package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsHasLinkedDocumentsQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.getLinkedNextTransshipmentActPositions;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedShortageAllocationsView.getLinkedShortageAllocations;
import static org.jooq.impl.DSL.exists;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsHasLinkedDocumentsQueryImpl implements TransshipmentActsHasLinkedDocumentsQuery {
    Jooq jooq;

    @Override
    public boolean perform(@NotEmpty List<UUID> actIds) {
        val linkedNextTransshipmentActPositions = getLinkedNextTransshipmentActPositions(TRANSSHIPMENT_ACTS.ID);
        val linkedShortageAllocations = getLinkedShortageAllocations(TRANSSHIPMENT_ACTS.ID);

        var query = jooq.create()
                .select()
                .from(TRANSSHIPMENT_ACTS)
                .where(TRANSSHIPMENT_ACTS.ID.in(actIds)
                        .and(exists(linkedNextTransshipmentActPositions)
                                .or(exists(linkedShortageAllocations))));
        return jooq.create().fetchExists(query);
    }
}
