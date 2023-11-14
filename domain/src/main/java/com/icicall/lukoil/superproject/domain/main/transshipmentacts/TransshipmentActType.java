package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Типы актов слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "transshipment_act_types")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActType {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Наименование типа акта.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Тип действия.
     * RECEIPT (прием)
     * DISPATCH (отгрузка)
     * COMMISSION_ACCEPTANCE (прием на комиссию)
     */
    @Column(name = "action_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ActionType actionType;

    /**
     * Признак стороннего документа.
     */
    @Column(name = "outside", nullable = false)
    @NotNull
    boolean outside;

    /**
     * Условия отгрузки.
     */
    @ManyToMany
    @JoinTable(name = "transshipment_act_type_shipment_conditions",
            joinColumns = @JoinColumn(name = "transshipment_act_type_id"),
            inverseJoinColumns = @JoinColumn(name = "shipment_condition_id"))
    List<ShipmentCondition> shipmentConditions = new ArrayList<>();
}
