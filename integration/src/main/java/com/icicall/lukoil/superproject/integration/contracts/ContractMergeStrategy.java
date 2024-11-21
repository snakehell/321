package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractType;
import com.icicall.lukoil.superproject.domain.main.contracts.DistributionChannel;
import com.icicall.lukoil.superproject.domain.main.contracts.Division;
import com.icicall.lukoil.superproject.domain.main.contracts.IncotermsItem;
import com.icicall.lukoil.superproject.domain.main.contracts.TradeDocumentType;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.FIELDS_MISMATCHED;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractMergeStrategy implements DtoMergeStrategy<ContractDto, Contract> {
    ResourceBundle messagesBundle;
    CounterpartyService counterpartyService;
    MaterialTechnicalResourceService materialTechnicalResourceService;
    UomService uomService;
    SupplyConditionService supplyConditionService;
    SupplyDirectionService supplyDirectionService;
    OilTypeService oilTypeService;

    @Override
    public void merge(ContractDto dto, Contract entity, Status.Builder<Contract> status) {
        entity.setCode(dto.getContractNumber());

        EntityUtils.setFieldValue(ContractDto.Fields.contractType,
                dto.getContractType(),
                ContractType::find,
                true,
                entity::setType,
                status,
                messagesBundle);

        entity.setCreationDate(dto.getCreationDate());
        entity.setUserName(dto.getUserName());

        EntityUtils.setFieldValue(ContractDto.Fields.documentType,
                dto.getDocumentType(),
                TradeDocumentType::find,
                true,
                entity::setTradeDocumentType,
                status,
                messagesBundle);

        if (entity.getType() != null
                && entity.getTradeDocumentType() != null
                && !entity.getTradeDocumentType().getContractTypes().contains(entity.getType())) {
            status.addValidationError(ContractDto.Fields.documentType,
                    format(messagesBundle.getString(FIELDS_MISMATCHED), dto.getDocumentType(), dto.getContractType()));
        }

        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());

        EntityUtils.setFieldValue(ContractDto.Fields.salesOrganization,
                dto.getSalesOrganization(),
                Optional::ofNullable,
                entity.getType() == ContractType.SD,
                entity::setSalesOrganization,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(ContractDto.Fields.distributionChannel,
                dto.getDistributionChannel(),
                DistributionChannel::find,
                entity.getType() == ContractType.SD,
                entity::setDistributionChannel,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(ContractDto.Fields.division,
                dto.getDivision(),
                Division::find,
                entity.getType() == ContractType.SD,
                entity::setDivision,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(ContractDto.Fields.customer,
                dto.getCustomer(),
                counterpartyService::findByCode,
                true,
                entity::setCustomer,
                status,
                messagesBundle);

        entity.setRegistryNumber(dto.getRegNumber());
        entity.setFullNumber(dto.getFullNumber());
        entity.setAdditionalAgreementNumber(dto.getAdditionalAgrNumber());
        entity.setQuantityConversionTable(dto.getQuantityConversionTable());
        entity.setParentContractNumber(dto.getParentContractNumber());
        entity.setOilTypes(buildOilTypes(dto.getOilTypesItems(), status));

        Collection<ContractPosition> positions = buildPositions(entity.getPositions(),
                dto.getPositions(),
                entity.getType(),
                entity.getTradeDocumentType(),
                status);
        entity.setPositions(positions);
    }

    private Collection<OilType> buildOilTypes(Collection<ContractOilTypeItemDto> oilTypes,
                                              Status.Builder<Contract> status) {
        return oilTypes.stream()
                .map(dto -> {
                    val oilType = oilTypeService.findByCode(dto.getOilType());

                    if (oilType.isPresent()) {
                        return oilType.get();
                    } else {
                        status.addValidationError(ContractOilTypeItemDto.Fields.oilType,
                                format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getOilType()));
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private Collection<ContractPosition> buildPositions(Collection<ContractPosition> existing,
                                                        Collection<ContractPositionDto> dtos,
                                                        ContractType contractType,
                                                        TradeDocumentType tradeDocumentType,
                                                        Status.Builder<Contract> status) {
        return dtos.stream()
                .map(dto -> {
                    Status.Message.Scope scope = Status.Message.Scope.object(dto.getContractPosition().toString());

                    ContractPosition position = findPosition(existing, dto.getContractPosition())
                            .orElseGet(ContractPosition::new);
                    position.setPositionNumber(dto.getContractPosition());

                    boolean nonRequiredMaterial = contractType == ContractType.MM
                            && tradeDocumentType == TradeDocumentType.SERVICES;

                    EntityUtils.setFieldValue(scope.getChild(ContractPositionDto.Fields.materialCode),
                            dto.getMaterialCode(),
                            materialTechnicalResourceService::findByCode,
                            !nonRequiredMaterial,
                            position::setMaterial,
                            status,
                            messagesBundle);

                    if (StringUtils.hasText(dto.getQuantity())) {
                        position.setQuantity(new BigDecimal(dto.getQuantity()));
                    } else {
                        position.setQuantity(null);
                    }

                    EntityUtils.setFieldValue(scope.getChild(ContractPositionDto.Fields.uom),
                            dto.getUom(),
                            uomService::findByCode,
                            true,
                            position::setUom,
                            status,
                            messagesBundle);

                    boolean deleted = Optional.ofNullable(dto.getDeleted())
                            .map(String::trim)
                            .filter("X"::equals)
                            .isPresent();
                    position.setDeleted(deleted);
                    position.setIncotermsItems(buildIncoterms(dto.getIncotermsItems(), scope, status));

                    return position;
                })
                .collect(Collectors.toList());
    }

    private Optional<ContractPosition> findPosition(Collection<ContractPosition> existing, int positionNumber) {
        return existing.stream()
                .filter(p -> p.getPositionNumber() == positionNumber)
                .findFirst();
    }

    private Collection<IncotermsItem> buildIncoterms(Collection<IncotermsItemDto> dtos,
                                                     Status.Message.Scope positionScope,
                                                     Status.Builder<Contract> status) {
        return dtos.stream()
                .map(dto -> {
                    Status.Message.Scope scope = positionScope.getChild(dto.toString());

                    IncotermsItem incotermsItem = new IncotermsItem();
                    incotermsItem.setVersion(dto.getVersion());

                    EntityUtils.setFieldValue(scope.getChild(IncotermsItemDto.Fields.inco),
                            dto.getInco(),
                            supplyConditionService::findByCode,
                            true,
                            incotermsItem::setSupplyCondition,
                            status,
                            messagesBundle);

                    EntityUtils.setFieldValue(scope.getChild(IncotermsItemDto.Fields.inco2),
                            dto.getInco2(),
                            supplyDirectionService::findByCode,
                            true,
                            incotermsItem::setSupplyDirection,
                            status,
                            messagesBundle);

                    EntityUtils.setFieldValue(scope.getChild(IncotermsItemDto.Fields.inco3),
                            dto.getInco3(),
                            supplyDirectionService::findByCode,
                            false,
                            incotermsItem::setSupplyDirectionAddition,
                            status,
                            messagesBundle);

                    return incotermsItem;
                })
                .collect(Collectors.toList());
    }
}
