package com.icicall.lukoil.superproject.application.planbatches;

import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.subsoiltractvolumes.SubsoilTractVolumeDto;
import com.icicall.lukoil.superproject.common.web.supplyconditions.SupplyConditionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.planbatches.SubsoilTractVolume;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.val;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

/**
 * Трекер отслеживания изменения Плановой партии.
 */
@Component
public class PlanBatchIntegrationChangesTracker implements ObjectChangesTracker {

    public ObjectChangesTracker.ComparedObjectBuilder get(PlanBatch planBatch) {
        return () -> new PlanBatchFieldValuesHolder(planBatch);
    }

    public ObjectChangesTracker.ComparedObjectBuilder get(PlanBatchDto planBatch) {
        return () -> new PlanBatchFieldValuesHolder(planBatch);
    }

    /**
     * Класс, для хранения состояния сущности.
     */
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @EqualsAndHashCode
    protected static class PlanBatchFieldValuesHolder implements ObjectChangesTracker.ComparedObject {
        String entityId;
        String readinessStatus;
        String businessOperationCode;
        String planningCompanyCode;
        String materialCode;
        BigDecimal netValue;
        String uomCode;
        String salesContractCode;
        String salesContractPosition;
        String salesOrderCode;
        String salesOrderPosition;
        String purchaseContractCode;
        String purchaseContractPosition;
        String supplyConditionCode;
        String supplyDirectionCode;
        String departurePointCode;
        String destinationPointCode;
        YearMonth shippingPeriod;
        String shipmentConditionCode;
        Boolean deleted;
        String oilTypeCode;
        String tractCodes;
        String consigneeCode;
        String producerCode;
        String compoundType;
        String departurePortCode;

        PlanBatchFieldValuesHolder(PlanBatch planBatch) {
            if (planBatch != null) {
                this.entityId = extractField(planBatch.getId(), Object::toString);
                this.readinessStatus = extractField(planBatch.getReadinessStatus(), Enum::name);
                this.businessOperationCode = extractField(planBatch.getBusinessOperation(), BusinessOperation::getCode);
                this.planningCompanyCode = extractField(planBatch.getConsignor(), Counterparty::getCode);
                this.materialCode = extractField(planBatch.getMaterial(), MaterialTechnicalResource::getCode);
                if (planBatch.getAmount() != null) {
                    val amount = planBatch.getAmount();
                    this.netValue = extractField(amount.getValue(), BigDecimal::stripTrailingZeros);
                    this.uomCode = extractField(amount.getUom(), Uom::getCode);
                }
                this.salesContractCode = extractField(planBatch.getSalesContract(), Contract::getCode);
                this.salesContractPosition = extractField(planBatch.getSalesContractPosition(),
                        p -> String.valueOf(p.getPositionNumber()));
                this.salesOrderCode = extractField(planBatch.getSalesOrder(), Contract::getCode);
                this.salesOrderPosition = extractField(planBatch.getSalesContractPosition(),
                        p -> String.valueOf(p.getPositionNumber()));
                this.purchaseContractCode = extractField(planBatch.getPurchaseContract(), Contract::getCode);
                this.purchaseContractPosition = extractField(planBatch.getPurchaseContractPosition(),
                        p -> String.valueOf(p.getPositionNumber()));
                this.supplyConditionCode = extractField(planBatch.getSupplyCondition(), SupplyCondition::getCode);
                this.supplyDirectionCode = extractField(planBatch.getSupplyDirection(), SupplyDirection::getCode);
                this.departurePointCode = extractField(planBatch.getDeparturePoint(), RouteNode::getCode);
                this.destinationPointCode = extractField(planBatch.getDestinationPoint(), RouteNode::getCode);
                this.shippingPeriod = extractField(planBatch.getShippingPeriod(), Function.identity());
                this.shipmentConditionCode = extractField(planBatch.getShipmentCondition(), ShipmentCondition::getCode);
                this.deleted = planBatch.isDeleted();
                this.oilTypeCode = extractField(planBatch.getOilType(), OilType::getCode);
                this.tractCodes = planBatch.getSubsoilTractVolumes()
                        .stream()
                        .map(SubsoilTractVolume::getSubsoilTract)
                        .map(SubsoilTract::getCode)
                        .map(Object::toString)
                        .collect(Collectors.joining(","));
                this.consigneeCode = extractField(planBatch.getConsignee(), Counterparty::getCode);
                this.producerCode = extractField(planBatch.getProducer(), Counterparty::getCode);
                this.compoundType = extractField(planBatch.getCompoundType(), Enum::name);
                this.departurePortCode = extractField(planBatch.getDeparturePort(), RouteNode::getCode);
            }
        }

        PlanBatchFieldValuesHolder(PlanBatchDto planBatch) {
            if (planBatch != null) {
                this.entityId = extractField(planBatch.getId(), Object::toString);
                this.readinessStatus = extractField(planBatch.getReadinessStatus(), Enum::name);
                this.businessOperationCode = extractField(planBatch.getBusinessOperation(),
                        BusinessOperationDto::getCode);
                this.planningCompanyCode = extractField(planBatch.getConsignor(), CounterpartyDto::getCode);
                this.materialCode = extractField(planBatch.getMaterial(), MaterialTechnicalResourceNodeDto::getCode);
                if (planBatch.getAmount() != null) {
                    val amount = planBatch.getAmount();
                    this.netValue = extractField(amount.getValue(), BigDecimal::stripTrailingZeros);
                    this.uomCode = extractField(amount.getUom(), UomDto::getCode);
                }
                this.salesContractCode = extractField(planBatch.getSalesContract(), ContractDto::getCode);
                this.salesContractPosition = extractField(planBatch.getSalesContractPosition(),
                        p -> String.valueOf(p.getPositionNumber()));
                this.salesOrderCode = extractField(planBatch.getSalesOrder(), ContractDto::getCode);
                this.salesOrderPosition = extractField(planBatch.getSalesContractPosition(),
                        p -> String.valueOf(p.getPositionNumber()));
                this.purchaseContractCode = extractField(planBatch.getPurchaseContract(), ContractDto::getCode);
                this.purchaseContractPosition = extractField(planBatch.getPurchaseContractPosition(),
                        p -> String.valueOf(p.getPositionNumber()));
                this.supplyConditionCode = extractField(planBatch.getSupplyCondition(), SupplyConditionDto::getCode);
                this.supplyDirectionCode = extractField(planBatch.getSupplyDirection(), SupplyDirectionDto::getCode);
                this.departurePointCode = extractField(planBatch.getDeparturePoint(), RouteNodeDto::getCode);
                this.destinationPointCode = extractField(planBatch.getDestinationPoint(), RouteNodeDto::getCode);
                this.shippingPeriod = extractField(planBatch.getShippingPeriod(), Function.identity());
                this.shipmentConditionCode = extractField(planBatch.getShipmentCondition(),
                        ShipmentConditionDto::getCode);
                this.deleted = planBatch.isDeleted();
                this.oilTypeCode = extractField(planBatch.getOilType(), OilTypeDto::getCode);
                this.tractCodes = planBatch.getSubsoilTractVolumes()
                        .stream()
                        .map(SubsoilTractVolumeDto::getSubsoilTract)
                        .map(SubsoilTractDto::getCode)
                        .map(Object::toString)
                        .collect(Collectors.joining(","));
                this.consigneeCode = extractField(planBatch.getConsignee(), CounterpartyDto::getCode);
                this.producerCode = extractField(planBatch.getProducer(), CounterpartyDto::getCode);
                this.compoundType = extractField(planBatch.getCompoundType(), Enum::name);
                this.departurePortCode = extractField(planBatch.getDeparturePort(), RouteNodeDto::getCode);
            }
        }
    }
}
