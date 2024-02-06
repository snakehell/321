package com.icicall.lukoil.superproject.common.web.transportationorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PipeTransportation;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routes.RouteDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransportationOrderDto implements Serializable, Identifiable<UUID>, PipeTransportation {
    @EqualsAndHashCode.Include
    UUID id;
    @ToString.Exclude
    PlanBatchDto planBatch;
    String externalCode;
    LocalDate creationDate;
    ContractDto transportationContract;
    String number;
    int serialNumber;
    int changeNumber;
    Integer outgoingNumber;
    LocalDate outgoingNumberDate;
    Market market;
    YearMonth shippingPeriod;
    MaterialTechnicalResourceNodeDto material;
    BigDecimal quantity;
    boolean headLossCalculated;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    SalesPlaceDto salesPlace;
    CountryDto destinationCountry;
    CounterpartyDto producer;
    CounterpartyDto consignor;
    CounterpartyDto consignee;
    CounterpartyDto subConsignee;
    CounterpartyDto tariffPayer;
    CounterpartyDto exporter;
    String ccd;
    String ccdRecipient;
    String conditions;
    String notes;
    String executive;
    String executivePhoneNumber;
    UUID uploadDocumentHeaderId;
    StatusDto status;
    String paymentAssignmentNumber;
    LocalDate paymentAssignmentDate;
    LocalDate planPaymentDate;
    PaymentTypeDto paymentType;
    String routeTelegramNumber;
    LocalDate routeTelegramDate;
    Boolean compounding;
    String licence;
    String declaration;
    RouteDto route;
    String portPositionNumber;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    boolean deleted;
    List<OrderServiceDto> services;
    TransportationOrderType transportationOrderType;
    CompoundType compoundType;
    String scheduleOwnerName;
    TransportationOrderDto previousTransportationOrder;
    List<DocumentDto> documents;
    BigDecimal reconciliationRouteTelegramMass;
    BigDecimal reconciliationActualMass;

    @Override
    public BigDecimal getQuantityIn() {
        if (services == null || services.isEmpty()) {
            return null;
        }
        return services.stream()
                .min(Comparator.comparing(OrderServiceDto::getProviderSerialNumber)
                        .thenComparing(OrderServiceDto::getServiceSerialNumber))
                .map(OrderServiceDto::getQuantityIn)
                .orElse(null);
    }

    @Override
    public BigDecimal getQuantityOut() {
        if (services == null || services.isEmpty()) {
            return null;
        }
        return services.stream()
                .max(Comparator.comparing(OrderServiceDto::getProviderSerialNumber)
                        .thenComparing(OrderServiceDto::getServiceSerialNumber))
                .map(OrderServiceDto::getQuantityOut)
                .orElse(null);
    }
}
