package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Constants.TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.COUNT;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.localDate;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadPositionsImpl implements TankerloadPositions {

    EntityManager entityManager;
    Jooq jooq;

    @Override
    @Transactional
    public TankerloadPosition add(TankerloadPosition tankerload) {
        return entityManager.merge(tankerload);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        val entity = entityManager.find(TankerloadPosition.class, id);

        if (entity == null) {
            return;
        }

        entityManager.remove(entity);
    }

    @Override
    public List<TankerloadPosition> getAll(@NonNull TankerloadPositionsSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(TANKERLOAD_POSITIONS)
                .join(TANKERLOADS)
                .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .leftJoin(TANKERS)
                .on(TANKERS.ID.eq(TANKERLOADS.TANKER_ID))
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, TankerloadPosition.class);
    }

    /**
     * Запрос для поиска подходящей Позиции танкерной номинации в позиции Первичного документа. <br>
     * - Если в результирующей выборке только одна позиция номинации -> возвращает ее. <br>
     * - Если в результирующей выборке больше одной позиции номинации -> возвращает позицию c
     * currentTankerloadPositionId, если такая имеется в результирующей выборке
     *
     * @param searchCriteria Условия поиска
     * @return               Позиция номинации.
     */
    @Override
    public Optional<TankerloadPosition> getSuitableTankerloadPosition(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria) {

        val tankerloadPositionIds = buildFilteredTankerloadPositionIds(searchCriteria);

        Condition condition = tankerloadPositionIds.field(COUNT).le(1);

        UUID currentTankerloadPositionId = searchCriteria.getCurrentTankerloadPositionId();
        if (currentTankerloadPositionId != null) {
            condition = condition.or(TANKERLOAD_POSITIONS.ID.eq(currentTankerloadPositionId));
        }

        val query = jooq.create()
                .select(TANKERLOAD_POSITIONS.asterisk())
                .from(TANKERLOAD_POSITIONS)
                .join(tankerloadPositionIds)
                .on(tankerloadPositionIds.field(ID).eq(TANKERLOAD_POSITIONS.ID))
                .where(condition);

        if (currentTankerloadPositionId != null) {
            query.orderBy(TANKERLOAD_POSITIONS.ID.sortAsc(currentTankerloadPositionId));
            query.limit(1);
        }

        return jooq.fetchOptional(query, TankerloadPosition.class);
    }

    private Select<? extends Record> buildFilteredTankerloadPositionIds(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria) {
        return select(TANKERLOAD_POSITIONS.ID.as(ID), count().over().as(COUNT))
                .from(TANKERLOAD_POSITIONS)
                .join(TANKERLOADS)
                .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .leftJoin(TANKERS)
                .on(TANKERS.ID.eq(TANKERLOADS.TANKER_ID))
                .where(buildCondition(searchCriteria));
    }

    private Condition buildCondition(@NonNull TankerloadPositionsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        LocalDate dateSince = searchCriteria.getDateSince();
        if (dateSince != null) {
            condition = condition.and(TANKERLOADS.SHIPPING_DATE_SINCE.ge(dateSince));
        }

        LocalDate dateTill = searchCriteria.getDateTill();
        if (dateTill != null) {
            condition = condition.and(TANKERLOADS.SHIPPING_DATE_SINCE.le(dateTill));
        }

        if (searchCriteria.getMaterial() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMaterial().getId()));
        }

        if (searchCriteria.getPlanBatchId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(searchCriteria.getPlanBatchId()));
        }

        if (searchCriteria.getTanker() != null) {
            condition = condition.and(TANKERLOADS.TANKER_ID.eq(searchCriteria.getTanker().getId()));
        }

        if (searchCriteria.getTransshipmentPoint() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(
                    searchCriteria.getTransshipmentPoint().getId()));
        }

        if (searchCriteria.getInitial() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.INITIAL.eq(searchCriteria.getInitial()));
        }

        if (searchCriteria.getTankerloadId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(searchCriteria.getTankerloadId()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getDraft() != null) {
            condition = condition.and(TANKERS.DRAFT.eq(searchCriteria.getDraft()));
        }

        return condition;
    }

    private Condition buildCondition(@NonNull TransshipmentAct transshipmentAct) {
        Condition condition = noCondition();

        if (transshipmentAct.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(transshipmentAct.getCargoType().name()));
        }

        if (transshipmentAct.getMaterial() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(transshipmentAct.getMaterial().getId()));
        }

        if (transshipmentAct.getDate() != null) {
            LocalDate dateSince = transshipmentAct.getDate().minusDays(TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS);
            LocalDate dateTill = transshipmentAct.getDate().plusDays(TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS);

            condition = condition.and(TANKERLOADS.SHIPPING_DATE_SINCE.ge(dateSince))
                    .and(TANKERLOADS.SHIPPING_DATE_SINCE.le(dateTill));
        }

        if (transshipmentAct.getTransshipmentPoint() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(
                    transshipmentAct.getTransshipmentPoint().getId()));
        }

        if (transshipmentAct.getTanker() != null) {
            condition = condition.and(TANKERLOADS.TANKER_ID.eq(transshipmentAct.getTanker().getId()));
        }

        return condition;
    }

    @Override
    public Optional<TankerloadPosition> findTankerloadPosition(@NonNull TransshipmentAct transshipmentAct) {
        val query = jooq.create()
                .select()
                .from(TANKERLOAD_POSITIONS)
                .join(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .leftJoin(TANKERS)
                    .on(TANKERS.ID.eq(TANKERLOADS.TANKER_ID))
                .where(buildCondition(transshipmentAct))
                .orderBy(
                        DSL.abs(TANKERLOADS.SHIPPING_DATE_SINCE.subtract(localDate(transshipmentAct.getDate()))
                                .cast(Integer.class)),
                        DSL.abs(TANKERLOAD_POSITIONS.NET_VOLUME.subtract(transshipmentAct.getAmount().getValue()))
                )
                .limit(1);
        return jooq.fetchOptional(query, TankerloadPosition.class);
    }
}
