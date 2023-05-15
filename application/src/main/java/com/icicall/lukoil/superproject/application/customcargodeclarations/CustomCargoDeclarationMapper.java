package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_CONTRACT;
import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_COUNTERPARTY;
import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_SUPPLY_CONDITION;
import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_SUPPLY_DIRECTION;

@Mapper(uses = CustomCargoDeclarationPositionMapper.class)
public abstract class CustomCargoDeclarationMapper implements
        DtoMapper<CustomCargoDeclaration, CustomCargoDeclarationDto> {
    @Mapping(target = "contractNumber", source = "contract", qualifiedByName = EXTRACT_CONTRACT)
    @Mapping(target = "recipient", source = "recipient", qualifiedByName = EXTRACT_COUNTERPARTY)
    @Mapping(target = "customer", source = "customer", qualifiedByName = EXTRACT_COUNTERPARTY)
    @Mapping(target = "supplyCondition", source = "supplyCondition", qualifiedByName = EXTRACT_SUPPLY_CONDITION)
    @Mapping(target = "supplyDirection", source = "supplyDirection", qualifiedByName = EXTRACT_SUPPLY_DIRECTION)
    public abstract CustomCargoDeclarationDto mapToDto(CustomCargoDeclaration customCargoDeclaration);

    @Named(EXTRACT_CONTRACT)
    String extractContract(Contract contract) {
        if (contract != null) {
            return contract.getCode();
        }

        return null;
    }

    @Named(EXTRACT_COUNTERPARTY)
    String extractCounterparty(Counterparty counterparty) {
        if (counterparty != null) {
            return counterparty.getName();
        }

        return null;
    }

    @Named(EXTRACT_SUPPLY_CONDITION)
    String extractSupplyCondition(SupplyCondition supplyCondition) {
        if (supplyCondition != null) {
            return supplyCondition.getName();
        }

        return null;
    }

    @Named(EXTRACT_SUPPLY_DIRECTION)
    String extractSupplyDirection(SupplyDirection supplyDirection) {
        if (supplyDirection != null) {
            return supplyDirection.getName();
        }

        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_CONTRACT = "extractContact";
        static final String EXTRACT_COUNTERPARTY = "extractCounterparty";
        static final String EXTRACT_SUPPLY_CONDITION = "extractSupplyCondition";
        static final String EXTRACT_SUPPLY_DIRECTION = "extractSupplyDirection";
    }
}
