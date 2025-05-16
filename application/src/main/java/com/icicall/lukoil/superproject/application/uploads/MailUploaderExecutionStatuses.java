package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.domain.main.uploads.MailUploaderExecutionStatus;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MailUploaderExecutionStatuses {

    Optional<MailUploaderExecutionStatus> findExecutionStatus();

    void update(LocalDateTime lastExecutionTimestamp);
}
