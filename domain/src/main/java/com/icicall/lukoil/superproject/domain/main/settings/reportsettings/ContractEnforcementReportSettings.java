package com.icicall.lukoil.superproject.domain.main.settings.reportsettings;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "contract_enforcement_report_settings")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ContractEnforcementReportSettings {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull
    Type type;

    @Column(name = "value", nullable = false)
    @NotBlank
    String value;

    public enum Type {
        OUTSIDE_BILL_OF_LADING_COUNTRY_CODE,
        MISSING_MINENERGO_PORT_DESCRIPTION,
        MISSING_MINENERGO_PORT_EXTERNAL_CODE,
        DAF_CODE
    }
}
