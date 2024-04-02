package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;

@Mapper
public abstract class LoadingInstructionUnloadPointCopyStrategy
        implements CopyStrategy<LoadingInstructionUnloadPointDto> {
}
