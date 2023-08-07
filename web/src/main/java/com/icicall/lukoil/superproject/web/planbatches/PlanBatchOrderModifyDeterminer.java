package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchReportDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchOrderModifyDeterminer {
    TransportationOrderService transportationOrderService;
    PlanBatchService planBatchService;

    public boolean isModified(PlanBatchReportDto planBatchReportDto) {
        TransportationOrderDto lastUnloadedOrder = planBatchReportDto.getLastUnloadedOrder();

        if (lastUnloadedOrder == null) {
            return false;
        }

        var planBatch = planBatchService.get(planBatchReportDto.getId());
        var lastOrder = transportationOrderService.get(lastUnloadedOrder.getId());

        return isModified(planBatch, lastOrder);
    }

    public boolean isModified(PlanBatchDto planBatch, TransportationOrderDto lastOrder) {
        if (lastOrder == null) {
            return false;
        }

        return !buildDeterminerDto(planBatch).equals(buildDeterminerDto(lastOrder));
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(PlanBatchDto planBatch) {
        return new OrderFieldsModifyDeterminer(
                planBatch.getMarket(),
                planBatch.getAmount().getValue(),
                planBatch.getShippingPeriod(),
                planBatch.getTransportationContract().getRegistryNumber(),
                planBatch.getMaterial().getName(),
                planBatch.getDeparturePoint().getName(),
                planBatch.getDestinationPoint().getName(),
                extractField(planBatch.getDestinationCountry(), CountryDto::getName),
                planBatch.getProducer().getName(),
                planBatch.getConsignee().getName(),
                extractField(planBatch.getConsignor(), CounterpartyDto::getName),
                planBatch.getTransportationTariffPayer().getName(),
                planBatch.isHeadLossCalculated(),
                extractField(planBatch.getCustomCargoDeclaration(), CustomCargoDeclarationDto::getExternalNumber),
                extractField(planBatch.getTankerload(), TankerloadDto::getLoadingOrderPosition),
                extractField(planBatch.getTankerload(), TankerloadDto::getShippingDateSince),
                extractField(planBatch.getTankerload(), TankerloadDto::getShippingDateTill)
        );
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(TransportationOrderDto lastOrder) {
        return new OrderFieldsModifyDeterminer(
                lastOrder.getMarket(),
                lastOrder.getQuantity(),
                lastOrder.getShippingPeriod(),
                lastOrder.getTransportationContract().getRegistryNumber(),
                lastOrder.getMaterial().getName(),
                lastOrder.getDeparturePoint().getName(),
                lastOrder.getDestinationPoint().getName(),
                extractField(lastOrder.getDestinationCountry(), CountryDto::getName),
                lastOrder.getProducer().getName(),
                lastOrder.getConsignee().getName(),
                extractField(lastOrder.getConsignor(), CounterpartyDto::getName),
                lastOrder.getTariffPayer().getName(),
                lastOrder.isHeadLossCalculated(),
                lastOrder.getCcd(),
                lastOrder.getPortPositionNumber(),
                lastOrder.getShippingDateSince(),
                lastOrder.getShippingDateTill()
        );
    }

    private <E, T> T extractField(E source, Function<E, T> fieldExtractor) {
        if (source == null) {
            return null;
        }
        return fieldExtractor.apply(source);
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode
    private static class OrderFieldsModifyDeterminer {
        Market market;
        BigDecimal volume;
        YearMonth shippingPeriod;
        String transportationContract;
        String cargoName;
        String departurePoint;
        String destinationPoint;
        String destinationCountry;
        String producer;
        String consignee;
        String consignor;
        String tariffPayer;
        boolean headLossCalculated;
        String ccdExternalNumber;
        String portPositionNumber;
        LocalDate shippingDateSince;
        LocalDate shippingDateTill;
    }
}
