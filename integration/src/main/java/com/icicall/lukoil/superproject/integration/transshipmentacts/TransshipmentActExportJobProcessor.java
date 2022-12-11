package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.fasterxml.jackson.core.type.TypeReference;
import com.icicall.ideal.jobs.api.JobProcessor;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentAct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.UUID;

/**
 * Обработчик задач по отправлению e-mail.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActExportJobProcessor implements JobProcessor<Collection<TransshipmentAct>> {
    TransshipmentActExporter exporter;

    @Override
    public String getProcessingJobsType() {
        return TransshipmentAct.Constants.JOB_TYPE;
    }

    @SneakyThrows
    @Override
    public String processJobBody(Collection<TransshipmentAct> acts) {
        UUID messageId = exporter.export(acts);
        if (messageId != null) {
            return "Сообщение отправлено успешно.\nGUID сообщения:" + messageId;
        } else {
            return "Сообщение не было отправлено";
        }
    }

    @Override
    public TypeReference<Collection<TransshipmentAct>> getJobBodyTypeReference() {
        return new TypeReference<>() {};
    }
}
