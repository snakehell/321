package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchTankerloadPositionContractDifferenceQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchTankerloadPositionContractDifferenceQueryImpl
        implements PlanBatchTankerloadPositionContractDifferenceQuery {
    Jooq jooq;

    /**
     * Метод позволяет получить ID плановых партий у которых контракт в позициях номинаций отличается
     * от переданного в параметре {@code contractId}.
     * @param tankerloadIds ID Танкерных номинаций
     * @param planBatchId ID Плановой партии
     * @param contractId ID контракта
     * @return Список ID плановых партий у которых отличается контракт
     */
    @Override
    public List<Integer> perform(@NonNull Collection<UUID> tankerloadIds,
                                 @NonNull Integer planBatchId,
                                 UUID contractId) {
        val query = jooq.create()
                .selectDistinct(TANKERLOAD_POSITIONS.PLAN_BATCH_ID)
                .from(TANKERLOAD_POSITIONS)
                .join(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TANKERLOAD_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(CONTRACTS)
                    .on(CONTRACTS.ID.eq(PLAN_BATCHES.SALES_CONTRACT_ID))
                .where(TANKERLOADS.ID.in(tankerloadIds)
                        .and(TANKERLOAD_POSITIONS.DELETED.isFalse())
                        .and(PLAN_BATCHES.ID.notEqual(planBatchId))
                        .and(PLAN_BATCHES.DELETED.isFalse())
                        .and(CONTRACTS.ID.isDistinctFrom(contractId)));

        return query.fetch(TANKERLOAD_POSITIONS.PLAN_BATCH_ID);
    }
}
