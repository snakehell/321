package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositions;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadPosition;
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
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Constants.TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.COUNT;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.localDate;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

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
     * @return Позиция номинации.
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

        LocalDate date = searchCriteria.getDate();
        if (date != null) {
            condition = condition.and(buildDateCondition(date));
        }

        if (searchCriteria.getReadinessStatus() != null) {
            condition = condition.and(TANKERLOADS.READINESS_STATUS.eq(searchCriteria.getReadinessStatus().name()));
        }

        if (searchCriteria.getMaterialId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMaterialId()));
        }

        List<Integer> planBatchIds = searchCriteria.getPlanBatchIds()
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(planBatchIds)) {
            condition = condition.and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.in(planBatchIds));
        }

        if (searchCriteria.getTankerId() != null) {
            condition = condition.and(TANKERLOADS.TANKER_ID.eq(searchCriteria.getTankerId()));
        }

        if (searchCriteria.getTransshipmentPointId() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getTransshipmentPointId()));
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

        if (searchCriteria.isOnlyActive()) {
            condition = condition.andNot(TANKERLOAD_POSITIONS.DELETED);
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }

        return condition;
    }

    private Condition buildCondition(@NonNull TransshipmentActDto transshipmentAct) {
        Condition condition = TANKERLOADS.READINESS_STATUS.eq(ReadinessStatus.COMPLETE.name())
                .and(TANKERLOAD_POSITIONS.DELETED.isFalse())
                .and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(transshipmentAct.getShipmentCondition().getId()));

        if (transshipmentAct.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(transshipmentAct.getCargoType().name()));
        }

        if (transshipmentAct.getMaterial() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(transshipmentAct.getMaterial().getId()));
        }

        if (transshipmentAct.getDate() != null) {
            condition = condition.and(buildDateCondition(transshipmentAct.getDate()));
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

    private Condition buildDateCondition(LocalDate date) {
        LocalDate month = date.withDayOfMonth(1);

        return (TANKERLOADS.TRANSFERRING.isFalse()
                .and(TANKERLOADS.SHIPPING_DATE_SINCE.ge(date.minusDays(TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS)))
                .and(TANKERLOADS.SHIPPING_DATE_SINCE.le(date.plusDays(TANKERLOAD_SINCE_DATE_SEARCH_RANGE_IN_DAYS))))
                .or(TANKERLOADS.TRANSFERRING.isTrue()
                        .and(TANKERLOADS.PLAN_BATCH_SINCE.le(month))
                        .and(TANKERLOADS.PLAN_BATCH_TILL.ge(month)));
    }

    @Override
    public Optional<TankerloadPosition> findTankerloadPosition(@NonNull TransshipmentActDto transshipmentAct) {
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

    @Override
    public Set<TankerloadPosition> getPositionsByTransshipmentAct(@NonNull UUID actId) {
        val query = jooq.create()
                .select()
                .from(TANKERLOAD_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId));
        return new HashSet<>(jooq.fetch(query, TankerloadPosition.class));
    }

    @Override
    public boolean hasLinkedTransshipmentActPositions(@NonNull List<UUID> tankerloadPositionIds) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(TANKERLOAD_POSITIONS)
                        .join(TRANSSHIPMENT_ACT_POSITIONS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                        .where(TANKERLOAD_POSITIONS.ID.in(tankerloadPositionIds))
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED));
    }

    @Override
    public Set<UUID> getTankerloadPositionIdsWithLinkedTransshipmentActPositions(
            @NonNull List<UUID> tankerloadPositionIds) {
        val query = jooq.create()
                .selectDistinct(TANKERLOAD_POSITIONS.ID)
                .from(TANKERLOAD_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .where(TANKERLOAD_POSITIONS.ID.in(tankerloadPositionIds)
                        .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED));

        return new HashSet<>(query.fetch(TANKERLOAD_POSITIONS.ID, UUID.class));
    }

    /**
     * Находит подходящие ID позиций номинаций для автоматического привязывания новых позиций номинаций
     * к плановой партии из редактора ПП.
     *
     * @param searchCriteria критерии поиска подходящих позиций
     * @return Мапа, где ключ - ID номинации, значение - список DTO подходящих позиций
     */
    @Override
    public Map<UUID, List<TankerloadPositionDto>> findSuitableTankerloadPositionIdsForAutoBinding(
            @NonNull TankerloadPositionsSearchCriteria searchCriteria) {

        val query = jooq.create()
                .select(TANKERLOAD_POSITIONS.TANKERLOAD_ID,
                        TANKERLOAD_POSITIONS.ID,
                        TANKERLOAD_POSITIONS.SALES_CONTRACT_ID)
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMaterialId())
                        .andNot(TANKERLOAD_POSITIONS.DELETED)
                        .and(TANKERLOAD_POSITIONS.TANKERLOAD_ID.in(searchCriteria.getTankerloadIds()))
                        .and(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.isNull())
                        .andNotExists(selectOne()
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .where(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)))
                .orderBy(TANKERLOAD_POSITIONS.TANKERLOAD_ID, TANKERLOAD_POSITIONS.NET_VOLUME);

        return query.fetch()
                .stream()
                .collect(Collectors.groupingBy(r -> r.get(TANKERLOAD_POSITIONS.TANKERLOAD_ID),
                        Collectors.mapping(this::buildTankerloadPosition, Collectors.toList())));
    }

    private TankerloadPositionDto buildTankerloadPosition(Record r) {
        UUID salesContractId = r.get(TANKERLOAD_POSITIONS.SALES_CONTRACT_ID);

        ContractDto salesContract = null;
        if (salesContractId != null) {
            salesContract = ContractDto.builder()
                    .id(salesContractId)
                    .build();
        }

        return TankerloadPositionDto.builder()
                .id(r.get(TANKERLOAD_POSITIONS.ID))
                .salesContract(salesContract)
                .build();
    }
}
