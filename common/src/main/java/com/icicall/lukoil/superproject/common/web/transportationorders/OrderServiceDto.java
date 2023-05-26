package com.icicall.lukoil.superproject.common.web.transportationorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderServiceDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    TransportationOrderDto transportationOrder;
    YearMonth shippingPeriod;
    CounterpartyDto serviceProvider;
    ServiceTypeDto serviceType;
    int providerSerialNumber;
    int serviceSerialNumber;
    BigDecimal quantityIn;
    BigDecimal quantityOut;
    BigDecimal losses;
    BigDecimal lossesRate;
    List<ServicePaymentDto> payments;
}
