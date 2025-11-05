package com.icicall.lukoil.superproject.db.unloadpoints;

import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPoints;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.unloadpoints.UnloadPoint;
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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.UnloadPoints.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.unloadpoints.UnloadPointsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.unloadpoints.UnloadPointsInfoView.hasLinkedLoadingInstructions;
import static com.icicall.lukoil.superproject.db.unloadpoints.UnloadPointsInfoView.hasLinkedTankerloads;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;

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

    @Override
    @Transactional
    public UnloadPoint add(UnloadPoint unloadPoint) {
        return entityManager.merge(unloadPoint);
    }

    @Override
    public Optional<UnloadPoint> findByDestination(@NonNull String destination) {
        val query = jooq.create()
                .selectFrom(UNLOAD_POINTS)
                .where(UNLOAD_POINTS.DESTINATION.eq(destination))
                .limit(1);

        return jooq.fetchOptional(query, UnloadPoint.class);
    }

    @Override
    public UnloadPoint get(@NonNull UUID id) {
        return entityManager.find(UnloadPoint.class, id);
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
    public boolean isDestinationExists(@NonNull UUID excludedId, @NotBlank String destination) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(UNLOAD_POINTS)
                        .where(UNLOAD_POINTS.ID.ne(excludedId))
                        .and(UNLOAD_POINTS.DESTINATION.eq(destination)));
    }

    @Override
    public boolean hasLinkedDocuments(@NonNull UUID id) {
        val hasLinkedTankerloads = hasLinkedTankerloads(UNLOAD_POINTS.ID);
        val hasLinkedLoadingInstructions = hasLinkedLoadingInstructions(UNLOAD_POINTS.ID);

        var query = jooq.create()
                .selectOne()
                .from(UNLOAD_POINTS)
                .where(UNLOAD_POINTS.ID.eq(id)
                        .and(exists(hasLinkedTankerloads)
                                .or(exists(hasLinkedLoadingInstructions))));

        return jooq.create().fetchExists(query);
    }

    @Override
    public boolean isAnyUnloadPointInactive(@NonNull Set<UUID> ids) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(UNLOAD_POINTS)
                        .where(UNLOAD_POINTS.ID.in(ids)
                                .and(UNLOAD_POINTS.ACTIVE.eq(false))));
    }
}
