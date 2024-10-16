package com.icicall.lukoil.superproject.domain.main.tariffsections;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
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
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Тарифный участок.
 */
@Entity
@Table(name = "tariff_sections")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TariffSection {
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
     * Код в системе Транснефти.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    String code;

    /**
     * Организация-исполнитель (справочник "КССС "Контрагенты").
     */
    @ManyToOne
    @JoinColumn(name = "service_provider_id")
    Counterparty serviceProvider;

    /**
     * Тип груза.
     */
    @Column(name = "cargo_type")
    @Enumerated(EnumType.STRING)
    @NotNull
    CargoType cargoType;

    /**
     * Длина участка трубопровода в км.
     */
    @Column(name = "length", precision = 19, scale = 3, nullable = false)
    @NotNull
    BigDecimal length = BigDecimal.ONE;

    /**
     * Тарифы на данном участке.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "tariffSection", orphanRemoval = true)
    List<Tariff> tariffs = new ArrayList<>();

    public TariffSection(String code, CargoType cargoType) {
        this.code = code;
        this.cargoType = cargoType;
    }

    /**
     * Признак активности.
     */
    @Column(name = "active")
    boolean active = true;

    public void setTariffs(Collection<Tariff> tariffs) {
        this.tariffs.clear();

        if (tariffs != null) {
            tariffs.forEach(t -> t.setTariffSection(this));
            this.tariffs.addAll(tariffs);
        }
    }
}
