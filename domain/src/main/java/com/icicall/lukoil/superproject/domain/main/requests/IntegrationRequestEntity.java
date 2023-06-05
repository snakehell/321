package com.icicall.lukoil.superproject.domain.main.requests;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "integration_request_entities")
@IdClass(IntegrationRequestEntity.Id.class)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IntegrationRequestEntity {
    @javax.persistence.Id
    @ManyToOne
    @JoinColumn(name = "integration_request_id", nullable = false)
    @EqualsAndHashCode.Include
    @NotNull
    IntegrationRequest integrationRequest;

    @javax.persistence.Id
    @Column(name = "entity_id", nullable = false)
    @EqualsAndHashCode.Include
    @NotBlank
    String entityId;

    @Column(name = "entity_integration_version")
    @EqualsAndHashCode.Include
    Instant entityIntegrationVersion;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        IntegrationRequest integrationRequest;
        String entityId;
    }

    public IntegrationRequestEntity(String entityId, Instant entityIntegrationVersion) {
        this.entityId = entityId;
        this.entityIntegrationVersion = entityIntegrationVersion;
    }
}
