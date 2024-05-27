package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadCommentDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.TankerloadComment;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class TankerloadCommentMapper
        extends AbstractEntityMapper<TankerloadComment, TankerloadCommentDto, UUID>
        implements DtoMapper<TankerloadComment, TankerloadCommentDto>  {
    protected TankerloadComment newInstance() {
        return new TankerloadComment();
    }
}
