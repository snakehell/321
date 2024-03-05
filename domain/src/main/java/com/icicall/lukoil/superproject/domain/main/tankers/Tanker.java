package com.icicall.lukoil.superproject.domain.main.tankers;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Танкеры (Справочник "Танкеры").
 */
@Entity
@Table(name = "tankers")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Tanker {
    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    @EqualsAndHashCode.Include
    Integer id;

    /**
     * Идентификатор ИМО.
     */
    @Column(name = "imo")
    Integer imo;

    /**
     * MMSI.
     */
    @Column(name = "mmsi")
    Integer mmsi;

    /**
     * Название танкера на английском языке.
     */
    @Column(name = "name")
    String englishName;

    /**
     * Название танкера.
     */
    @Column(name = "name_ru")
    String name;

    /**
     * История переименований.
     */
    @Column(name = "ex_name")
    String nameHistory;

    /**
     * Статус.
     */
    @Column(name = "status")
    String status;

    /**
     * Старый тип танкера.
     */
    @Column(name = "type")
    String oldType;

    /**
     * Старый подтип.
     */
    @Column(name = "sub_type")
    String oldSubType;

    /**
     * Старый под-подтип.
     */
    @Column(name = "sub_sub_type")
    String oldSubSubType;

    /**
     * Тип танкера.
     */
    @ManyToOne
    @JoinColumn(name = "tanker_type_id")
    TankerType type;

    /**
     * Подтип.
     */
    @ManyToOne
    @JoinColumn(name = "tanker_sub_type_id")
    TankerSubType subType;

    /**
     * Под-подтип.
     */
    @ManyToOne
    @JoinColumn(name = "tanker_sub_sub_type_id")
    TankerSubSubType subSubType;

    /**
     * Максимальный объем.
     */
    @Column(name = "dwt")
    BigDecimal dwt;

    /**
     * Длина танкера.
     */
    @Column(name = "loa")
    BigDecimal loa;

    /**
     * Ширина танкера.
     */
    @Column(name = "beam")
    BigDecimal beam;

    /**
     * Дата постройки.
     */
    @Column(name = "built")
    LocalDate buildDate;

    /**
     * Флаг.
     */
    @Column(name = "flag")
    String flag;

    /**
     * Тип корпуса.
     */
    @Column(name = "hull_type")
    String hullType;

    /**
     * Дата начала названия.
     */
    @Column(name = "name_start_date")
    LocalDate nameStartDate;

    /**
     * Дата окончания названия.
     */
    @Column(name = "name_end_date")
    LocalDate nameEndDate;

    /**
     * Максимальная осадка.
     */
    @Column(name = "draught")
    BigDecimal draught;

    /**
     * Владелец.
     */
    @Column(name = "registered_owner")
    String owner;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;

    /**
     * Черновик.
     */
    @Column(name = "draft", nullable = false)
    boolean draft = false;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    @EqualsAndHashCode.Include
    Instant lastChangeTimestamp;

    /**
     * Список названий танкера.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tanker", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<TankerName> tankerNames = new ArrayList<>();

    public void setTankerNames(Collection<TankerName> names) {
        this.tankerNames.clear();

        if (names != null) {
            names.forEach(p -> p.setTanker(this));
            this.tankerNames.addAll(names);
        }
    }
}
