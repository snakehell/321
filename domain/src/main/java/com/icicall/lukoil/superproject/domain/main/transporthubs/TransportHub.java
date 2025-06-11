package com.icicall.lukoil.superproject.domain.main.transporthubs;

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
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Пункты перевалки (представляют собой связку транспортных узлов, обслуживающих различные виды транспорта).
 */
@Entity
@Table(name = "transport_hubs")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class TransportHub {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Признак активности записи.
     */
    @Column(name = "active", nullable = false)
    boolean active = true;

    /**
     * Признак собственного терминала.
     */
    @Column(name = "own_terminal", nullable = false)
    boolean ownTerminal;

    /**
     * Составляющие транспортные узлы.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "transportHub", orphanRemoval = true)
    List<TransportHubUnit> units = new ArrayList<>();

    public void setUnits(Collection<TransportHubUnit> units) {
        this.units.clear();

        if (units != null) {
            units.forEach(rs -> rs.setTransportHub(this));
            this.units.addAll(units);
        }
    }
}
