package com.icicall.lukoil.superproject.domain.main.responsiblepersons;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.Authority;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Ответственные лица.
 */
@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
@Table(name = "responsible_persons")
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ResponsiblePerson {

    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @EqualsAndHashCode.Include
    @Column(columnDefinition = "uuid", nullable = false)
    final UUID id = UUID.randomUUID();

    /**
     * Логин.
     */
    @Column(name = "login")
    String login;

    /**
     * Фамилия.
     */
    @Column(name = "last_name", nullable = false)
    @NotBlank
    String lastName;

    /**
     * Фамилия (англ.).
     */
    @Column(name = "english_last_name")
    String englishLastName;

    /**
     * Имя.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Имя (англ.).
     */
    @Column(name = "english_name")
    String englishName;

    /**
     * Отчество.
     */
    @Column(name = "middle_name")
    String middleName;

    /**
     * Компания.
     */
    @ManyToOne
    @JoinColumn(name = "company_id")
    Counterparty company;

    /**
     * Должность.
     */
    @Column(name = "post")
    String post;

    /**
     * Должность (англ.).
     */
    @Column(name = "english_post")
    String englishPost;

    /**
     * Телефон.
     */
    @Column(name = "phone")
    String phone;

    /**
     * E-mail.
     */
    @Column(name = "email")
    String email;

    /**
     * Обращение.
     */
    @Column(name = "refer_name")
    String referName;

    /**
     * Полномочия ответственного лица.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "responsiblePerson", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<Authority> authorities = new HashSet<>();

    public void setAuthorities(Collection<Authority> authorities) {
        this.authorities.clear();

        if (authorities != null) {
            authorities.forEach(p -> p.setResponsiblePerson(this));
            this.authorities.addAll(authorities);
        }
    }
}
