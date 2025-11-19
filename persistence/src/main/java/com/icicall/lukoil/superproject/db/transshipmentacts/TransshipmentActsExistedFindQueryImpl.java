package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsExistedFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria.PositionFilter;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria.TransshipmentPointFilter;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Row4;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSPORT_HUB_UNITS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.row;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.values;
import static org.jooq.impl.DSL.with;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActsExistedFindQueryImpl implements TransshipmentActsExistedFindQuery {
    private static final Field<String> TANKER_IMO = field("tanker_imo", String.class);

    Jooq jooq;

    /**
     * Поиск существующих действительных актов по параметрам (используется для целей интеграции (прием ДО/РН)).
     */
    @Override
    public boolean perform(TransshipmentActExistedSearchCriteria searchCriteria) {
        val positionsParams = buildPositionsParams(searchCriteria.getPositionsFilter());

        return jooq.create()
                .fetchExists(with(positionsParams)
                        .selectOne()
                        .from(TRANSSHIPMENT_ACTS)
                        .join(TRANSSHIPMENT_ACT_TYPES)
                            .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                        .join(MATERIAL_TECHNICAL_RESOURCES)
                            .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                        .where(buildCondition(searchCriteria, positionsParams))
                        .limit(1));
    }

    private Condition buildCondition(TransshipmentActExistedSearchCriteria searchCriteria,
                                     Table<? extends Record> positionsParams) {
        return TRANSSHIPMENT_ACTS.NUMBER.eq(searchCriteria.getNumber())
                .and(TRANSSHIPMENT_ACTS.DATE.eq(searchCriteria.getDate()))
                .and(TRANSSHIPMENT_ACTS.CREATOR.eq(searchCriteria.getCreator().name()))
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(searchCriteria.getActionType().name()))
                .and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()))
                .and(MATERIAL_TECHNICAL_RESOURCES.CODE.eq(searchCriteria.getMaterialCode()))
                .and(TRANSSHIPMENT_ACTS.DOCUMENT_VALUE.eq(searchCriteria.getDocumentValue()))
                .and(buildTransshipmentPointCondition(searchCriteria.getTransshipmentPointFilter()))
                .and(buildPositionsCondition(positionsParams));
    }

    private Condition buildTransshipmentPointCondition(TransshipmentPointFilter transshipmentPointFilter) {
        List<Condition> conditions = new ArrayList<>();

        if (!CollectionUtils.isEmpty(transshipmentPointFilter.transshipmentPointIds())) {
            conditions.add(
                    TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.in(transshipmentPointFilter.transshipmentPointIds()));
        }

        if (transshipmentPointFilter.transportHubId() != null) {
            conditions.add(exists(selectOne()
                    .from(TRANSPORT_HUB_UNITS)
                    .where(TRANSPORT_HUB_UNITS.ROUTE_NODE_ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID)
                            .and(TRANSPORT_HUB_UNITS.TRANSPORT_HUB_ID.eq(transshipmentPointFilter.transportHubId()))))
            );
        }

        return conditions.stream()
                .reduce(noCondition(), Condition::or);
    }

    private Condition buildPositionsCondition(Table<? extends Record> positionsParams) {
        val previousActs = TRANSSHIPMENT_ACTS.as("previous_acts");
        return notExists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(previousActs).on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .leftJoin(SHIPMENTS).on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(TANKERS).on(coalesce(previousActs.TANKER_ID, SHIPMENTS.TANKER_ID).eq(TANKERS.ID))
                .rightJoin(positionsParams).on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(coalesce(previousActs.DATE, SHIPMENTS.SHIPMENT_DATE)
                                .eq(positionsParams.field(DOCUMENT_DATE)))
                        .and(positionsParams.field(DOCUMENT_NUMBER).isNull()
                                .or(coalesce(previousActs.NUMBER, SHIPMENTS.WAYBILL_NUMBER)
                                        .eq(positionsParams.field(DOCUMENT_NUMBER))))
                        .and(positionsParams.field(VEHICLE_NUMBER).isNull()
                                .or(coalesce(previousActs.VEHICLE_NUMBER, SHIPMENTS.VEHICLE_NUMBER)
                                        .eq(positionsParams.field(VEHICLE_NUMBER))))
                        .and(positionsParams.field(TANKER_IMO).isNull()
                                .or(TANKERS.IMO.cast(String.class).eq(positionsParams.field(TANKER_IMO)))))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ID.isNull()));
    }

    private static CommonTableExpression<? extends Record> buildPositionsParams(
            Collection<PositionFilter> positionsFilter) {
        return name("positions_params")
                .fields(DOCUMENT_DATE.getName(),
                        DOCUMENT_NUMBER.getName(),
                        VEHICLE_NUMBER.getName(),
                        TANKER_IMO.getName())
                .as(selectFrom(values(positionsFilter.stream()
                        .map(p -> row(p.documentDate(), p.documentNumber(), p.vehicleNumber(), p.tankerImo()))
                        .toArray(Row4[]::new))));
    }
}
