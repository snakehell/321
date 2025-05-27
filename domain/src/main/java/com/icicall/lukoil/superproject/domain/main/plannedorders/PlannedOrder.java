package com.icicall.lukoil.superproject.domain.main.plannedorders;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Заявки на планирование.
 */
@Entity
@Audited
@Getter
@Setter
@Table(name = "planned_orders")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrder {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Статус заявки.
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    PlannedOrderStatus status;

    /**
     * Период заявки.
     */
    @NotNull
    @Column(name = "period", columnDefinition = "date", nullable = false)
    YearMonth period;

    /**
     * Тип груза заявки.
     */
    @Column(name = "cargo_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    CargoType cargoType;

    /**
     * Исходящий номер заявки.
     */
    @Column(name = "outgoing_number", nullable = false)
    @NotBlank
    String outgoingNumber;

    /**
     * Дата письма.
     */
    @Column(name = "letter_date", nullable = false)
    @NotNull
    LocalDate letterDate;

    /**
     * Версия заявки.
     */
    @Column(name = "change_number", nullable = false)
    int changeNumber = 0;

    /**
     * Тип планирования.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    PlannedOrderType type;

    /**
     * Договор с перевозчиком (транспортировка).
     */
    @ManyToOne
    @JoinColumn(name = "transportation_contract_id")
    Contract transportationContract;

    /**
     * Настройки выведения строк и столбцов.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "plannedOrder", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    List<Setting> settings = new ArrayList<>();

    /**
     * Элементы заявки.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "plannedOrder", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    List<PlannedOrderItem> plannedOrderItems = new ArrayList<>();

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    Instant lastChangeTimestamp;

    public void setPlannedOrderItems(Collection<PlannedOrderItem> plannedOrderItems) {
        this.plannedOrderItems.clear();

        if (plannedOrderItems != null) {
            plannedOrderItems.forEach(i -> i.setPlannedOrder(this));
            this.plannedOrderItems.addAll(plannedOrderItems);
        }
    }

    public void setSettings(Collection<Setting> settings) {
        this.settings.clear();

        if (settings != null) {
            settings.forEach(i -> i.setPlannedOrder(this));
            this.settings.addAll(settings);
        }
    }
}
