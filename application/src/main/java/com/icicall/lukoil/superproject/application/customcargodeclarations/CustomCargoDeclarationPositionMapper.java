package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationPositionDto;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclarationPosition;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationPositionMapper.MethodNames.EXTRACT_TEMPORARY_CCD_NUMBER;
import static com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationPositionMapper.MethodNames.EXTRACT_UOM;

@Mapper
public abstract class CustomCargoDeclarationPositionMapper
        extends AbstractEntityMapper<CustomCargoDeclarationPosition, CustomCargoDeclarationPositionDto, UUID>
        implements DtoMapper<CustomCargoDeclarationPosition, CustomCargoDeclarationPositionDto> {

    @Override
    @Mapping(source = "uom", target = "uom", qualifiedByName = EXTRACT_UOM)
    @Mapping(target = "temporaryCustomDeclaration", source = "temporaryCustomDeclaration",
            qualifiedByName = EXTRACT_TEMPORARY_CCD_NUMBER)
    public abstract CustomCargoDeclarationPositionDto mapToDto(CustomCargoDeclarationPosition position);

    @Override
    @FullMapping
    @Mapping(target = "uom", ignore = true)
    @Mapping(target = "customCargoDeclaration", ignore = true)
    @Mapping(target = "temporaryCustomDeclaration", ignore = true)
    public abstract CustomCargoDeclarationPosition mapToEntity(CustomCargoDeclarationPositionDto dto);

    @Named(EXTRACT_UOM)
    String extractUom(Uom uom) {
        if (uom != null) {
            return uom.getName();
        }

        return null;
    }

    @Named(EXTRACT_TEMPORARY_CCD_NUMBER)
    String extractTemporaryCcdNumber(CustomCargoDeclaration temporaryCcd) {
        if (temporaryCcd != null) {
            return temporaryCcd.getNumber();
        }

        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_UOM = "extractUom";
        static final String EXTRACT_TEMPORARY_CCD_NUMBER = "extractTemporaryCcdNumber";
    }
}
