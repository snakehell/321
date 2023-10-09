package com.icicall.lukoil.superproject.domain.main.planbatches;

import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "plan_batch_integration_request_statuses")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class PlanBatchIntegrationRequestStatus extends IntegrationRequestStatus {

    public PlanBatchIntegrationRequestStatus(IntegrationRequest integrationRequest, String entityId) {
        super(integrationRequest, entityId);
    }

    public PlanBatchIntegrationRequestStatus(IntegrationRequest integrationRequest, PlanBatch entity) {
        this(integrationRequest, String.valueOf(entity.getId()));
    }
}
