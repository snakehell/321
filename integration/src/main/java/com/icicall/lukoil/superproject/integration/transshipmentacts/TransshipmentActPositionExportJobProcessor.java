package com.icicall.lukoil.superproject.integration.transshipmentacts;

import com.fasterxml.jackson.core.type.TypeReference;
import com.icicall.ideal.jobs.api.JobProcessor;
import com.icicall.lukoil.superproject.common.integration.JobTypes;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.UUID;

/**
 * Обработчик задач по отправлению StTransshipmentAct.
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPositionExportJobProcessor implements JobProcessor<Collection<UUID>> {
    TransshipmentActExporter exporter;

    @Override
    public String getProcessingJobsType() {
        return JobTypes.ST_TRANSSHIPMENT_ACT_POSITIONS;
    }

    @SneakyThrows
    @Override
    public String processJobBody(Collection<UUID> ids) {
        UUID messageId = exporter.exportActPositions(ids);
        if (messageId != null) {
            return "Сообщение отправлено успешно.\nGUID сообщения:" + messageId;
        } else {
            return "Сообщение не было отправлено";
        }
    }

    @Override
    public TypeReference<Collection<UUID>> getJobBodyTypeReference() {
        return new TypeReference<>() {};
    }
}
