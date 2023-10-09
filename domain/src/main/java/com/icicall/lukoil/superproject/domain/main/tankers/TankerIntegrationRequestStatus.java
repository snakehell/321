package com.icicall.lukoil.superproject.domain.main.tankers;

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
@Table(name = "tanker_integration_request_statuses")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class TankerIntegrationRequestStatus extends IntegrationRequestStatus {

    public TankerIntegrationRequestStatus(IntegrationRequest integrationRequest, String entityId) {
        super(integrationRequest, entityId);
    }

    public TankerIntegrationRequestStatus(IntegrationRequest integrationRequest, Tanker entity) {
        this(integrationRequest, String.valueOf(entity.getId()));
    }
}
