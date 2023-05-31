package com.icicall.lukoil.superproject.application.uploads.mail;

import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.domain.main.uploads.mail.UploadMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotBlank;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadMessageService {

    UploadMessages uploadMessages;
    UploadMessageMapper mapper;

    public boolean isAlreadyProcessed(@NotBlank String messageId) {
        return uploadMessages.isAlreadyProcessed(messageId);
    }

    @Transactional
    public UploadMessage save(UploadMessageDto uploadMessageDto) {
        return uploadMessages.add(mapper.mapToEntity(uploadMessageDto));
    }
}
