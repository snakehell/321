package com.icicall.lukoil.superproject.domain.main.inventories;

import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Акты инвентаризации.
 */
@Entity
@Table(name = "inventories")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Inventory {
    /**
     * Уникальный идентификатор акта.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер акта инвентаризации.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Дата акта инвентаризации.
     */
    @Column(name = "date", nullable = false)
    @NotNull
    LocalDate date;

    /**
     * Пункт перевалки (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "transshipment_point_id", nullable = false)
    @NotNull
    RouteNode transshipmentPoint;

    /**
     * Статус согласования акта.
     */
    @Embedded
    Approval approval;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    @EqualsAndHashCode.Include
    Instant lastChangeTimestamp;

    /**
     * Позиции акта инвентаризации.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "inventory", orphanRemoval = true)
    Set<InventoryPosition> positions = new HashSet<>();

    public void setPositions(Set<InventoryPosition> positions) {
        this.positions.clear();

        if (positions != null) {
            positions.forEach(p -> p.setInventory(this));
            this.positions.addAll(positions);
        }
    }
}
