package com.icicall.lukoil.superproject.domain.main.subsoiltracts;

import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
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
 * Участок недропользования.
 */
@Entity
@Table(name = "subsoil_tracts")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SubsoilTract {

    private static final int DEFAULT_BATCH_SIZE = 20;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Код НСИ.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    Integer code;

    /**
     * Лицензии на данном участке.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "subsoilTract", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<SubsoilLicence> subsoilLicences = new ArrayList<>();

    public void setSubsoilLicences(Collection<SubsoilLicence> subsoilLicences) {
        this.subsoilLicences.clear();

        if (subsoilLicences != null) {
            subsoilLicences.forEach(sl -> sl.setSubsoilTract(this));
            this.subsoilLicences.addAll(subsoilLicences);
        }
    }
}
