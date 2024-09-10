package com.icicall.lukoil.superproject.domain.main.buyerrequirements;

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
 * Требование покупателя.
 */
@Entity
@Table(name = "buyer_requirements")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BuyerRequirement {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Название требования.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Текст требования.
     */
    @Column(name = "requirement_text", nullable = false)
    @NotBlank
    String requirementText;

    /**
     * Признак активности.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;
}
