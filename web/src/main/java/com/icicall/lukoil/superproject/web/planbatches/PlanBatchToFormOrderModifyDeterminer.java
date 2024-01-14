package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.common.web.cargomovement.CargoType.OIL;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchToFormOrderModifyDeterminer {
    TransportationOrderService transportationOrderService;
    PlanBatchService planBatchService;
    TankerloadService tankerloadService;

    public boolean isModified(PlanBatchReportDto planBatchReportDto) {
        if (planBatchReportDto == null || planBatchReportDto.getLastUnloadedOrder() == null) {
            return false;
        }

        return isModified(planBatchReportDto.getId(), planBatchReportDto.getLastUnloadedOrder().getId());
    }

    public boolean isModified(Integer planBatchId, UUID lastUnloadedOrderId) {
        var planBatch = planBatchService.get(planBatchId);
        var lastOrder = transportationOrderService.get(lastUnloadedOrderId);

        return isModified(planBatch, lastOrder);
    }

    public boolean isModified(PlanBatchDto planBatch, TransportationOrderDto lastOrder) {
        if (planBatch == null || lastOrder == null) {
            return false;
        }

        return !buildDeterminerDto(planBatch).equals(buildDeterminerDto(lastOrder, planBatch.getCargoType()));
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(PlanBatchDto planBatch) {
        CargoType cargoType = planBatch.getCargoType();
        TankerloadDto tankerload = tankerloadService.getTankerloadFromInitialPosition(planBatch.getId());
        return new OrderFieldsModifyDeterminer(
                planBatch.getMarket(),
                extractField(planBatch.getAmount(), AmountDto::getValue).setScale(3, RoundingMode.HALF_UP),
                planBatch.getShippingPeriod(),
                extractField(planBatch.getMaterial(), MaterialTechnicalResourceNodeDto::getName),
                extractField(planBatch.getDeparturePoint(), RouteNodeDto::getName),
                extractField(planBatch.getSalesPlace(), SalesPlaceDto::getName),
                extractField(planBatch.getProducer(), CounterpartyDto::getName),
                extractField(planBatch.getConsignee(), CounterpartyDto::getName),
                extractField(planBatch.getSubConsignee(), CounterpartyDto::getName),
                getComparedValueByCargoType(planBatch.getConsignor(), CounterpartyDto::getName, cargoType, OIL),
                extractField(planBatch.getTransportationTariffPayer(), CounterpartyDto::getName),
                extractField(planBatch.getExporter(), CounterpartyDto::getName),
                planBatch.getScheduleOwnerName(),
                planBatch.isHeadLossCalculated(),
                extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        CustomCargoDeclarationDto::getExternalNumber),
                extractField(tankerload, TankerloadDto::getLoadingOrderPosition),
                extractField(tankerload, TankerloadDto::getShippingDateSince),
                extractField(tankerload, TankerloadDto::getShippingDateTill),
                planBatch.getNote(),
                extractField(planBatch.getCompoundType(), Enum::name)
        );
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(TransportationOrderDto lastOrder, CargoType cargoType) {
        return new OrderFieldsModifyDeterminer(
                lastOrder.getMarket(),
                lastOrder.getQuantity().setScale(3, RoundingMode.HALF_UP),
                lastOrder.getShippingPeriod(),
                extractField(lastOrder.getMaterial(), MaterialTechnicalResourceNodeDto::getName),
                extractField(lastOrder.getDeparturePoint(), RouteNodeDto::getName),
                extractField(lastOrder.getSalesPlace(), SalesPlaceDto::getName),
                extractField(lastOrder.getProducer(), CounterpartyDto::getName),
                extractField(lastOrder.getConsignee(), CounterpartyDto::getName),
                extractField(lastOrder.getSubConsignee(), CounterpartyDto::getName),
                getComparedValueByCargoType(lastOrder.getConsignor(), CounterpartyDto::getName, cargoType, OIL),
                extractField(lastOrder.getTariffPayer(), CounterpartyDto::getName),
                extractField(lastOrder.getExporter(), CounterpartyDto::getName),
                lastOrder.getScheduleOwnerName(),
                lastOrder.isHeadLossCalculated(),
                lastOrder.getCcd(),
                lastOrder.getPortPositionNumber(),
                lastOrder.getShippingDateSince(),
                lastOrder.getShippingDateTill(),
                lastOrder.getNotes(),
                extractField(lastOrder.getCompoundType(), Enum::name)
        );
    }

    private <T> String getComparedValueByCargoType(T data,
                                                   Function<T, String> extract,
                                                   CargoType cargoType,
                                                   CargoType exlcudableByCargoType) {
        if (data == null || cargoType == exlcudableByCargoType) {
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
    }
}
