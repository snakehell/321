package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlanBatchReportDto implements Serializable, Identifiable<Integer>, PipeTransportation {
    @EqualsAndHashCode.Include
    Integer id;
    TransferStatus transferStatus;
    PlanBatchType planBatchType;
    String producerName;
    String supplyDirectionName;
    String destinationPointName;
    String salesPlaceName;
    YearMonth shippingPeriod;
    String cargoName;
    BigDecimal volume;
    BigDecimal shippedVolume;
    BigDecimal quantityIn;
    BigDecimal quantityOut;
    ContractDto purchaseContract;
    ContractDto salesContract;
    String shipmentConditionName;
    ContractDto transportationContract;
    String customCargoDeclaration;
    String temporaryCustomCargoDeclaration;
    ContractDto salesOrder;
    TransportationOrderDto lastUnloadedOrder;
    BusinessOperationDto businessOperation;
    ReadinessStatus readinessStatus;
    String departurePointName;

    boolean transportable;
    boolean selected;

    public boolean isCompleteDocument() {
        return readinessStatus == ReadinessStatus.COMPLETE;
    }
}
