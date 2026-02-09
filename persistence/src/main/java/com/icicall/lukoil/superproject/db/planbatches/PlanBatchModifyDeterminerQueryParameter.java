package com.icicall.lukoil.superproject.db.planbatches;

import com.icicall.lukoil.superproject.db.tables.PlanBatches;
import lombok.Builder;
import lombok.Value;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.SelectOnConditionStep;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.BiFunction;

@Value
@Builder
public class PlanBatchModifyDeterminerQueryParameter {
    Field<Integer> planBatchId;
    Field<UUID> transportationOrderId;
    Field<String> routeTelegramNumber;
    Field<LocalDate> routeTelegramDate;
    Condition transportationOrderJoinCondition;
    Condition transportationOrderWhereCondition;
    BiFunction<PlanBatches, SelectOnConditionStep<Record1<Integer>>, SelectOnConditionStep<Record1<Integer>>>
            shippingDocumentsJoinBuilder;
}
