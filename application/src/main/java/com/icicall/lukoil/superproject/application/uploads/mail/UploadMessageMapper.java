package com.icicall.lukoil.superproject.application.uploads.mail;

import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.domain.main.uploads.mail.UploadMessage;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageMapper.MethodNames.CONVERT_TO_INSTANT;

@Mapper(uses = AttachmentMapper.class)
public abstract class UploadMessageMapper {
    @Mapping(target = "createdTimestamp", ignore = true)
    @Mapping(target = "sentTimestamp", source = "sentDate", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "receivedTimestamp", source = "receivedDate", qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "uploadTimestamp", source = "uploadTimestamp", qualifiedByName = CONVERT_TO_INSTANT)
    abstract UploadMessage mapToEntity(UploadMessageDto dto);

    @Named(CONVERT_TO_INSTANT)
    Instant convertToInstant(LocalDateTime localDateTime) {
        if (localDateTime != null) {
            return Instant.from(localDateTime.atZone(ZoneId.systemDefault()));
        }
        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_TO_INSTANT = "convertToInstant";
    }
}
