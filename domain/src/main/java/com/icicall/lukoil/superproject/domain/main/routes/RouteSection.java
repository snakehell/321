package com.icicall.lukoil.superproject.domain.main.routes;

import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Секция маршрута.
 */
@Entity
@Table(name = "route_sections")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RouteSection {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Маршрут.
     */
    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    @NotNull
    Route route;

    /**
     * Порядковый номер.
     */
    @Column(name = "ordinal", nullable = false)
    @NotNull
    Integer ordinal;

    /**
     * Тарифный участок.
     */
    @ManyToOne
    @JoinColumn(name = "tariff_section_id", nullable = false)
    @NotNull
    TariffSection tariffSection;

    public RouteSection(TariffSection tariffSection) {
        this.tariffSection = tariffSection;
    }
}
