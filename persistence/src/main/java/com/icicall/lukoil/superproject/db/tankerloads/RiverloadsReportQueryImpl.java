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
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, TANKERLOADS.LOADING_DATE);

        Map<UUID, RiverloadReportDto> reportMap = new LinkedHashMap<>();

        val query = jooq.create()
                .select(TANKERLOADS.ID,
                        ROUTE_NODES.ID,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.ENGLISH_NAME,
                        TANKERLOADS.APPROACH_DATE,
                        TANKERLOADS.LOADING_DATE,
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
                .orderBy(ROUTE_NODES.NAME, TANKERLOADS.BERTH, TANKERLOADS.LOADING_DATE, TANKERLOADS.APPROACH_DATE);

        query.fetch()
                .forEach(r -> {
                    UUID id = r.get(TANKERLOADS.ID);
                    RiverloadReportDto riverload = reportMap.computeIfAbsent(id, key -> {
                        String russianTankerName = r.get(tankerName.field(TANKER_NAME_RU));
                        String englishTankerName = r.get(tankerName.field(TANKER_NAME_ENGLISH));
                        LocalDate loadingDate = r.get(TANKERLOADS.LOADING_DATE);

                        TankerNameDto actualTankerName = TankerNameDto.builder()
                                .name(russianTankerName)
                                .englishName(englishTankerName)
                                .sinceDate(loadingDate)
                                .build();

                        TankerDto tanker = TankerDto.builder()
                                .id(r.get(TANKERS.ID))
                                .name(russianTankerName)
                                .englishName(englishTankerName)
                                .imo(r.get(TANKERS.IMO))
                                .mmsi(r.get(TANKERS.MMSI))
                                .tankerNames(List.of(actualTankerName))
                                .build();

                        RiverloadGroupItem portAndBerth = RiverloadGroupItem.builder()
                                .id(r.get(ROUTE_NODES.ID))
                                .name(r.get(ROUTE_NODES.NAME))
                                .englishName(r.get(ROUTE_NODES.ENGLISH_NAME))
                                .berth(r.get(TANKERLOADS.BERTH))
                                .build();

                        TankerloadCommentDto comment = new TankerloadCommentDto(r.get(TANKERLOAD_COMMENTS.ID),
                                r.get(TANKERLOAD_COMMENTS.COMMENT));

                        return RiverloadReportDto.builder()
                                .id(id)
                                .portAndBerth(portAndBerth)
                                .approachDate(r.get(TANKERLOADS.APPROACH_DATE))
                                .loadingDate(loadingDate)
                                .tanker(tanker)
                                .deleted(r.get(TANKERLOADS.DELETED))
                                .vettingInspectionStatus(
                                        r.get(TANKERLOADS.VETTING_INSPECTION_STATUS, vettingInspectionStatusConverter))
                                .comment(comment)
                                .build();
                    });

                    UUID positionId = r.get(TANKERLOAD_POSITIONS.ID);

                    if (positionId != null) {
                        BigDecimal volume = r.get(NET_MASS_IN_TONS);
                        MaterialTechnicalResourceNodeDto mtr = MaterialTechnicalResourceNodeDto.builder()
                                .id(r.get(MATERIAL_TECHNICAL_RESOURCES.ID))
                                .name(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                                .englishName(r.get(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                                .build();

                        riverload.getPositions()
                                .add(TankerloadPositionDto.builder()
                                        .id(positionId)
                                        .netVolume(volume)
                                        .material(mtr)
                                        .deleted(r.get(TANKERLOAD_POSITIONS.DELETED))
                                        .build());
                    }
                });

        return new ArrayList<>(reportMap.values());
    }

    private Condition buildCondition(RiverloadSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        ShippingPeriodType periodType = searchCriteria.getPeriodType();
        Field<LocalDate> loadingDate = trunc(TANKERLOADS.LOADING_DATE, DatePart.MONTH);

        if (periodType == ShippingPeriodType.MONTH && searchCriteria.getMonth() != null) {
            LocalDate month = searchCriteria.getMonth().atDay(1);

            condition = condition.and(loadingDate.eq(month));
        } else if (periodType == ShippingPeriodType.PERIOD
                && searchCriteria.getSince() != null
                && searchCriteria.getTill() != null) {

            LocalDate since = searchCriteria.getSince().atDay(1);
            LocalDate till = searchCriteria.getTill().atDay(1);

            condition = condition.and(loadingDate.le(till)
                            .and(loadingDate.ge(since)));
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

        if (searchCriteria.getTankerId() != null) {
            condition = condition.and(TANKERLOADS.TANKER_ID.eq(searchCriteria.getTankerId()));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }

        return condition;
    }
}
