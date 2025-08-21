package com.icicall.lukoil.superproject.db.unloadpoints;

import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPoints;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.UnloadPoints.UNLOAD_POINTS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UnloadPointsImpl implements UnloadPoints {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public List<UnloadPoint> getAll(UnloadPointSearchCriteria searchCriteria) {
        var query = jooq.create()
                .selectFrom(UNLOAD_POINTS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, UnloadPoint.class);
    }

    private Condition buildCondition(UnloadPointSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (!StringUtils.isBlank(searchCriteria.getNameTemplate())) {
            var likePattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(UNLOAD_POINTS.DESTINATION.likeIgnoreCase(likePattern));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(UNLOAD_POINTS.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }

    @Override
    @Transactional
    public UnloadPoint add(UnloadPoint unloadPoint) {
        return entityManager.merge(unloadPoint);
    }

    @Override
    public Optional<UnloadPoint> findByDestination(@NonNull String destination) {
        val query = jooq.create()
                .selectFrom(UNLOAD_POINTS)
                .where(UNLOAD_POINTS.DESTINATION.equalIgnoreCase(destination))
                .limit(1);

        return jooq.fetchOptional(query, UnloadPoint.class);
    }

    @Override
    public UnloadPoint get(@NonNull UUID id) {
        return entityManager.find(UnloadPoint.class, id);
    }
}
