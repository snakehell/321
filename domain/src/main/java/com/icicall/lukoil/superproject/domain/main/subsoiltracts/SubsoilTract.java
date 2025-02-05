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
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Участок недропользования (Справочник КССС "Участки фонда недр").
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
     * Полное наименование участка недропользования.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Код КССС участка недропользования.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotNull
    @EqualsAndHashCode.Include
    Integer code;

    /**
     * Полное наименование участка недропользования по гос. документам.
     */
    @Column(name = "full_doc_name")
    String fullDocName;

    /**
     * Начало работы участка недропользования.
     */
    @Column(name = "start_date")
    LocalDate startDate;

    /**
     * Окончание работы участка недропользования.
     */
    @Column(name = "end_date")
    LocalDate endDate;

    /**
     * Описание участка недропользования.
     */
    @Column(name = "remark")
    String remark;

    /**
     * Сокращенное наименование участка недропользования.
     */
    @Column(name = "short_name")
    String shortName;

    /**
     * Запись блокирована.
     */
    @Column(name = "blocked")
    Boolean blocked;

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
