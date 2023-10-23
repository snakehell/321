package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Связь типов действия и операций.
 */
@Entity
@Table(name = "transshipment_action_type_settings")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActionTypeSettings {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Тип действия.
     */
    @Column(name = "action_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ActionType actionType;

    /**
     * Тип операции.
     */
    @Column(name = "operation", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Operation operation;

    /**
     * Хоз. операция.
     */
    @ManyToOne
    @JoinColumn(name = "business_operation_id")
    BusinessOperation businessOperation;
}
