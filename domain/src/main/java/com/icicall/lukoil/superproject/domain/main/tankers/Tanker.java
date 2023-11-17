package com.icicall.lukoil.superproject.domain.main.tankers;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Танкеры (Справочник "Танкеры").
 */
@Entity
@Table(name = "tankers")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Tanker {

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
    @Column(name = "name", nullable = false)
    @NotBlank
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
     * Тип танкера.
     */
    @Column(name = "type")
    String type;

    /**
     * Подтип.
     */
    @Column(name = "sub_type")
    String subType;

    /**
     * Под-подтип.
     */
    @Column(name = "sub_sub_type")
    String subSubType;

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
}
