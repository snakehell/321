package com.icicall.lukoil.superproject.domain.main.tankerloads;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Запись c примечанием танкерной номинации.
 */
@Entity
@Table(name = "tankerload_comments")
@Getter
@Setter
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerloadComment {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Танкерная номинация.
     */
    @ManyToOne
    @JoinColumn(name = "tankerload_id", nullable = false)
    @NotNull
    Tankerload tankerload;

    /**
     * Примечание танкерной номинации.
     */
    @Column(name = "comment", nullable = false)
    @NotBlank
    String comment;
}
