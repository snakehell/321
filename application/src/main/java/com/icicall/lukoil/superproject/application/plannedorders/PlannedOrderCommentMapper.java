package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderComment;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class PlannedOrderCommentMapper
        extends AbstractEntityMapper<PlannedOrderComment, PlannedOrderCommentDto, UUID>
        implements DtoMapper<PlannedOrderComment, PlannedOrderCommentDto> {
}
