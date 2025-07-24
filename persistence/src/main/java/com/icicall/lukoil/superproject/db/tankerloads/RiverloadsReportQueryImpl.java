package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.RiverloadsReportQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerNameDto;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadGroupItem;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadReportDto;
import com.icicall.lukoil.superproject.common.web.riverloads.RiverloadSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.VettingInspectionStatusConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_COMMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.trunc;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RiverloadsReportQueryImpl implements RiverloadsReportQuery {
    Jooq jooq;

    @Override
    public List<RiverloadReportDto> perform(@NonNull RiverloadSearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val vettingInspectionStatusConverter = new VettingInspectionStatusConverter();
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, TANKERLOADS.SHIPPING_DATE);

        val query = jooq.create()
                .select(TANKERLOADS.ID,
                        ROUTE_NODES.ID,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.ENGLISH_NAME,
                        TANKERLOADS.APPROACH_DATE,
                        TANKERLOADS.SHIPPING_DATE,
                        TANKERLOADS.DELETED,
                        TANKERLOADS.VETTING_INSPECTION_STATUS,
                        TANKERLOADS.BERTH,
                        TANKERS.ID,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        tankerName.field(TANKER_NAME_ENGLISH),
                        tankerName.field(TANKER_NAME_RU),
                        coalesce(TANKERLOAD_POSITIONS.NET_VOLUME, BigDecimal.ZERO).as(NET_MASS_IN_TONS),
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        TANKERLOAD_POSITIONS.ID,
                        TANKERLOAD_POSITIONS.DELETED,
                        TANKERLOAD_COMMENTS.ID,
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
                .orderBy(ROUTE_NODES.NAME, TANKERLOADS.BERTH, TANKERLOADS.SHIPPING_DATE, TANKERLOADS.APPROACH_DATE);

        Field<?>[] keys = {
                TANKERLOADS.ID,
                ROUTE_NODES.ID,
                ROUTE_NODES.NAME,
                ROUTE_NODES.ENGLISH_NAME,
                TANKERLOADS.APPROACH_DATE,
                TANKERLOADS.SHIPPING_DATE,
                TANKERLOADS.DELETED,
                TANKERLOADS.VETTING_INSPECTION_STATUS,
                TANKERLOADS.BERTH,
                TANKERS.ID,
                TANKERS.IMO,
                TANKERS.MMSI,
                TANKER_NAME_ENGLISH,
                TANKER_NAME_RU,
                TANKERLOAD_COMMENTS.ID,
                TANKERLOAD_COMMENTS.COMMENT
        };

        Field<?>[] values = {
                NET_MASS_IN_TONS,
                TANKERLOAD_POSITIONS.ID,
                TANKERLOAD_POSITIONS.DELETED,
                MATERIAL_TECHNICAL_RESOURCES.ID,
                MATERIAL_TECHNICAL_RESOURCES.NAME,
                MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(row -> convert(row, vettingInspectionStatusConverter))
                .toList();
    }

    private Condition buildCondition(RiverloadSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        ShippingPeriodType periodType = searchCriteria.getPeriodType();
        Field<LocalDate> shippingDate = trunc(TANKERLOADS.SHIPPING_DATE, DatePart.MONTH);

        if (periodType == ShippingPeriodType.MONTH && searchCriteria.getMonth() != null) {
            LocalDate month = searchCriteria.getMonth().atDay(1);

            condition = condition.and(shippingDate.eq(month));
        } else if (periodType == ShippingPeriodType.PERIOD
                && searchCriteria.getSince() != null
                && searchCriteria.getTill() != null) {

            LocalDate since = searchCriteria.getSince().atDay(1);
            LocalDate till = searchCriteria.getTill().atDay(1);

            condition = condition.and(shippingDate.le(till)
                            .and(shippingDate.ge(since)));
        }

        if (searchCriteria.getPortId() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPortId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVettingInspectionStatuses())) {
            List<String> vettingInspectionStatuses = searchCriteria.getVettingInspectionStatuses()
                    .stream()
                    .map(Enum::name)
                    .toList();
            condition = condition.and(TANKERLOADS.VETTING_INSPECTION_STATUS.in(vettingInspectionStatuses));
        }

        if (searchCriteria.getMtrNodeId() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrNodeId()));
        }

        List<String> berths = searchCriteria.getBerths();
        if (!CollectionUtils.isEmpty(berths)) {
            condition = condition.and(TANKERLOADS.BERTH.in(berths));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(TANKERLOADS.DELETED.isFalse())
                    .and(TANKERLOAD_POSITIONS.DELETED.isDistinctFrom(true));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TANKERLOADS.TANKER_ID.in(searchCriteria.getTankerIds()));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }

        return condition;
    }

    private RiverloadReportDto convert(Map.Entry<Record, Result<Record>> row,
                                       VettingInspectionStatusConverter vettingInspectionStatusConverter) {

        Record key = row.getKey();

        String russianTankerName = key.get(TANKER_NAME_RU);
        String englishTankerName = key.get(TANKER_NAME_ENGLISH);
        LocalDate shippingDate = key.get(TANKERLOADS.SHIPPING_DATE);

        TankerNameDto actualTankerName = TankerNameDto.builder()
                .name(russianTankerName)
                .englishName(englishTankerName)
                .sinceDate(shippingDate)
                .build();

        TankerDto tanker = TankerDto.builder()
                .id(key.get(TANKERS.ID))
                .name(russianTankerName)
                .englishName(englishTankerName)
                .imo(key.get(TANKERS.IMO))
                .mmsi(key.get(TANKERS.MMSI))
                .tankerNames(List.of(actualTankerName))
                .build();

        RiverloadGroupItem portAndBerth = RiverloadGroupItem.builder()
                .id(key.get(ROUTE_NODES.ID))
                .name(key.get(ROUTE_NODES.NAME))
                .englishName(key.get(ROUTE_NODES.ENGLISH_NAME))
                .berth(key.get(TANKERLOADS.BERTH))
                .build();

        TankerloadCommentDto comment = new TankerloadCommentDto(key.get(TANKERLOAD_COMMENTS.ID),
                key.get(TANKERLOAD_COMMENTS.COMMENT));

        List<TankerloadPositionDto> positions = row.getValue()
                .stream()
                .filter(r -> r.get(TANKERLOAD_POSITIONS.ID) != null)
                .map(this::buildPosition)
                .toList();

        return RiverloadReportDto.builder()
                .id(key.get(TANKERLOADS.ID))
                .portAndBerth(portAndBerth)
                .approachDate(key.get(TANKERLOADS.APPROACH_DATE))
                .shippingDate(shippingDate)
                .tanker(tanker)
                .deleted(key.get(TANKERLOADS.DELETED))
                .vettingInspectionStatus(
                        key.get(TANKERLOADS.VETTING_INSPECTION_STATUS, vettingInspectionStatusConverter))
                .comment(comment)
                .positions(positions)
                .build();
    }

    private TankerloadPositionDto buildPosition(Record record) {
        return TankerloadPositionDto.builder()
                .id(record.get(TANKERLOAD_POSITIONS.ID))
                .netVolume(record.get(NET_MASS_IN_TONS))
                .material(MaterialTechnicalResourceNodeDto.builder()
                        .id(record.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                        .name(record.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                        .englishName(record.get(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                        .build())
                .deleted(record.get(TANKERLOAD_POSITIONS.DELETED))
                .build();
    }
}
