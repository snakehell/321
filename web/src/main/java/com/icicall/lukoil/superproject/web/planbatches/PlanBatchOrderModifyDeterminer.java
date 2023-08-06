package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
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

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlanBatchOrderModifyDeterminer {
    TransportationOrderService transportationOrderService;

    public boolean isModified(PlanBatchDto planBatch) {
        var lastOrder = transportationOrderService.findLastLinkedTransportationOrder(planBatch.getId())
                .map(this::buildDeterminerDto)
                .orElse(null);

        if (lastOrder == null) {
            return false;
        }

        return !buildDeterminerDto(planBatch).equals(lastOrder);
    }

    public boolean isModified(PlanBatchDto planBatch, TransportationOrderDto lastOrder) {
        if (lastOrder == null) {
            return false;
        }

        return !buildDeterminerDto(planBatch).equals(buildDeterminerDto(lastOrder));
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(PlanBatchDto planBatch) {
        CustomCargoDeclarationDto ccd = planBatch.getCustomCargoDeclaration();
        String ccdExternalNumber = ccd != null
                ? ccd.getExternalNumber()
                : null;

        TankerloadDto tankerload = planBatch.getTankerload();
        String portPosition = tankerload != null
                ? tankerload.getLoadingOrderPosition()
                : null;
        LocalDate shippingDateSince = tankerload != null
                ? tankerload.getShippingDateSince()
                : null;
        LocalDate shippingDateTill = tankerload != null
                ? tankerload.getShippingDateTill()
                : null;

        CountryDto destinationCountry = planBatch.getDestinationCountry();
        String destinationCountryName = destinationCountry != null
                ? destinationCountry.getName()
                : null;

        CounterpartyDto consignor = planBatch.getConsignor();
        String consignorName = consignor != null
                ? consignor.getName()
                : null;

        return new OrderFieldsModifyDeterminer(
                planBatch.getMarket(),
                planBatch.getAmount().getValue(),
                planBatch.getShippingPeriod(),
                planBatch.getTransportationContract().getRegistryNumber(),
                planBatch.getMaterial().getName(),
                planBatch.getDeparturePoint().getName(),
                planBatch.getDestinationPoint().getName(),
                destinationCountryName,
                planBatch.getProducer().getName(),
                planBatch.getConsignee().getName(),
                consignorName,
                planBatch.getTransportationTariffPayer().getName(),
                planBatch.isHeadLossCalculated(),
                ccdExternalNumber,
                portPosition,
                shippingDateSince,
                shippingDateTill
        );
    }

    private OrderFieldsModifyDeterminer buildDeterminerDto(TransportationOrderDto lastOrder) {
        CountryDto destinationCountry = lastOrder.getDestinationCountry();
        String destinationCountryName = destinationCountry != null
                ? destinationCountry.getName()
                : null;

        CounterpartyDto consignor = lastOrder.getConsignor();
        String consignorName = consignor != null
                ? consignor.getName()
                : null;

        return new OrderFieldsModifyDeterminer(
                lastOrder.getMarket(),
                lastOrder.getQuantity(),
                lastOrder.getShippingPeriod(),
                lastOrder.getTransportationContract().getRegistryNumber(),
                lastOrder.getMaterial().getName(),
                lastOrder.getDeparturePoint().getName(),
                lastOrder.getDestinationPoint().getName(),
                destinationCountryName,
                lastOrder.getProducer().getName(),
                lastOrder.getConsignee().getName(),
                consignorName,
                lastOrder.getTariffPayer().getName(),
                lastOrder.isHeadLossCalculated(),
                lastOrder.getCcd(),
                lastOrder.getPortPositionNumber(),
                lastOrder.getShippingDateSince(),
                lastOrder.getShippingDateTill()
        );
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
