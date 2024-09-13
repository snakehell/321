package com.icicall.lukoil.superproject.domain.main.tankerloads;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Тип принятия груза.
 */
@Entity
@Table(name = "cargo_acceptance_types")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CargoAcceptanceType {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false, unique = true)
    @NotBlank
    String name;

    /**
     * Признак активности записи.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;
}
