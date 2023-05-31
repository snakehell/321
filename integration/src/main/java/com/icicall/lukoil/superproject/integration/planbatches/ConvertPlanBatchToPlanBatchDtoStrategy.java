package com.icicall.lukoil.superproject.integration.planbatches;

import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

public class ConvertPlanBatchToPlanBatchDtoStrategy implements
        ConvertEntityToRequestDtoStrategy<Collection<PlanBatch>, Collection<PlanBatchDto>> {
    @Override
    public Collection<PlanBatchDto> convert(Collection<PlanBatch> planBatches, ExportResult.Builder exportResult) {
        return planBatches.stream()
                .map(t -> {
                    PlanBatchDto dto = new PlanBatchDto();

                    dto.setNumber(t.getId().toString());
                    dto.setBusinessOperation(t.getBusinessOperation().getCode());
                    dto.setNomination(t.getExternalCode());
                    dto.setPlanningCompanyCode(t.getConsignor().getCode());
                    dto.setProductCode(t.getMaterial().getCode());
                    dto.setQuantityNet(t.getAmount().getValue());
                    dto.setUomCode(t.getAmount().getUom().getCode());

                    if (t.getSalesContract() != null) {
                        dto.setSalesContractCode(t.getSalesContract().getCode());
                    }

                    if (t.getSalesContractPosition() != null) {
                        dto.setSalesContractPosition(t.getSalesContractPosition().getPositionNumber());
                    }

                    if (t.getSalesOrder() != null) {
                        dto.setSalesOrderCode(t.getSalesOrder().getCode());
                    }

                    if (t.getSalesOrderPosition() != null) {
                        dto.setSalesOrderPosition(t.getSalesOrderPosition().getPositionNumber());
                    }

                    if (t.getPurchaseContract() != null) {
                        dto.setPurchaseContractCode(t.getPurchaseContract().getCode());
                    }

                    if (t.getPurchaseContractPosition() != null) {
                        dto.setPurchaseContractPosition(t.getPurchaseContractPosition().getPositionNumber());
                    }

                    if (t.getSupplyCondition() != null) {
                        dto.setSupplyConditionCode(t.getSupplyCondition().getCode());
                    }

                    if (t.getSupplyDirection() != null) {
                        dto.setSupplyDirectionCode(t.getSupplyDirection().getCode());
                    }

                    if (t.getDeparturePoint() != null) {
                        dto.setDeparturePointCode(t.getDeparturePoint().getCode());
                    }

                    if (t.getDeparturePoint() != null) {
                        dto.setDestinationPointCode(t.getDestinationPoint().getCode());
                    }

                    if (t.getShippingPeriod() != null) {
                        dto.setShippingDate(t.getShippingPeriod().atEndOfMonth());
                    }

                    if (t.getShipmentCondition() != null) {
                        dto.setShipmentConditionCode(t.getShipmentCondition().getCode());
                    }

                    dto.setDeleted(resolveDeletedSign(t.isDeleted()));

                    if (t.getOilType() != null) {
                        dto.setOilTypeCode(t.getOilType().getCode());
                    }

                    if (!CollectionUtils.isEmpty(t.getSubsoilTracts())) {
                        dto.setTractCodes(t.getSubsoilTracts()
                                .stream()
                                .map(SubsoilTract::getCode)
                                .collect(Collectors.toList()));
                    }

                    Collection<PartnerDto> partners = new ArrayList<>();

                    if (t.getConsignee() != null) {
                        partners.add(new PartnerDto(PartnerRole.CONSIGNEE.getCode(), t.getConsignee().getCode()));
                    }
                    if (t.getProducer() != null) {
                        partners.add(new PartnerDto(PartnerRole.PRODUCER.getCode(), t.getProducer().getCode()));
                    }
                    //TODO: required collection workaround
                    if (partners.isEmpty()) {
                        partners.add(new PartnerDto("", ""));
                    }

                    dto.setPartners(partners);

                    //TODO: check fields - compounded sign and route

                    return dto;
                })
                .collect(Collectors.toList());
    }

    private Boolean resolveDeletedSign(boolean deleted) {
        return deleted ? true : null;
    }

    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @Getter(value = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    private enum PartnerRole {
        /**
         * Получатель материала.
         */
        CONSIGNEE("WE"),
        /**
         * Производитель.
         */
        PRODUCER("HR");

        String code;
    }
}
