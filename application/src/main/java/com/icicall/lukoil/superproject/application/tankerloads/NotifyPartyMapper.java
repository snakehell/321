package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.NotifyPartyDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.NotifyParty;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class NotifyPartyMapper extends AbstractEntityMapper<NotifyParty, NotifyPartyDto, UUID>
        implements DtoMapper<NotifyParty, NotifyPartyDto> {

    @Override
    protected NotifyParty newInstance() {
        return new NotifyParty();
    }
}
