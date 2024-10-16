package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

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
import java.util.UUID;

@Entity
@Table(name = "transshipment_act_integration_request_statuses")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class TransshipmentActIntegrationRequestStatus extends IntegrationRequestStatus {

    public TransshipmentActIntegrationRequestStatus(IntegrationRequest integrationRequest, String entityId) {
        super(integrationRequest, entityId);
    }

    public TransshipmentActIntegrationRequestStatus(IntegrationRequest integrationRequest, UUID entityId) {
        this(integrationRequest, String.valueOf(entityId));
    }

    public TransshipmentActIntegrationRequestStatus(IntegrationRequest integrationRequest, TransshipmentAct entity) {
        this(integrationRequest, entity.getId());
    }
}
