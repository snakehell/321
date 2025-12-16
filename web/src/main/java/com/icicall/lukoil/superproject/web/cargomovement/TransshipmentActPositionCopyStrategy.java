package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActPositionDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class TransshipmentActPositionCopyStrategy implements CopyStrategy<TransshipmentActPositionDto> {

    @CopyAsNew
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "copyOrNew", constant = "true")
    public abstract TransshipmentActPositionDto copyAsNew(TransshipmentActPositionDto source);
}
