package com.icicall.lukoil.superproject.db.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.application.transshipmentacts.deviations.TransshipmentActDeviationsQuery;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviation;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDetail;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.TransshipmentActDeviationTypeConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType.MIRROR;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.ACT_ID;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.DEVIATION_TYPE;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.NUMBER;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.POSITION_VOLUME;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.RESULT_POSITION_VOLUMES;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.RESULT_VEHICLE_NUMBERS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.ROW_NUM;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.SHIPMENT_VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getChangedTransshipmentActIds;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getTransshipmentActMirrorDeviations;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getTransshipmentActPercentDeviations;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DATE;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.withRecursive;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActDeviationsQueryImpl implements TransshipmentActDeviationsQuery {
    Jooq jooq;

    @Override
    public Map<TransshipmentActDeviationType, List<TransshipmentActDeviation>> perform(
            @NonNull LocalDateTime searchStartDate) {
        val actsWithPossibleDeviation = getChangedTransshipmentActIds(searchStartDate);

        val actsWithMirrorDeviation = getTransshipmentActMirrorDeviations(actsWithPossibleDeviation);
        val actsWithPercentDeviation = getTransshipmentActPercentDeviations(actsWithPossibleDeviation);

        Field<?>[] keys = {ACT_ID, NUMBER, DATE, DEVIATION_TYPE};
        Field<?>[] values = {RESULT_VEHICLE_NUMBERS, RESULT_POSITION_VOLUMES};

        val resultQuery = jooq.create()
                .select(asterisk())
                .from(getSelectFromRecursiveQuery(actsWithMirrorDeviation))
                .unionAll(actsWithPercentDeviation)
                .orderBy(DEVIATION_TYPE, DATE);

        val resultGroup = resultQuery.fetchGroups(keys, values);

        return convertIntoResult(resultGroup, resultQuery);
    }

    private Select<? extends Record> getSelectFromRecursiveQuery(CommonTableExpression<? extends Record> deviations) {
        Field<String> groupedVehicleNumbers = field("string_agg(distinct {0}, ', ')",
                String.class,
                deviations.field(SHIPMENT_VEHICLE_NUMBER));

        Field<String> groupedPositionVolumes = field("string_agg(distinct replace({0}, '.', ','), ' ')",
                String.class,
                deviations.field(POSITION_VOLUME).cast(String.class));

        val groupedDeviationResults = select(
                deviations.field(ACT_ID),
                deviations.field(NUMBER),
                deviations.field(DATE),
                groupedVehicleNumbers.as(RESULT_VEHICLE_NUMBERS),
                groupedPositionVolumes.as(RESULT_POSITION_VOLUMES),
                inline(MIRROR.name()).as(DEVIATION_TYPE))
                .from(deviations)
                .groupBy(deviations.field(ACT_ID),
                        deviations.field(NUMBER),
                        deviations.field(DATE),
                        deviations.field(ROW_NUM));

        return withRecursive(deviations)
                .select(asterisk())
                .from(groupedDeviationResults)
                .groupBy(groupedDeviationResults.field(ACT_ID),
                        groupedDeviationResults.field(NUMBER),
                        groupedDeviationResults.field(DATE),
                        groupedDeviationResults.field(RESULT_VEHICLE_NUMBERS),
                        groupedDeviationResults.field(RESULT_POSITION_VOLUMES),
                        groupedDeviationResults.field(DEVIATION_TYPE));
    }

    private Map<TransshipmentActDeviationType, List<TransshipmentActDeviation>> convertIntoResult(
            Map<Record, Result<Record>> result,
            Select<? extends Record> resultQuery) {
        TransshipmentActDeviationTypeConverter deviationTypeConverter = new TransshipmentActDeviationTypeConverter();

        return result.entrySet()
                .stream()
                .map(deviationEntry -> convertActDeviationEntry(deviationEntry, resultQuery, deviationTypeConverter))
                .collect(Collectors.groupingBy(TransshipmentActDeviation::getDeviationType));
    }

    private TransshipmentActDeviation convertActDeviationEntry(
            Map.Entry<Record, Result<Record>> actDeviationEntry,
            Select<? extends Record> resultQuery,
            TransshipmentActDeviationTypeConverter deviationTypeConverter) {
        val actInfo = actDeviationEntry.getKey();

        val actDetailsInfo = actDeviationEntry.getValue()
                .stream()
                .map(detail -> convertIntoDeviationDetail(detail, resultQuery))
                .collect(Collectors.toList());

        return new TransshipmentActDeviation(
                actInfo.get(resultQuery.field(DEVIATION_TYPE), deviationTypeConverter),
                actInfo.get(resultQuery.field(NUMBER)),
                DateUtils.getDateFormatter().format(actInfo.get(resultQuery.field(DATE))),
                actDetailsInfo
        );
    }

    private TransshipmentActDeviationDetail convertIntoDeviationDetail(Record record,
                                                                       Select<? extends Record> resultQuery) {
        return new TransshipmentActDeviationDetail(
                record.get(resultQuery.field(RESULT_VEHICLE_NUMBERS)),
                record.get(resultQuery.field(RESULT_POSITION_VOLUMES))
        );
    }
}
