package com.icicall.lukoil.superproject.common.web.planbatches;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.requests.RequestStatus;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlanBatchReportDto implements Serializable, Identifiable<Integer> {
    @EqualsAndHashCode.Include
    Integer id;
    RequestStatus transferStatus;
    PlanBatchType planBatchType;
    String producerName;
    String supplyDirectionName;
    String destinationPointName;
    String salesPlaceName;
    YearMonth shippingPeriod;
    String cargoName;
    BigDecimal volume;
    BigDecimal shippedVolume;
    ContractDto purchaseContract;
    ContractDto salesContract;
    String shipmentConditionName;
    ContractDto transportationContract;
    String customCargoDeclaration;
    String transportationOrderNumber;
    ContractDto salesOrder;
    String paymentAssignmentNumber;
    LocalDate paymentAssignmentDate;
    String routeTelegramNumber;
    LocalDate routeTelegramDate;
    ApprovalStatus approvalStatus;
    TransportationOrderDto lastUnloadedOrder;
    BusinessOperationDto businessOperation;

    boolean selected;
}
