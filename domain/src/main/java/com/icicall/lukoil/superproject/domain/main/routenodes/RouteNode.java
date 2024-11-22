package com.icicall.lukoil.superproject.domain.main.routenodes;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Транспортные узлы (Справочник КССС "Транспортные узлы").
 */
@Entity
@Table(name = "route_nodes")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class RouteNode {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @ToString.Include
    UUID id = UUID.randomUUID();

    /**
     * Код КССС.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    @ToString.Include
    String code;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    @ToString.Include
    String name;

    /**
     * Наименование (англ).
     */
    @Column(name = "english_name")
    String englishName;

    /**
     * Поле KNOTE в таблице LTRANS.EL_K_ROUTE_NODE.
     */
    @Column(name = "knote")
    String knote;

    /**
     * Поле STREKL в таблице LTRANS.EL_K_ROUTE_NODE.
     */
    @Column(name = "railway_name")
    String railwayName;

    /**
     * Поле S_FLAG в таблице LTRANS.EL_K_ROUTE_NODE.
     */
    @Column(name = "active", nullable = false)
    boolean active;

    /**
     * Номер СИКН.
     */
    @Column(name = "sikn_number")
    Integer siknNumber;

    /**
     * Тип транспортировки, связанный с этим Транспортным узлом.
     */
    @Column(name = "transportation_type")
    @Enumerated(EnumType.STRING)
    TransportationType transportationType;

    /**
     * Тип груза.
     */
    @Column(name = "cargo_type")
    @Enumerated(EnumType.STRING)
    CargoType cargoType;
}
