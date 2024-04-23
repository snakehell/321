package com.icicall.lukoil.superproject.domain.main.userrestrictions;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.UUID;

/**
 * Ограничение доступных транспортных узлов для пользователя.
 */
@Entity
@Table(name = "user_restriction_route_nodes")
@Audited
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserRestrictionRouteNodes {

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Ограничение по пункту отправления.
     */
    @ManyToOne
    @JoinColumn(name = "departure_point_id")
    RouteNode departurePoint;

    /**
     * Ограничение по пункту назначения.
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;
}
