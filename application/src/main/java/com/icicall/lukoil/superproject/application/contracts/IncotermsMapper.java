package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.common.contracts.IncotermsItemDto;
import com.icicall.lukoil.superproject.domain.main.contracts.IncotermsItem;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import static com.icicall.lukoil.superproject.application.contracts.IncotermsMapper.MethodNames.EXTRACT_SUPPLY_CONDITION;
import static com.icicall.lukoil.superproject.application.contracts.IncotermsMapper.MethodNames.EXTRACT_SUPPLY_DIRECTION;
import static com.icicall.lukoil.superproject.application.contracts.IncotermsMapper.MethodNames.EXTRACT_SUPPLY_DIRECTION_ADDITION;

@Mapper
public abstract class IncotermsMapper {
    @Mapping(target = "supplyCondition", qualifiedByName = EXTRACT_SUPPLY_CONDITION)
    @Mapping(target = "supplyDirection", qualifiedByName = EXTRACT_SUPPLY_DIRECTION)
    @Mapping(target = "supplyDirectionAddition", qualifiedByName = EXTRACT_SUPPLY_DIRECTION_ADDITION)
    abstract IncotermsItemDto mapToDto(IncotermsItem incotermsItem);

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

    @Named(EXTRACT_SUPPLY_DIRECTION_ADDITION)
    String extractSupplyDirectionAddition(SupplyDirection supplyDirection) {
        if (supplyDirection != null) {
            return supplyDirection.getName();
        }

        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_SUPPLY_CONDITION = "extractSupplyCondition";
        static final String EXTRACT_SUPPLY_DIRECTION = "extractSupplyDirection";
        static final String EXTRACT_SUPPLY_DIRECTION_ADDITION = "extractSupplyDirectionAddition";
    }
}
