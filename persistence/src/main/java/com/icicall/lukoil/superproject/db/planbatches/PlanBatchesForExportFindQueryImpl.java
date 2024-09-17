package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchesForExportFindQuery;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchExportDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ReadinessStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.planbatches.PlanBatchesGeneralInfoView.getDefaultRequestStatus;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static org.jooq.impl.DSL.coalesce;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchesForExportFindQueryImpl implements PlanBatchesForExportFindQuery {
    Jooq jooq;

    @Override
    public List<PlanBatchExportDto> perform(@NonNull List<Integer> planBatchIds,
                                            List<TransferStatus> transferStatuses) {
        val transferStatusConverter = new TransferStatusConverter();
        val readinessStatusConverter = new ReadinessStatusConverter();

        val currentRequestStatus = getCurrentRequestStatus();
        val defaultStatusValues = getDefaultRequestStatus();

        val transferStatus = coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS));

        Condition condition = PLAN_BATCHES.ID.in(planBatchIds);

        if (!CollectionUtils.isEmpty(transferStatuses)) {
            List<String> transferStatusNames = transferStatuses.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(transferStatus.in(transferStatusNames));
        }

        val query = jooq.create()
                .select(PLAN_BATCHES.ID,
                        PLAN_BATCHES.INTEGRATION_VERSION,
                        PLAN_BATCHES.READINESS_STATUS,
                        transferStatus.as(STATUS))
                .from(PLAN_BATCHES)
                .outerApply(currentRequestStatus)
                .join(defaultStatusValues).on(
                        (defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(PLAN_BATCHES.READINESS_STATUS.eq(ReadinessStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(PLAN_BATCHES.READINESS_STATUS.notEqual(ReadinessStatus.DRAFT.name()))))
                .where(condition);

        return query.fetch(record -> {
            Instant integrationVersion = Optional.ofNullable(record.get(PLAN_BATCHES.INTEGRATION_VERSION))
                    .map(Timestamp::valueOf)
                    .map(Timestamp::toInstant)
                    .orElse(null);

            return new PlanBatchExportDto(
                    record.get(PLAN_BATCHES.ID),
                    integrationVersion,
                    record.get(PLAN_BATCHES.READINESS_STATUS, readinessStatusConverter),
                    record.get(STATUS, transferStatusConverter));
        });
    }
}
