package com.icicall.lukoil.superproject.domain.main.plannedorders;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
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
 * Заявки на планирование транспортировки магистральными трубопроводами.
 */
@Entity
@Audited
@Getter
@Setter
@Table(name = "planned_orders")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlannedOrder {

    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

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
     * Заголовок заявки.
     */
    @Column(name = "header", nullable = false)
    @NotBlank
    String header;

    /**
     * Грузоотправитель.
     */
    @ManyToOne
    @JoinColumn(name = "consignor_id")
    Counterparty consignor;

    /**
     * Тип планирования.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    PlannedOrderType type;

    /**
     * Доверенность.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authority_document_id")
    AuthorityDocument authorityDocument;

    /**
     * Адресат.
     */
    @Column(name = "addressee", nullable = false)
    @NotBlank
    String addressee;

    /**
     * Договор с перевозчиком (транспортировка).
     */
    @ManyToOne
    @JoinColumn(name = "transportation_contract_id")
    Contract transportationContract;

    /**
     * Количество приложений.
     */
    @Column(name = "appendix_number")
    Integer appendixNumber;

    /**
     * Исходящий номер заявки (изм.).
     */
    @Column(name = "changed_outgoing_number")
    String changedOutgoingNumber;

    /**
     * Дата заявки (изм.).
     */
    @Column(name = "planned_order_changed_date")
    LocalDate changedDate;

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

    /**
     * Исполнители.
     */
    @ManyToMany
    @JoinTable(name = "planned_order_executors",
            joinColumns = @JoinColumn(name = "planned_order_id"),
            inverseJoinColumns = @JoinColumn(name = "executor_id"))
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<ResponsiblePerson> executors = new ArrayList<>();

    /**
     * Комментарии заявки.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "plannedOrder", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    List<PlannedOrderComment> comments = new ArrayList<>();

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

    public void setExecutors(List<ResponsiblePerson> executors) {
        this.executors.clear();
        if (executors == null) {
            return;
        }

        this.executors.addAll(executors);
    }

    public void setComments(Collection<PlannedOrderComment> comments) {
        this.comments.clear();

        if (comments != null) {
            comments.forEach(i -> i.setPlannedOrder(this));
            this.comments.addAll(comments);
        }
    }
}
