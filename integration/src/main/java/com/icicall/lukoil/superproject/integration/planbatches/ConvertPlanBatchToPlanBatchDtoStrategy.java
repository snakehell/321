package com.icicall.lukoil.superproject.integration.planbatches;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.common.web.utils.ObjectUtils;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static java.util.stream.Collectors.toList;

@Slf4j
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

                    boolean purchaseContractFilled = t.getPurchaseContract() != null;
                    if (purchaseContractFilled) {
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

                    setDeparturePoint(dto, t);

                    setDestinationPoint(dto, t);

                    if (t.getShippingPeriod() != null) {
                        dto.setShippingDate(t.getShippingPeriod().atEndOfMonth());
                    }

                    if (t.getShipmentCondition() != null) {
                        dto.setShipmentConditionCode(t.getShipmentCondition().getCode());
                    }

                    dto.setDeleted(EntityUtils.resolveDeletedSign(t.isDeleted()));

                    if (t.getOilType() != null) {
                        dto.setOilTypeCode(t.getOilType().getCode());
                    }

                    if (t.getSalesPlace() != null) {
                        dto.setSalesPlaceCode(t.getSalesPlace().getCode());
                    }

                    if (!CollectionUtils.isEmpty(t.getSubsoilTractVolumes())) {
                        dto.setTractCodes(t.getSubsoilTractVolumes()
                                .stream()
                                .map(s -> s.getSubsoilTract().getCode())
                                .collect(toList()));
                    }

                    Collection<PartnerDto> partners = new ArrayList<>();

                    if (t.getConsignee() != null) {
                        partners.add(new PartnerDto(PartnerRole.CONSIGNEE.getCode(), t.getConsignee().getCode()));
                    }

                    if (t.getProducer() != null) {
                        partners.add(new PartnerDto(PartnerRole.PRODUCER.getCode(), t.getProducer().getCode()));
                    }

                    PlanBatchType planBatchType = t.getBusinessOperation().getPlanBatchType();

                    if ((planBatchType == PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION
                            || planBatchType == PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION)
                            && purchaseContractFilled) {

                        partners.add(new PartnerDto(PartnerRole.PRINCIPAL.getCode(),
                                t.getPurchaseContract().getCustomer().getCode()));
                    }

                    if (planBatchType != PlanBatchType.OIL_PRODUCTS) {
                        partners.add(new PartnerDto(PartnerRole.CONSIGNOR.getCode(), t.getConsignor().getCode()));
                    }

                    //TODO: required collection workaround
                    if (partners.isEmpty()) {
                        partners.add(new PartnerDto("", ""));
                    }

                    dto.setPartners(partners);

                    dto.setCompounded(t.getCompoundType() != null
                            ? true
                            : null);

                    //TODO: check fields - compounded sign (?) and route

                    return dto;
                })
                .collect(toList());
    }

    @Override
    public Collection<IntegrationRequestBody> convert(Collection<PlanBatch> entity,
                                                      Collection<PlanBatchDto> requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        Collection<IntegrationRequestBody> bodies = new ArrayList<>(entity.size());

        for (PlanBatch planBatch : entity) {
            Optional<PlanBatchDto> dto = find(planBatch, requestDto);
            if (dto.isPresent()) {
                bodies.add(convert(planBatch, dto.get(), objectMapper));
            } else {
                log.error("Integration plan batch DTO {} not found", planBatch.getId());
            }
        }

        return bodies;
    }

    private IntegrationRequestBody convert(PlanBatch planBatch,
                                           PlanBatchDto dto,
                                           ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(planBatch.getId().toString());
        integrationRequestBody.setEntityIntegrationVersion(planBatch.getIntegrationVersion());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(dto));

        return integrationRequestBody;
    }

    private void setDeparturePoint(PlanBatchDto dto, PlanBatch entity) {
        BusinessOperation businessOperation = entity.getBusinessOperation();

        if (businessOperation.getPlanBatchType() == PlanBatchType.PURCHASING_BATCH) {
            dto.setDeparturePointCode(ObjectUtils.extractField(entity.getDestinationPoint(), RouteNode::getCode));
        } else if (businessOperation.isTransportable()
                && SEA.equals(businessOperation.getShipmentCondition().getCode())) {
            dto.setDeparturePointCode(ObjectUtils.extractField(entity.getDeparturePort(), RouteNode::getCode));
        } else {
            dto.setDeparturePointCode(ObjectUtils.extractField(entity.getDeparturePoint(), RouteNode::getCode));
        }
    }

    private void setDestinationPoint(PlanBatchDto dto, PlanBatch entity) {
        BusinessOperation businessOperation = entity.getBusinessOperation();
        if (businessOperation.isDestinationPointRequired()
                && businessOperation.getPlanBatchType() != PlanBatchType.PURCHASING_BATCH) {
            dto.setDestinationPointCode(ObjectUtils.extractField(entity.getDestinationPoint(), RouteNode::getCode));
        }
    }

    private Optional<PlanBatchDto> find(PlanBatch entity, Collection<PlanBatchDto> requestDto) {
        val entityId = entity.getId().toString();

        return requestDto.stream()
                .filter(d -> entityId.equals(d.getNumber()))
                .findFirst();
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
        PRODUCER("HR"),
        /**
         * Комитент/Принципал.
         */
        PRINCIPAL("PR"),
        /**
         * Грузоотправитель.
         */
        CONSIGNOR("U6");

        String code;
    }
}
