package com.icicall.lukoil.superproject.domain.main.freightconditions;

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
import java.util.UUID;

/**
 * Условие фрахта.
 */
@Entity
@Audited
@Table(name = "freight_conditions")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FreightCondition {

    /**
     * Id.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Условие фрахта.
     */
    @Column(name = "name", nullable = false, unique = true)
    String name;

    /**
     * Признак активности.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;
}
