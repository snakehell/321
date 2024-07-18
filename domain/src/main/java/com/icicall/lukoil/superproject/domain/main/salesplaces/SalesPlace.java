package com.icicall.lukoil.superproject.domain.main.salesplaces;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import com.icicall.lukoil.superproject.domain.main.enlargeddirections.EnlargedDirection;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Район сбыта (Справочник КССС "Районы сбыта").
 */
@Entity
@Table(name = "sales_places")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SalesPlace {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Код КССС.
     */
    @Column(name = "code", unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    @ToString.Include
    String code;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Полное наименование.
     */
    @Column(name = "full_name")
    String fullName;

    /**
     * Наименование (англ).
     */
    @Column(name = "english_name")
    String englishName;

    /**
     * Внешний код района сбыта.
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Страна.
     */
    @ManyToOne
    @JoinColumn(name = "country_id")
    Country country;

    /**
     * Укрупненное направление.
     */
    @ManyToOne
    @JoinColumn(name = "enlarged_direction_id")
    EnlargedDirection enlargedDirection;

    /**
     * Субгрузополучатель (для отображения в поле "Грузополучатель" в редакторе ПП).
     */
    @ManyToOne
    @JoinColumn(name = "sub_consignee_id")
    Counterparty subConsignee;

    /**
     * Грузополучатель (основной грузополучатель, для отображения в поле "для" в редакторе ПП).
     */
    @ManyToOne
    @JoinColumn(name = "consignee_id")
    Counterparty consignee;

    /**
     * Признак активности записи.
     */
    @Column(name = "active")
    boolean active = true;
}
