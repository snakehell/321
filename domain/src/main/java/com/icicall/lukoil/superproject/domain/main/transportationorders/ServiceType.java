package com.icicall.lukoil.superproject.domain.main.transportationorders;

import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Типы транспортных услуг (Справочник ТН).
 */
@Entity
@Table(name = "service_types")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class ServiceType {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Код.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    String code;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Сопутствующая услуга (справочник КССС «ТМЦ и услуги»).
     * Например, агентское вознаграждение за орг-ию транспортировки нефти.
     */
    @ManyToOne
    @JoinColumn(name = "attendant_service_id")
    MaterialTechnicalResource attendantService;
}
