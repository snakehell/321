package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsReportQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto.LoadingInstructionInfo;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonArray;
import static org.jooq.impl.DSL.jsonArrayAgg;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.trunc;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsReportQueryImpl implements TankerloadsReportQuery {
    Jooq jooq;

    @Override
    public List<TankerloadReportDto> perform(SearchCriteria searchCriteria) {
        val availableCargoTypes = buildUserCargoTypeRestrictions(searchCriteria.getUsername());
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        val loadingInstructionInfoField = field("loading_instruction_info", JSON.class);
        val loadingInstructionsInfo = buildLoadingInstructionsInfo(TANKERLOADS.ID, loadingInstructionInfoField);
        val cargoTypeConverter = new CargoTypeConverter();

        return jooq.create()
                .select(TANKERLOADS.ID,
                        TANKERLOADS.CARGO_TYPE,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERS.NAME,
                        TANKERS.NAME_RU,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        actualLoadingData.field(LOADING_DATE),
                        TANKERLOADS.PLANNED_NET_LOADING_VOLUME,
                        actualLoadingData.field(SHIPPED_VOLUME),
                        loadingInstructionsInfo.field(loadingInstructionInfoField))
                .from(TANKERLOADS)
                .join(availableCargoTypes).on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .join(ROUTE_NODES).on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(TANKERS).on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .outerApply(actualLoadingData)
                .crossApply(loadingInstructionsInfo)
                .where(buildCondition(searchCriteria, actualLoadingData))
                .fetch(r -> {
                    TankerDto tanker = TankerDto.builder()
                            .name(r.get(TANKERS.NAME_RU))
                            .englishName(r.get(TANKERS.NAME))
                            .imo(r.get(TANKERS.IMO))
                            .mmsi(r.get(TANKERS.MMSI))
                            .build();

                    LocalDate actualLoadingDate = r.get(actualLoadingData.field(LOADING_DATE));
                    LoadingStatus loadingStatus = actualLoadingDate == null
                            ? LoadingStatus.AWAITING
                            : LoadingStatus.LOADED;

                    LoadingInstructionInfo[] loadingInstructions = r.get(
                            loadingInstructionsInfo.field(loadingInstructionInfoField), LoadingInstructionInfo[].class);

                    return TankerloadReportDto.builder()
                            .id(r.get(TANKERLOADS.ID))
                            .cargoType(r.get(TANKERLOADS.CARGO_TYPE, cargoTypeConverter))
                            .departurePointName(r.get(ROUTE_NODES.NAME))
                            .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                            .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                            .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                            .tanker(tanker)
                            .actualLoadingDate(actualLoadingDate)
                            .loadingStatus(loadingStatus)
                            .plannedVolume(r.get(TANKERLOADS.PLANNED_NET_LOADING_VOLUME))
                            .shippedVolume(r.get(actualLoadingData.field(SHIPPED_VOLUME)))
                            .loadingInstructions(List.of(loadingInstructions))
                            .build();
                });
    }

    private Select<? extends Record> buildLoadingInstructionsInfo(@NotNull Field<UUID> tankerloadId,
                                                                  @NotNull Field<JSON> loadingInstructionInfoField) {
        val customers = COUNTERPARTIES.as("loading_instruction_customers");
        return select(
                    coalesce(
                        jsonArrayAgg(
                                jsonObject(
                                        key(LoadingInstructionInfo.Fields.id).value(LOADING_INSTRUCTIONS.ID),
                                        key(LoadingInstructionInfo.Fields.customerName).value(customers.NAME))
                            ).orderBy(customers.NAME),
                        jsonArray()
                    ).as(loadingInstructionInfoField))
                .from(LOADING_INSTRUCTIONS)
                .join(customers).on(LOADING_INSTRUCTIONS.CUSTOMER_ID.eq(customers.ID))
                .where(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(tankerloadId));
    }

    private Condition buildCondition(SearchCriteria searchCriteria,
                                     Select<? extends Record> actualLoadingData) {
        Condition condition = noCondition();

        if (searchCriteria.getMonth() != null) {
            LocalDate since = searchCriteria.getMonth().atDay(1);
            LocalDate till = searchCriteria.getMonth().atEndOfMonth();

            condition = condition.and(
                    (TANKERLOADS.SHIPPING_DATE_SINCE.le(till).and(TANKERLOADS.SHIPPING_DATE_TILL.ge(since)))
                    .or(trunc(actualLoadingData.field(LOADING_DATE), DatePart.MONTH).eq(since)));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getPort() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPort().getId()));
        }

        if (searchCriteria.getLoadingStatus() != null) {
            if (searchCriteria.getLoadingStatus().equals(LoadingStatus.AWAITING)) {
                condition = condition.and(actualLoadingData.field(LOADING_DATE).isNull());
            } else {
                condition = condition.and(actualLoadingData.field(LOADING_DATE).isNotNull());
            }
        }
        return condition;
    }
}
