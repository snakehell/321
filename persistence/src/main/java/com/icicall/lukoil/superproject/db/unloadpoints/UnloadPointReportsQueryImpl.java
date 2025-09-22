package com.icicall.lukoil.superproject.db.unloadpoints;

import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointReportsQuery;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointReportDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.tables.UnloadPoints.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.unloadpoints.UnloadPointsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.unloadpoints.UnloadPointsInfoView.hasLinkedLoadingInstructions;
import static com.icicall.lukoil.superproject.db.unloadpoints.UnloadPointsInfoView.hasLinkedTankerloads;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.notExists;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UnloadPointReportsQueryImpl implements UnloadPointReportsQuery {

    Jooq jooq;

    @Override
    public List<UnloadPointReportDto> perform(@NonNull UnloadPointSearchCriteria searchCriteria) {
        val canBeDeleted = field("can_be_deleted", Boolean.class);
        val hasLinkedTankerloads = hasLinkedTankerloads(UNLOAD_POINTS.ID);
        val hasLinkedLoadingInstructions = hasLinkedLoadingInstructions(UNLOAD_POINTS.ID);

        val query = jooq.create()
                .select(UNLOAD_POINTS.ID,
                        UNLOAD_POINTS.DESTINATION,
                        UNLOAD_POINTS.ACTIVE,
                        field(notExists(hasLinkedLoadingInstructions)
                                .and(notExists(hasLinkedTankerloads)))
                                .as(canBeDeleted))
                .from(UNLOAD_POINTS)
                .where(buildCondition(searchCriteria))
                .orderBy(UNLOAD_POINTS.DESTINATION);

        return query.fetch(r -> UnloadPointReportDto.builder()
                .id(r.get(UNLOAD_POINTS.ID))
                .destination(r.get(UNLOAD_POINTS.DESTINATION))
                .active(r.get(UNLOAD_POINTS.ACTIVE))
                .canBeDeleted(r.get(canBeDeleted))
                .build());
    }
}
