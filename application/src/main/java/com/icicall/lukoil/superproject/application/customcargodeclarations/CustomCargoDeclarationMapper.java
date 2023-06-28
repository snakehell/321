package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.EntityMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_CONTRACT;
import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_SUPPLY_CONDITION;
import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationMapper.MethodNames.EXTRACT_SUPPLY_DIRECTION;

@Mapper(uses = {
        CustomCargoDeclarationPositionMapper.class,
        CounterpartyMapper.class
})
public abstract class CustomCargoDeclarationMapper
        implements EntityMapper<CustomCargoDeclaration, CustomCargoDeclarationDto>,
        DtoMapper<CustomCargoDeclaration, CustomCargoDeclarationDto> {

    @Override
    @Mapping(target = "contractNumber", source = "contract", qualifiedByName = EXTRACT_CONTRACT)
    @Mapping(target = "supplyCondition", source = "supplyCondition", qualifiedByName = EXTRACT_SUPPLY_CONDITION)
    @Mapping(target = "supplyDirection", source = "supplyDirection", qualifiedByName = EXTRACT_SUPPLY_DIRECTION)
    public abstract CustomCargoDeclarationDto mapToDto(CustomCargoDeclaration customCargoDeclaration);

    @Override
    @Mapping(target = "contract", ignore = true)
    @Mapping(target = "recipient", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "supplyCondition", ignore = true)
    @Mapping(target = "supplyDirection", ignore = true)
    public abstract CustomCargoDeclaration mapToEntity(CustomCargoDeclarationDto dto);

    @Named(EXTRACT_CONTRACT)
    String extractContract(Contract contract) {
        if (contract != null) {
            return contract.getCode();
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
        static final String EXTRACT_SUPPLY_CONDITION = "extractSupplyCondition";
        static final String EXTRACT_SUPPLY_DIRECTION = "extractSupplyDirection";
    }
}
