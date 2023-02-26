package com.icicall.lukoil.superproject.integration.contracts;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.supplyconditions.SupplyConditionService;
import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractType;
import com.icicall.lukoil.superproject.domain.main.contracts.DistributionChannel;
import com.icicall.lukoil.superproject.domain.main.contracts.Division;
import com.icicall.lukoil.superproject.domain.main.contracts.TradeDocumentType;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.integration.utils.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;
import static org.springframework.util.StringUtils.hasText;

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

    @Override
    public void merge(ContractDto dto, Contract entity, Status.Builder<Contract> status) {
        entity.setCode(dto.getContractNumber());

        Optional<ContractType> contractType = ContractType.find(dto.getContractType().trim());
        if (contractType.isPresent()) {
            entity.setType(contractType.get());
        } else {
            status.addValidationError("contractType",
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getContractType()));
        }

        entity.setCreationDate(dto.getCreationDate());
        entity.setUserName(dto.getUserName());

        Optional<TradeDocumentType> tradeDocumentType =
                TradeDocumentType.find(entity.getType(), dto.getDocumentType().trim());
        if (tradeDocumentType.isPresent()) {
            entity.setTradeDocumentType(tradeDocumentType.get());
        } else {
            status.addValidationError("documentType",
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getDocumentType()));
        }

        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());

        setEntityField("salesOrganization",
                dto.getSalesOrganization(),
                Optional::ofNullable,
                entity.getType() == ContractType.SD,
                entity::setSalesOrganization,
                status);

        setEntityField("distributionChannel",
                dto.getDistributionChannel(),
                DistributionChannel::find,
                entity.getType() == ContractType.SD,
                entity::setDistributionChannel,
                status);

        setEntityField("division",
                dto.getDivision(),
                Division::find,
                entity.getType() == ContractType.SD,
                entity::setDivision,
                status);

        Optional<Counterparty> customer = counterpartyService.findByCode(dto.getCustomer().trim());
        if (customer.isPresent()) {
            entity.setCustomer(customer.get());
        } else {
            status.addValidationError("customer",
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getCustomer()));
        }

        entity.setRegistryNumber(dto.getRegNumber());
        entity.setFullNumber(dto.getFullNumber());
        entity.setAdditionalAgreementNumber(dto.getAdditionalAgrNumber());
        entity.setQuantityConversionTable(dto.getQuantityConversionTable());

        Collection<ContractPosition> positions = buildPositions(entity.getPositions(), dto.getPositions(), status);
        entity.setPositions(positions);
    }

    private <T> void setEntityField(String fieldName,
                                    String value,
                                    Function<String, Optional<T>> finder,
                                    boolean requiredField,
                                    Consumer<T> valueSetter,
                                    Status.Builder<Contract> status) {
        boolean emptyValue = !hasText(value);
        if (emptyValue) {
            if (requiredField) {
                status.addValidationError(fieldName,
                        format(messagesBundle.getString(REQUIRED_FIELD), value));
            } else {
                valueSetter.accept(null);
            }
            return;
        }

        Optional<T> found = finder.apply(value.trim());
        if (found.isPresent()) {
            valueSetter.accept(found.get());
        } else {
            status.addValidationError(fieldName,
                    format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), value));
        }
    }

    private Collection<ContractPosition> buildPositions(Collection<ContractPosition> existing,
                                                        Collection<ContractPositionDto> dtos,
                                                        Status.Builder<Contract> status) {
        return dtos.stream()
                .map(dto -> {
                    Status.Message.Scope scope = Status.Message.Scope.object(dto.getContractPosition().toString());

                    ContractPosition position = findPosition(existing, dto.getContractPosition())
                            .orElseGet(ContractPosition::new);
                    position.setPositionNumber(dto.getContractPosition());

                    Optional<MaterialTechnicalResource> material =
                            materialTechnicalResourceService.findByCode(dto.getMaterialCode().trim());
                    if (material.isPresent()) {
                        position.setMaterial(material.get());
                    } else {
                        status.addValidationError(scope.getChild("materialCode"),
                                format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getMaterialCode()));
                    }

                    position.setQuantity(new BigDecimal(dto.getQuantity()));

                    Optional<Uom> uom = uomService.findByCode(dto.getUom().trim());
                    if (uom.isPresent()) {
                        position.setUom(uom.get());
                    } else {
                        status.addValidationError(scope.getChild("uom"),
                                format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getUom()));
                    }

                    Optional<SupplyCondition> supplyCondition = Optional.ofNullable(dto.getInco())
                            .map(String::trim)
                            .flatMap(supplyConditionService::findByCode);
                    if (supplyCondition.isPresent()) {
                        position.setSupplyCondition(supplyCondition.get());
                    } else if (hasText(dto.getInco())) {
                        status.addValidationError(scope.getChild("inco"),
                                format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getInco()));
                    } else {
                        position.setSupplyCondition(null);
                    }

                    Optional<SupplyDirection> supplyDirection = Optional.ofNullable(dto.getInco2())
                            .map(String::trim)
                            .flatMap(supplyDirectionService::findByCode);
                    if (supplyDirection.isPresent()) {
                        position.setSupplyDirection(supplyDirection.get());
                    } else if (hasText(dto.getInco2())) {
                        status.addValidationError(scope.getChild("inco2"),
                                format(messagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getInco2()));
                    } else {
                        position.setSupplyDirection(null);
                    }

                    boolean deleted = Optional.ofNullable(dto.getDeleted())
                            .map(String::trim)
                            .filter("X"::equals)
                            .isPresent();
                    position.setDeleted(deleted);

                    return position;
                })
                .collect(Collectors.toList());
    }

    private Optional<ContractPosition> findPosition(Collection<ContractPosition> existing, int positionNumber) {
        return existing.stream()
                .filter(p -> p.getPositionNumber() == positionNumber)
                .findFirst();
    }
}
