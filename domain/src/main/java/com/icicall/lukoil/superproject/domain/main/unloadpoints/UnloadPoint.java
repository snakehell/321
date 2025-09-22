package com.icicall.lukoil.superproject.domain.main.unloadpoints;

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
 * Пункт разгрузки.
 */
@Entity
@Table(name = "unload_points")
@Audited
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UnloadPoint {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Пункт разгрузки.
     */
    @Column(name = "destination", nullable = false, unique = true)
    @NotBlank
    String destination;

    /**
     * Признак активности записи.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;
}
