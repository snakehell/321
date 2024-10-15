package com.icicall.lukoil.superproject.domain.main.settings.reportsettings;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Entity
@Table(name = "linked_plan_batches_report_settings")
@IdClass(LinkedPlanBatchesReportSettings.Id.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LinkedPlanBatchesReportSettings {

    @javax.persistence.Id
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull
    Type type;

    @javax.persistence.Id
    @Column(name = "service_code", nullable = false)
    @NotBlank
    String serviceCode;

    @javax.persistence.Id
    @Column(name = "currency_code", nullable = false)
    @NotBlank
    String currencyCode;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        Type type;
        String serviceCode;
        String currencyCode;
    }

    public enum Type {
        TRANSPORTATION,
        DISPATCHING,
        EURO_TRANSPORTATION
    }
}
