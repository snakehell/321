package com.icicall.lukoil.superproject.integration.customcargodeclarations;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationService;
import com.icicall.lukoil.superproject.application.customcargodeclarations.types.CustomDeclarationTypeService;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclarationPosition;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclarationSubPosition;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomCargoDeclarationMergeStrategy
        implements DtoMergeStrategy<CustomCargoDeclarationDto, CustomCargoDeclaration> {

    UomService uomService;
    ContractService contractService;
    CounterpartyService counterpartyService;
    SupplyConditionService supplyConditionService;
    SupplyDirectionService supplyDirectionService;
    CustomCargoDeclarationService customCargoDeclarationService;
    CustomDeclarationTypeService customDeclarationTypeService;
    TransshipmentActService transshipmentActService;

    ResourceBundle messageBundle;

    @Override
    public void merge(CustomCargoDeclarationDto dto,
                      CustomCargoDeclaration entity,
                      Status.Builder<CustomCargoDeclaration> status) {
        entity.setNumber(dto.getCustomCargoDeclarationId());

        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.contractNumber,
                dto.getContractNumber(),
                contractService::findByCode,
                true,
                entity::setContract,
                status,
                messageBundle);

        entity.setContractRegNumber(dto.getContractRegNumber());
        entity.setCountryCode(dto.getCountryCode());

        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.recipient,
                dto.getRecipient(),
                counterpartyService::findByCode,
                true,
                entity::setRecipient,
                status,
                messageBundle);
        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.customer,
                dto.getCustomer(),
                counterpartyService::findByCode,
                true,
                entity::setCustomer,
                status,
                messageBundle);
        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.inco,
                dto.getInco(),
                supplyConditionService::findByCode,
                true,
                entity::setSupplyCondition,
                status,
                messageBundle);

        if (!StringUtils.hasText(dto.getInco2())) {
            EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.inco2Text,
                    dto.getInco2Text(),
                    Optional::ofNullable,
                    true,
                    entity::setSupplyDirectionText,
                    status,
                    messageBundle);
        } else {
            EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.inco2,
                    dto.getInco2(),
                    supplyDirectionService::findByCode,
                    false,
                    entity::setSupplyDirection,
                    status,
                    messageBundle);

            entity.setSupplyDirectionText(dto.getInco2Text());
        }

        entity.setExternalNumber(dto.getExternalCustomCargoDeclarationNumber());

        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.type,
                dto.getType(),
                customDeclarationTypeService::findByCode,
                true,
                entity::setType,
                status,
                messageBundle);

        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.producer,
                dto.getProducer(),
                counterpartyService::findByCode,
                true,
                entity::setConsignor,
                status,
                messageBundle);

        entity.setRegistrationDate(dto.getRegistrationDate());

        EntityUtils.setFieldValue(CustomCargoDeclarationDto.Fields.commissionContractNumber,
                dto.getCommissionContractNumber(),
                contractService::findByCode,
                false,
                entity::setCommissionContract,
                status,
                messageBundle);

        var positions = buildPositions(entity.getPositions(), dto.getPositions(), status);
        entity.setPositions(positions);
    }

    private Collection<CustomCargoDeclarationPosition> buildPositions(
                                                            Collection<CustomCargoDeclarationPosition> existing,
                                                            Collection<CustomCargoDeclarationPositionDto> dtos,
                                                            Status.Builder<CustomCargoDeclaration> status) {
        return dtos.stream()
                .map(dto -> {
                    var scope = Status.Message.Scope.object(dto.getCustomCargoDeclarationPosition().toString());

                    var position = findPosition(existing, dto.getCustomCargoDeclarationPosition())
                            .orElseGet(CustomCargoDeclarationPosition::new);

                    position.setPositionNumber(dto.getCustomCargoDeclarationPosition());
                    position.setQuantity(dto.getQuantity());

                    EntityUtils.setFieldValue(scope.getChild(CustomCargoDeclarationPositionDto.Fields.uomCode),
                            dto.getUomCode(),
                            uomService::findByCode,
                            true,
                            position::setUom,
                            status,
                            messageBundle);

                    position.setStatisticalItemNumber(dto.getStatisticalItemNumber());
                    position.setDescription(dto.getDescription());
                    position.setGrossWeight(dto.getGrossWeight());
                    position.setNetWeight(dto.getNetWeight());

                    EntityUtils.setFieldValue(scope.getChild(
                            CustomCargoDeclarationPositionDto.Fields.temporaryCustomDeclaration),
                            dto.getTemporaryCustomDeclaration(),
                            customCargoDeclarationService::findByNumber,
                            false,
                            position::setTemporaryCustomDeclaration,
                            status,
                            messageBundle);

                    var subPositions = buildSubPositions(dto.getSubPositions(), scope, status);
                    position.setSubPositions(subPositions);

                    return position;

                })
                .collect(Collectors.toList());
    }

    private Collection<CustomCargoDeclarationSubPosition> buildSubPositions(
            Collection<CustomCargoDeclarationSubPositionDto> dtos,
            Status.Message.Scope positionScope,
            Status.Builder<CustomCargoDeclaration> status) {
        return dtos.stream()
                .map(dto -> {
                    var scope = positionScope.getChild(dto.toString());

                    var subPosition = new CustomCargoDeclarationSubPosition();
                    subPosition.setQuantity(dto.getQuantity());

                    EntityUtils.setFieldValue(scope.getChild(CustomCargoDeclarationSubPositionDto.Fields.uom),
                            dto.getUom(),
                            uomService::findByCode,
                            true,
                            subPosition::setUom,
                            status,
                            messageBundle);

                    EntityUtils.setFieldValue(scope.getChild(CustomCargoDeclarationSubPositionDto.Fields.actId),
                            dto.getActId(),
                            o -> transshipmentActService.find(TransshipmentActSearchCriteria.builder()
                                            .ids(List.of(UUID.fromString(o)))
                                            .build()),
                            true,
                            subPosition::setAct,
                            status,
                            messageBundle);

                    return subPosition;

                })
                .collect(Collectors.toList());
    }

    private Optional<CustomCargoDeclarationPosition> findPosition(Collection<CustomCargoDeclarationPosition> existing,
                                                                  int positionNumber) {
        return existing.stream()
                .filter(p -> p.getPositionNumber() == positionNumber)
                .findFirst();
    }
}
