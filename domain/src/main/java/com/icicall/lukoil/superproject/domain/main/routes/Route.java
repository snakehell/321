package com.icicall.lukoil.superproject.domain.main.routes;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Маршрут.
 */
@Entity
@Table(name = "routes")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Route {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Код.
     */
    @Column(name = "code", unique = true)
    String code;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Тип груза.
     */
    @Column(name = "cargo_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    CargoType cargoType;

    /**
     * Признак активности записи.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    @EqualsAndHashCode.Include
    Instant lastChangeTimestamp;

    /**
     * Порядковые номера.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "route", orphanRemoval = true)
    List<RouteSection> routeSections = new ArrayList<>();

    public Route(String code, String name, CargoType cargoType) {
        this.code = code;
        this.name = name;
        this.cargoType = cargoType;
    }

    public void setRouteSections(Collection<RouteSection> routeSections) {
        this.routeSections.clear();

        if (routeSections != null) {
            routeSections.forEach(rs -> rs.setRoute(this));
            this.routeSections.addAll(routeSections);
        }
    }
}
