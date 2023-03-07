package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationPositionDto;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclarationPosition;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationPositionMapper.MethodNames.EXTRACT_UOM;

@Mapper
public abstract class CustomCargoDeclarationPositionMapper {

    @Mapping(source = "uom", target = "uom", qualifiedByName = EXTRACT_UOM)
    abstract CustomCargoDeclarationPositionDto mapToDto(CustomCargoDeclarationPosition position);

    @Named(EXTRACT_UOM)
    String extractUom(Uom uom) {
        if (uom != null) {
            return uom.getName();
        }

        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_UOM = "extractUom";
    }
}
