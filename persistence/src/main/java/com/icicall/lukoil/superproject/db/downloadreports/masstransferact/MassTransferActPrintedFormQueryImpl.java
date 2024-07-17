package com.icicall.lukoil.superproject.db.downloadreports.masstransferact;

import com.icicall.lukoil.superproject.application.downloadreports.masstransferact.MassTransferActPrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPositionPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact.MassTransferActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.enums.TransneftParticipation;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.ShipmentConditions;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToPrepositionalCase;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.transshipmentacts.TransshipmentActPositionsAdditionalVolumeView.buildTransshipmentActPositionsAdditionalVolumes;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.GROSS_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS_BY_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static java.util.stream.Collectors.toList;
import static org.jooq.impl.DSL.coalesce;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MassTransferActPrintedFormQueryImpl implements MassTransferActPrintedFormQuery {

    private static final Counterparties PRODUCERS = COUNTERPARTIES.as("producers");
    private static final ShipmentConditions ACT_SHIPMENT_CONDITIONS = SHIPMENT_CONDITIONS.as("act_shipment_conditions");
    private static final Contracts PURCHASE_CONTRACTS = CONTRACTS.as("purchase_contracts");
    private static final TransshipmentActs PREVIOUS_ACTS = TRANSSHIPMENT_ACTS.as("previous_acts");

    Jooq jooq;

    @Override
    public MassTransferActPrintedForm perform(@NonNull MassTransferActSearchCriteria searchCriteria) {
        List<MassTransferActPositionPrintedForm> positions = getReportPositions(searchCriteria);

        String purchaseContracts = positions.stream()
                .flatMap(position -> position.getItems().stream())
                .map(MassTransferActPositionPrintedForm.PositionItemPrintedForm::getPurchaseContractNumber)
                .distinct()
                .collect(Collectors.joining(", "));

        return MassTransferActPrintedForm.builder()
                .positions(positions)
                .lastMonthDay(convertToDate(searchCriteria.getMonth().atEndOfMonth()))
                .prepositionalCaseMonth(convertToPrepositionalCase(searchCriteria.getMonth()))
                .producer(searchCriteria.getProducer().getName())
                .purchaseContracts(purchaseContracts)
                .transneftParticipation(searchCriteria.getTransneftParticipation())
                .author(searchCriteria.getLocalUserPresentation().getLastNameWithInitials())
                .phoneNumber(searchCriteria.getLocalUserPresentation().getPhoneNumber())
                .build();
    }

    private List<MassTransferActPositionPrintedForm> getReportPositions(
            @NonNull MassTransferActSearchCriteria searchCriteria) {

        val additionalVolumes = buildTransshipmentActPositionsAdditionalVolumes();
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());

        val mainPositionOrderingField = searchCriteria.getTransneftParticipation()
                == TransneftParticipation.WITH_PARTICIPATION
                    ? SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.asc().nullsLast()
                    : TRANSSHIPMENT_ACTS.NUMBER;

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(COUNTERPARTIES.NAME,
                        PLAN_BATCHES.CUSTOMER_ID,
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        CONTRACTS.FULL_NUMBER,
                        SALES_PLACES.NAME,
                        TRANSSHIPMENT_ACTS.DATE,
                        additionalVolumes.field(MASS_GROSS).as(GROSS_MASS_IN_TONS),
                        additionalVolumes.field(MASS_GOST).as(NET_MASS_IN_TONS_BY_GOST),
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE.as(NET_MASS_IN_TONS),
                        PURCHASE_CONTRACTS.FULL_NUMBER)
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(ACT_SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(ACT_SHIPMENT_CONDITIONS.ID))
                .join(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .join(BUSINESS_OPERATIONS)
                    .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(BUSINESS_OPERATIONS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(COUNTERPARTIES)
                    .on(PLAN_BATCHES.CUSTOMER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .join(CONTRACTS)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .join(SALES_PLACES)
                    .on(PLAN_BATCHES.SALES_PLACE_ID.eq(SALES_PLACES.ID))
                .join(PRODUCERS)
                    .on(PLAN_BATCHES.PRODUCER_ID.eq(PRODUCERS.ID))
                .join(PURCHASE_CONTRACTS)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(PURCHASE_CONTRACTS.ID))
                .leftJoin(additionalVolumes)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ID.eq(additionalVolumes.field(POSITION_ID)))
                .leftJoin(PREVIOUS_ACTS)
                    .on(PREVIOUS_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .join(availableMtrClasses)
                    .on(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(availableMtrClasses.field(CARGO_TYPE)))
                .where(buildCondition(searchCriteria, availableMtrClasses))
                .orderBy(COUNTERPARTIES.NAME,
                        mainPositionOrderingField,
                        TRANSSHIPMENT_ACTS.DATE,
                        additionalVolumes.field(MASS_GROSS));

        Field<?>[] keys = {
                COUNTERPARTIES.NAME,
                PLAN_BATCHES.CUSTOMER_ID,
        };

        Field<?>[] values = {
                TRANSSHIPMENT_ACTS.NUMBER,
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                CONTRACTS.FULL_NUMBER,
                SALES_PLACES.NAME,
                TRANSSHIPMENT_ACTS.DATE,
                GROSS_MASS_IN_TONS,
                NET_MASS_IN_TONS_BY_GOST,
                NET_MASS_IN_TONS,
                PURCHASE_CONTRACTS.FULL_NUMBER
        };

        return query.fetchGroups(keys, values)
                .entrySet()
                .stream()
                .map(this::convert)
                .collect(Collectors.toList());
    }

    private Condition buildCondition(@NonNull MassTransferActSearchCriteria searchCriteria,
                                     @NonNull Table<? extends Record> availableMtrClasses) {
        LocalDate dateSince = searchCriteria.getMonth().atDay(1);
        LocalDate dateTill = searchCriteria.getMonth().atEndOfMonth();
        String username = searchCriteria.getUsername();

        Condition condition = TRANSSHIPMENT_ACTS.DATE.between(dateSince, dateTill)
                .and(PRODUCERS.ID.eq(searchCriteria.getProducer().getId()))
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(ACT_SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL.name()))
                .and(buildUserRestrictionCondition(username,
                        SHIPMENT_CONDITIONS.ID,
                        UUID.class,
                        UserRestrictionType.SHIPMENT_CONDITION))
                .and(buildUserRestrictionCondition(username,
                        PRODUCERS.ID,
                        UUID.class,
                        UserRestrictionType.PRODUCER))
                .and(permittedRouteNodeCondition(username,
                        coalesce(PREVIOUS_ACTS.TRANSSHIPMENT_POINT_ID,
                                PLAN_BATCHES.DEPARTURE_POINT_ID),
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID));

        var transneftParticipation = searchCriteria.getTransneftParticipation();
        switch (transneftParticipation) {
            case WITH_PARTICIPATION:
                condition = condition.and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE
                                .eq(PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()));
                break;
            case WITHOUT_PARTICIPATION:
                condition = condition.and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE
                                .eq(PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()))
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()));
                break;
            default: throw new IllegalArgumentException("Unexpected enum constant: " + transneftParticipation);
        }

        return condition;
    }

    private MassTransferActPositionPrintedForm convert(Map.Entry<Record, Result<Record>> row) {
        Record key = row.getKey();

        var items = row.getValue()
                .stream()
                .map(this::buildItem)
                .collect(toList());

        return MassTransferActPositionPrintedForm.builder()
                .buyer(key.get(COUNTERPARTIES.NAME))
                .items(items)
                .build();
    }

    private MassTransferActPositionPrintedForm.PositionItemPrintedForm buildItem(Record row) {
        return MassTransferActPositionPrintedForm.PositionItemPrintedForm.builder()
                .routeTelegramNumber(row.get(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER))
                .documentNumber(row.get(TRANSSHIPMENT_ACTS.NUMBER))
                .contractNumber(row.get(CONTRACTS.FULL_NUMBER))
                .salesPlace(row.get(SALES_PLACES.NAME))
                .saleDate(convertToDate(row.get(TRANSSHIPMENT_ACTS.DATE)))
                .grossMassInTons(row.get(GROSS_MASS_IN_TONS))
                .netMassInTonsAstm(row.get(NET_MASS_IN_TONS))
                .netMassInTonsGost(row.get(NET_MASS_IN_TONS_BY_GOST))
                .purchaseContractNumber(row.get(PURCHASE_CONTRACTS.FULL_NUMBER))
                .build();
    }
}
