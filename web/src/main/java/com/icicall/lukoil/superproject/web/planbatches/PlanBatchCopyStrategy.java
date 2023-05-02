package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;

@Mapper
public abstract class PlanBatchCopyStrategy implements CopyStrategy<PlanBatchDto> {
}
