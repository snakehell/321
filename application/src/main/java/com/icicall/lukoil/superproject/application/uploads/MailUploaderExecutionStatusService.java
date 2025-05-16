package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.MailUploaderExecutionStatusDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailUploaderExecutionStatusService {
    MailUploaderExecutionStatuses mailUploaderExecutionStatuses;

    @Transactional
    public void updateExecutionStatus(LocalDateTime lastExecutionTimestamp) {
        mailUploaderExecutionStatuses.update(lastExecutionTimestamp);
    }

    public Optional<MailUploaderExecutionStatusDto> findExecutionStatus() {
        return mailUploaderExecutionStatuses.findExecutionStatus()
                .map(st -> new MailUploaderExecutionStatusDto(
                        LocalDateTime.ofInstant(st.getLastExecutionTimestamp(), ZoneId.systemDefault()),
                        StringUtils.split(st.getAdditionalMessagesToUpload(), ";")
                ));
    }
}
