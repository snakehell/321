package com.icicall.lukoil.superproject.domain.main.counterparties;

import com.icicall.lukoil.superproject.domain.main.countries.Country;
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
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Историческая запись (справочник КССС "Контрагенты").
 */
@Entity
@Table(name = "counterparty_histories")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class CounterpartyHistory {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @ToString.Include
    UUID id = UUID.randomUUID();

    /**
     * Связанный контрагент.
     */
    @NotNull
    @ManyToOne
    @JoinColumn(name = "counterparty_id", nullable = false)
    Counterparty counterparty;

    /**
     * Дата окончания действия исторической записи.
     */
    @NotNull
    @Column(name = "end_date", nullable = false)
    LocalDate endDate;

    /**
     * Дата начала действия исторической записи.
     */
    @NotNull
    @Column(name = "start_date", nullable = false)
    LocalDate startDate;

    /**
     * Наименование.
     */
    @Column(name = "name")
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
     * ИНН.
     */
    @Column(name = "inn")
    String inn;

    /**
     * ОКПО.
     */
    @Column(name = "okpo")
    String okpo;

    /**
     * Юридический адрес.
     */
    @Column(name = "address")
    String address;

    /**
     * Почтовый адрес.
     */
    @Column(name = "post_address")
    String postAddress;

    /**
     * Cтрана контрагента.
     */
    @ManyToOne
    @JoinColumn(name = "country_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    Country country;
}
