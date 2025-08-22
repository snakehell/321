package com.icicall.lukoil.superproject.db.transshipmentacts.deviations;

import com.icicall.lukoil.superproject.application.transshipmentacts.deviations.TransshipmentActDeviationsQuery;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDetailDto;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDeviationData;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationDto;
import com.icicall.lukoil.superproject.common.mailings.transshipmentacts.TransshipmentActDeviationType;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.TransshipmentActDeviationTypeConverter;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.ACT_ID;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.DEVIATION_TYPE;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.RESULT_DEVIATION_DATA;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.TRANSSHIPMENT_POINT_NAME;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getChangedTransshipmentActIds;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getSelectFromRecursiveQuery;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getTransshipmentActMirrorDeviations;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationsViews.getTransshipmentActPercentDeviations;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static org.jooq.impl.DSL.asterisk;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActDeviationsQueryImpl implements TransshipmentActDeviationsQuery {
    Jooq jooq;

    @Override
    public Map<TransshipmentActDeviationType, List<TransshipmentActDeviationDto>> perform(
            @NonNull LocalDateTime searchStartDate) {
        val actsWithPossibleDeviation = getChangedTransshipmentActIds(searchStartDate);

        val actsWithMirrorDeviation = getTransshipmentActMirrorDeviations(actsWithPossibleDeviation);
        val actsWithPercentDeviation = getTransshipmentActPercentDeviations(actsWithPossibleDeviation);

        Field<?>[] keys = {ACT_ID, DOCUMENT_NUMBER, DATE, TRANSSHIPMENT_POINT_NAME, DEVIATION_TYPE};
        Field<?>[] values = {RESULT_DEVIATION_DATA};

        val resultQuery = jooq.create()
                .select(asterisk())
                .from(getSelectFromRecursiveQuery(actsWithMirrorDeviation))
                .unionAll(actsWithPercentDeviation)
                .orderBy(DEVIATION_TYPE, DATE);

        val resultGroup = resultQuery.fetchGroups(keys, values);

        return convertIntoResult(resultGroup, resultQuery);
    }

    private Map<TransshipmentActDeviationType, List<TransshipmentActDeviationDto>> convertIntoResult(
            Map<Record, Result<Record>> result,
            Select<? extends Record> resultQuery) {
        TransshipmentActDeviationTypeConverter deviationTypeConverter = new TransshipmentActDeviationTypeConverter();

        return result.entrySet()
                .stream()
                .map(deviationEntry -> convertActDeviationEntry(deviationEntry, resultQuery, deviationTypeConverter))
                .collect(Collectors.groupingBy(
                        TransshipmentActDeviationDto::getDeviationType,
                        () -> new EnumMap<>(TransshipmentActDeviationType.class),
                        Collectors.toList()
                ));
    }

    private TransshipmentActDeviationDto convertActDeviationEntry(
            Map.Entry<Record, Result<Record>> actDeviationEntry,
            Select<? extends Record> resultQuery,
            TransshipmentActDeviationTypeConverter deviationTypeConverter) {
        val actInfo = actDeviationEntry.getKey();

        val actDetailsInfo = actDeviationEntry.getValue()
                .stream()
                .map(detail -> convertIntoDeviationDetail(detail, resultQuery))
                .collect(Collectors.toList());

        return new TransshipmentActDeviationDto(
                actInfo.get(resultQuery.field(DEVIATION_TYPE), deviationTypeConverter),
                actInfo.get(resultQuery.field(DOCUMENT_NUMBER)),
                DateUtils.getDateFormatter().format(actInfo.get(resultQuery.field(DATE))),
                actInfo.get(resultQuery.field(TRANSSHIPMENT_POINT_NAME)),
                actDetailsInfo
        );
    }

    private TransshipmentActDeviationDetailDto convertIntoDeviationDetail(Record record,
                                                                          Select<? extends Record> resultQuery) {
        TransshipmentActDeviationDeviationData[] deviationDataArr = record.get(
                resultQuery.field(RESULT_DEVIATION_DATA), TransshipmentActDeviationDeviationData[].class);

        return Optional.ofNullable(deviationDataArr)
                .map(Arrays::asList)
                .map(TransshipmentActDeviationDetailDto::new)
                .orElseGet(() -> new TransshipmentActDeviationDetailDto(Collections.emptyList()));
    }
}
