package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.RiverloadsPrintedFormQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadPrintedForm;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.VettingInspectionStatusConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_COMMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.tankerloads.RiverloadsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static org.jooq.impl.DSL.coalesce;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RiverloadsPrintedFormQueryImpl implements RiverloadsPrintedFormQuery {
    Jooq jooq;

    @Override
    public List<RiverloadPrintedForm> perform(@NonNull RiverloadSearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val vettingInspectionStatusConverter = new VettingInspectionStatusConverter();
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, TANKERLOADS.SHIPPING_DATE);

        val query = jooq.create()
                .select(TANKERLOADS.ID,
                        TANKERLOADS.PLAN_BATCH_SINCE,
                        ROUTE_NODES.ID,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.APPROACH_DATE,
                        TANKERLOADS.SHIPPING_DATE,
                        TANKERLOADS.DELETED,
                        TANKERLOADS.VETTING_INSPECTION_STATUS,
                        TANKERLOADS.BERTH,
                        TANKERS.ID,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        coalesce(TANKERLOAD_POSITIONS.NET_VOLUME, BigDecimal.ZERO).as(NET_MASS_IN_TONS),
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        TANKERLOAD_POSITIONS.ID,
                        TANKERLOAD_POSITIONS.DELETED,
                        TANKERLOAD_COMMENTS.COMMENT)
                .from(TANKERLOADS)
                .join(availableCargoTypes)
                    .on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .join(ROUTE_NODES)
                    .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(TANKERS)
                    .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .leftJoin(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(TANKERLOAD_COMMENTS)
                    .on(TANKERLOAD_COMMENTS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria))
                .orderBy(TANKERLOADS.PLAN_BATCH_SINCE,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.BERTH,
                        TANKERLOADS.SHIPPING_DATE,
                        TANKERLOADS.APPROACH_DATE);

        Field<?>[] keys = {
                TANKERLOADS.PLAN_BATCH_SINCE,
                TANKERLOADS.BERTH,
                ROUTE_NODES.ID,
                ROUTE_NODES.NAME
        };

        Field<?>[] values = {
                TANKERLOADS.ID,
                TANKERLOADS.APPROACH_DATE,
                TANKERLOADS.SHIPPING_DATE,
                TANKERLOADS.DELETED,
                TANKERLOADS.VETTING_INSPECTION_STATUS,
                TANKERS.ID,
                TANKERS.IMO,
                TANKERS.MMSI,
                TANKER_NAME_ENGLISH,
                NET_MASS_IN_TONS,
                MATERIAL_TECHNICAL_RESOURCES.NAME,
                TANKERLOAD_POSITIONS.ID,
                TANKERLOAD_POSITIONS.DELETED,
                TANKERLOAD_COMMENTS.COMMENT
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(row -> convert(row, vettingInspectionStatusConverter))
                .toList();
    }

    private RiverloadPrintedForm convert(Map.Entry<Record, Result<Record>> row,
                                         VettingInspectionStatusConverter vettingInspectionStatusConverter) {

        Record key = row.getKey();

        Map<UUID, List<Record>> groupedByRiverload = row.getValue().stream()
                .collect(Collectors.groupingBy(
                        r -> r.get(TANKERLOADS.ID),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<RiverloadPrintedForm.RiverloadPrintedFormItem> items = new ArrayList<>();
        for (Map.Entry<UUID, List<Record>> entry : groupedByRiverload.entrySet()) {
            List<Record> riverloadRecords = entry.getValue();
            Record firstRecord = riverloadRecords.get(0);

            RiverloadPrintedForm.RiverloadPrintedFormItem item = buildItem(
                    firstRecord, riverloadRecords, vettingInspectionStatusConverter);
            items.add(item);
        }

        return RiverloadPrintedForm.builder()
                .planBatchSince(YearMonth.from(key.get(TANKERLOADS.PLAN_BATCH_SINCE)))
                .port(key.get(ROUTE_NODES.NAME))
                .berth(key.get(TANKERLOADS.BERTH))
                .items(items)
                .build();
    }

    private RiverloadPrintedForm.RiverloadPrintedFormItem buildItem(Record firstRecord,
                                                                    List<Record> records,
                                                                    VettingInspectionStatusConverter converter) {

        TankerDto tanker = TankerDto.builder()
                .id(firstRecord.get(TANKERS.ID))
                .englishName(firstRecord.get(TANKER_NAME_ENGLISH))
                .imo(firstRecord.get(TANKERS.IMO))
                .mmsi(firstRecord.get(TANKERS.MMSI))
                .build();

        List<RiverloadPrintedForm.RiverloadPrintedFormPosition> positions = records.stream()
                .filter(r -> r.get(TANKERLOAD_POSITIONS.ID) != null)
                .map(this::buildPosition)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> list.isEmpty()
                                ? List.of(RiverloadPrintedForm.RiverloadPrintedFormPosition.builder().build())
                                : list));

        return RiverloadPrintedForm.RiverloadPrintedFormItem.builder()
                .approachDate(convertToDate(firstRecord.get(TANKERLOADS.APPROACH_DATE)))
                .shippingDate(convertToDate(firstRecord.get(TANKERLOADS.SHIPPING_DATE)))
                .tanker(tanker)
                .comment(firstRecord.get(TANKERLOAD_COMMENTS.COMMENT))
                .vettingInspectionStatus(firstRecord.get(TANKERLOADS.VETTING_INSPECTION_STATUS, converter))
                .deleted(firstRecord.get(TANKERLOADS.DELETED))
                .positions(positions)
                .build();
    }

    private RiverloadPrintedForm.RiverloadPrintedFormPosition buildPosition(Record record) {
        return RiverloadPrintedForm.RiverloadPrintedFormPosition.builder()
                .materialName(record.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                .netVolume(record.get(NET_MASS_IN_TONS))
                .deleted(record.get(TANKERLOAD_POSITIONS.DELETED))
                .build();
    }
}
