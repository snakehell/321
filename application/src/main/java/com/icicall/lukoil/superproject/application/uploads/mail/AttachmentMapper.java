package com.icicall.lukoil.superproject.application.uploads.mail;

import com.icicall.lukoil.superproject.common.uploads.mail.AttachmentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.mail.Attachment;
import org.mapstruct.Mapper;

@Mapper
public abstract class AttachmentMapper {

    abstract Attachment mapToDto(AttachmentDto attachmentDto);
}
