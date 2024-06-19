package com.icicall.lukoil.superproject.domain.main.inspectorpermissions;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Audited
@Table(name = "inspector_permissions")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class InspectorPermission {

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Инспектор.
     */
    @ManyToOne
    @JoinColumn(name = "inspector_id", nullable = false)
    @NotNull
    Counterparty inspector;

    /**
     * Порт.
     */
    @ManyToOne
    @JoinColumn(name = "port_id", nullable = false)
    @NotNull
    RouteNode port;

    /**
     * Контракт.
     */
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    @NotNull
    Contract contract;

    /**
     * Производитель.
     */
    @ManyToOne
    @JoinColumn(name = "producer_id", nullable = false)
    @NotNull
    Counterparty producer;

    /**
     * Продукт.
     */
    @ManyToOne
    @JoinColumn(name = "product_id")
    MaterialTechnicalResource product;

    /**
     * Срок действия с.
     */
    @Column(name = "validity_period_since", nullable = false)
    @NotNull
    LocalDate validityPeriodSince;

    /**
     * Срок действия по.
     */
    @Column(name = "validity_period_till")
    LocalDate validityPeriodTill;
}
