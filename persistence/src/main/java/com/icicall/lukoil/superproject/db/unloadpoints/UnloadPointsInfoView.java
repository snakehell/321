package com.icicall.lukoil.superproject.db.unloadpoints;

import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.util.CollectionUtils;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.LoadingInstructionUnloadPoints.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.tables.Tankerloads.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.tables.UnloadPoints.UNLOAD_POINTS;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class UnloadPointsInfoView {

    static Select<? extends Record> hasLinkedTankerloads(@NonNull Field<UUID> unloadPointId) {
        return selectOne()
                .from(TANKERLOADS)
                .where(TANKERLOADS.UNLOAD_POINT_ID.eq(unloadPointId));
    }

    static Select<? extends Record> hasLinkedLoadingInstructions(@NonNull Field<UUID> unloadPointId) {
        return selectOne()
                .from(LOADING_INSTRUCTION_UNLOAD_POINTS)
                .where(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(unloadPointId));
    }

    static Condition buildCondition(@NonNull UnloadPointSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!StringUtils.isBlank(searchCriteria.getNameTemplate())) {
            var likePattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(UNLOAD_POINTS.DESTINATION.likeIgnoreCase(likePattern));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(UNLOAD_POINTS.ID.in(searchCriteria.getIds()));
        }

        if (searchCriteria.isOnlyActive()) {
            condition = condition.and(UNLOAD_POINTS.ACTIVE);
        }

        return condition;
    }
}
