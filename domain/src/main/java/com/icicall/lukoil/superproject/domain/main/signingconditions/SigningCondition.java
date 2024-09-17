package com.icicall.lukoil.superproject.domain.main.signingconditions;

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
 * Условие подписания.
 */
@Entity
@Audited
@Table(name = "signing_conditions")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SigningCondition {

    /**
     * Id.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false, unique = true)
    String name;

    /**
     * Признак активности.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;
}
