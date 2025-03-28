package com.icicall.lukoil.superproject.domain.main.tankers;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Подтипы танкеров.
 */
@Entity
@Table(name = "tanker_sub_types")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerSubType {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Наименование подтипа.
     */
    @Column(name = "sub_type_name", nullable = false, unique = true)
    @NotBlank
    String name;

    /**
     * Признак того, что выбираемый под-подтип может быть пустым.
     */
    @Column(name = "sub_sub_type_nullable", nullable = false)
    boolean subSubTypeNullable;

    /**
     * Тип танкера, к которому относится данный подтип.
     */
    @ManyToOne
    @JoinColumn(name = "type_id", nullable = false)
    @NotNull
    TankerType tankerType;

    /**
     * Под-подтипы, относящиеся к данному подтипу.
     */
    @ManyToMany
    @JoinTable(name = "tanker_sub_types_tanker_sub_sub_types",
            joinColumns = @JoinColumn(name = "sub_type_id"),
            inverseJoinColumns = @JoinColumn(name = "sub_sub_type_id"))
    List<TankerSubSubType> subSubTypes = new ArrayList<>();

    public void setSubSubTypes(List<TankerSubSubType> subSubTypes) {
        this.subSubTypes.clear();
        if (subSubTypes == null) {
            return;
        }

        this.subSubTypes.addAll(subSubTypes);
    }
}
