package com.icicall.lukoil.superproject.domain.main.counterparties;

import com.icicall.lukoil.superproject.domain.main.countries.Country;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Контрагенты (Справочник КССС "Контрагенты").
 */
@Entity
@Table(name = "counterparties")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Counterparty {

    private static final int DEFAULT_BATCH_SIZE = 20;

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
     * Краткое наименование.
     */
    @Column(name = "short_name")
    String shortName;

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
     * Юридический адрес.
     */
    @Column(name = "address")
    String address;

    /**
     * Почтовый адрес.
     * Поле FULL_PO_ADDRESS в таблицах LTRANS.EL_K_TPARTNER и LTRANS.EL_K_TPARTNER_LANG.
     */
    @Column(name = "post_address")
    String postAddress;

    /**
     * Телефон.
     */
    @Column(name = "phone")
    String phone;

    /**
     * ОКПО.
     * Поле STCD2 в таблицах LTRANS.EL_K_TPARTNER и LTRANS.EL_K_TPARTNER_LANG.
     */
    @Column(name = "okpo")
    String okpo;

    /**
     * ИНН.
     * Поле P1 в таблицах LTRANS.EL_K_TPARTNER и LTRANS.EL_K_TPARTNER_LANG.
     */
    @Column(name = "inn")
    String inn;

    /**
     * ЖД код (Код МПС клиента).
     */
    @Column(name = "railway_code")
    String railwayCode;

    /**
     * Признак активности.
     * Поле S_FLAG в таблицах LTRANS.EL_K_TPARTNER и LTRANS.EL_K_TPARTNER_LANG.
     */
    @Column(name = "active", nullable = false)
    @ToString.Include
    boolean active;

    /**
     * Список ролей контрагента.
     */
    @ElementCollection
    @CollectionTable(name = "counterparty_roles",
            joinColumns = @JoinColumn(name = "counterparty_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    Set<Role> roles = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "counterparties_route_nodes",
            joinColumns = @JoinColumn(name = "counterparty_id"),
            inverseJoinColumns = @JoinColumn(name = "route_node_id"))
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<RouteNode> linkedRouteNodes;

    /**
     * Список дополнительных внешних кодов для записи контрагента.
     */
    @OneToMany(mappedBy = "counterparty")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<CounterpartyCode> codes = new HashSet<>();

    /**
     * Страна контрагента.
     */
    @ManyToOne
    @JoinColumn(name = "country_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    Country country;

    /**
     * Список исторических записей контрагента.
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "counterparty")
    List<CounterpartyHistory> histories = new ArrayList<>();

    public void setRoles(Set<Role> roles) {
        this.roles.clear();
        if (roles == null) {
            return;
        }

        this.roles.addAll(roles);
    }

    public void setLinkedRouteNodes(List<RouteNode> linkedRouteNodes) {
        this.linkedRouteNodes.clear();
        if (linkedRouteNodes == null) {
            return;
        }

        this.linkedRouteNodes.addAll(linkedRouteNodes);
    }

    public void setHistories(List<CounterpartyHistory> histories) {
        this.histories.clear();

        if (histories != null && !histories.isEmpty()) {
            histories.forEach(p -> p.setCounterparty(this));
            this.histories.addAll(histories);
        }
    }

    public Optional<String> findCode(CounterpartyCode.EntityCodeType type) {
        return codes.stream()
                .filter(c -> type == c.getCodeType())
                .map(CounterpartyCode::getValue)
                .findFirst();
    }

    public String getCode(CounterpartyCode.EntityCodeType type) {
        return findCode(type)
                .orElseThrow(() -> new NoSuchElementException("Counterparty code with type " + type + " not found"));
    }
}
