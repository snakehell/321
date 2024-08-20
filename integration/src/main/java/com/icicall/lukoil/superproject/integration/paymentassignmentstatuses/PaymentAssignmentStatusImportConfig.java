package com.icicall.lukoil.superproject.integration.paymentassignmentstatuses;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.paymentassignmentstatuses.PaymentAssignmentStatusService;
import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentAssignmentStatusImportConfig {
    Validator validator;
    PaymentAssignmentStatusSearchStrategy searchStrategy;
    PaymentAssignmentStatusMergeStrategy mergeStrategy;
    PaymentAssignmentStatusService paymentAssignmentStatusService;

    @Bean
    public Config<PaymentAssignmentStatusDto, PaymentAssignmentStatus>
            paymentAssignmentStatusImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                PaymentAssignmentStatus::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(paymentAssignmentStatusService.save(entity))));
    }
}
