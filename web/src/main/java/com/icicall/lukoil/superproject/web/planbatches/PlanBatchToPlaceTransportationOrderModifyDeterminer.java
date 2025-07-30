package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.function.Function.identity;

/**
 * При внесении изменений здесь, надо также поменять логику вьюшки
 * {@link com.icicall.lukoil.superproject.db.planbatches.PlanBatchesModifiedView PlanBatchesModifiedView}.
 */
@Component
public class PlanBatchToPlaceTransportationOrderModifyDeterminer {
    public boolean isModified(PlanBatchDto planBatch,
                              TransportationOrderDto lastOrder,
                              List<TankerloadPositionDto> tankerloadPositions,
                              boolean routeTelegramExists) {
        if (planBatch == null || lastOrder == null) {
            return false;
        }

        return !buildDeterminerDto(planBatch, tankerloadPositions, lastOrder.getCreationDate(), routeTelegramExists)
                .equals(buildDeterminerDto(lastOrder, planBatch.getCargoType(), routeTelegramExists));
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(PlanBatchDto planBatch,
                                                           List<TankerloadPositionDto> tankerloadPositions,
                                                           LocalDate transportationOrderDate,
                                                           boolean routeTelegramExists) {
        CargoType cargoType = planBatch.getCargoType();

        TankerloadDto tankerload = getTankerloadByInitialPosition(tankerloadPositions);

        return new OrderFieldsModifyDeterminer(
                planBatch.getMarket(),
                extractField(planBatch.getAmount(), AmountDto::getValue).setScale(3, RoundingMode.HALF_UP),
                planBatch.getShippingPeriod(),
                extractField(planBatch.getMaterial(), MaterialTechnicalResourceNodeDto::getName),
                extractField(planBatch.getDeparturePoint(), RouteNodeDto::getName),
                extractField(planBatch.getSalesPlace(), SalesPlaceDto::getName),
                routeTelegramExists
                        ? ""
                        : extractField(planBatch.getProducer(), c -> c.getDisplayName(false, transportationOrderDate)),
                extractField(planBatch.getConsignee(), CounterpartyDto::getName),
                extractField(planBatch.getSubConsignee(), CounterpartyDto::getName),
                routeTelegramExists
                        ? ""
                        : getComparedValueByCargoType(planBatch.getConsignor(),
                                c -> c.getDisplayName(false, transportationOrderDate),
                                cargoType,
                                OIL),
                routeTelegramExists
                        ? ""
                        : extractField(planBatch.getTransportationTariffPayer(),
                                c -> c.getDisplayName(false, transportationOrderDate)),
                routeTelegramExists
                        ? ""
                        : extractField(planBatch.getExporter(), c -> c.getDisplayName(false, transportationOrderDate)),
                routeTelegramExists
                        ? ""
                        : extractField(planBatch.getScheduleOwner(),
                                c -> c.getDisplayName(false, transportationOrderDate)),
                planBatch.isHeadLossCalculated(),
                extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        CustomCargoDeclarationDto::getExternalNumber),
                extractField(tankerload, TankerloadDto::getLoadingOrderPosition),
                extractField(tankerload, TankerloadDto::getShippingDateSince),
                extractField(tankerload, TankerloadDto::getShippingDateTill),
                planBatch.getNote(),
                extractField(planBatch.getCompoundType(), Enum::name),
                planBatch.getMonthlyRequestNumber(),
                planBatch.getExportScheduleChangeDate(),
                planBatch.getExportScheduleChangeNumber()
        );
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(TransportationOrderDto lastOrder,
                                                           CargoType cargoType,
                                                           boolean routeTelegramExists) {
        LocalDate transportationOrderDate = lastOrder.getCreationDate();

        return new OrderFieldsModifyDeterminer(
                lastOrder.getMarket(),
                lastOrder.getQuantity().setScale(3, RoundingMode.HALF_UP),
                lastOrder.getShippingPeriod(),
                extractField(lastOrder.getMaterial(), MaterialTechnicalResourceNodeDto::getName),
                extractField(lastOrder.getDeparturePoint(), RouteNodeDto::getName),
                extractField(lastOrder.getSalesPlace(), SalesPlaceDto::getName),
                routeTelegramExists
                        ? ""
                        : lastOrder.getProducerName(),
                extractField(lastOrder.getConsignee(), CounterpartyDto::getName),
                extractField(lastOrder.getSubConsignee(), CounterpartyDto::getName),
                routeTelegramExists
                        ? ""
                        : getComparedValueByCargoType(lastOrder.getConsignorName(), identity(), cargoType, OIL),
                routeTelegramExists
                        ? ""
                        : lastOrder.getTariffPayerName(),
                routeTelegramExists
                        ? ""
                        : lastOrder.getExporterName(),
                routeTelegramExists
                        ? ""
                        : lastOrder.getScheduleOwnerName(),
                lastOrder.isHeadLossCalculated(),
                lastOrder.getCcd(),
                lastOrder.getPortPositionNumber(),
                lastOrder.getShippingDateSince(),
                lastOrder.getShippingDateTill(),
                lastOrder.getNotes(),
                extractField(lastOrder.getCompoundType(), Enum::name),
                lastOrder.getMonthlyRequestNumber(),
                lastOrder.getExportScheduleChangeDate(),
                lastOrder.getExportScheduleChangeNumber()
        );
    }

    private TankerloadDto getTankerloadByInitialPosition(List<TankerloadPositionDto> tankerloadPositions) {
        return tankerloadPositions.stream()
                .filter(TankerloadPositionDto::isInitial)
                .map(TankerloadPositionDto::getTankerload)
                .filter(Objects::nonNull)
                .findAny()
                .orElse(null);
    }

    private <T, R> R getComparedValueByCargoType(T data,
                                                 Function<T, R> extract,
                                                 CargoType cargoType,
                                                 CargoType excludableByCargoType) {
        if (data == null || cargoType == excludableByCargoType) {
            return null;
        }

        return extract.apply(data);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode
    private static class OrderFieldsModifyDeterminer {
        Market market;
        BigDecimal volume;
        YearMonth shippingPeriod;
        String cargoName;
        String departurePoint;
        String salesPlace;
        String producer;
        String consignee;
        String subConsignee;
        String consignor;
        String tariffPayer;
        String exporter;
        String scheduleOwnerName;
        boolean headLossCalculated;
        String ccdExternalNumber;
        String portPositionNumber;
        LocalDate shippingDateSince;
        LocalDate shippingDateTill;
        String notes;
        String conditions;
        String monthlyRequestNumber;
        LocalDate exportScheduleChangeDate;
        String exportScheduleChangeNumber;
    }
}
