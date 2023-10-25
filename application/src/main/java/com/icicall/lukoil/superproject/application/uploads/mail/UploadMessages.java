package com.icicall.lukoil.superproject.application.uploads.mail;

import com.icicall.lukoil.superproject.domain.main.uploads.mail.UploadMessage;

import javax.validation.constraints.NotBlank;
import java.util.Optional;

public interface UploadMessages {

    boolean isAlreadyProcessed(@NotBlank String messageId);

    UploadMessage add(UploadMessage uploadMessage);

    Optional<UploadMessage> findByMessageId(@NotBlank String messageId);
}
