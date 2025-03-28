package com.icicall.lukoil.superproject.domain.main.tankers;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Типы танкеров.
 */
@Entity
@Table(name = "tanker_types")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TankerType {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Наименование типа.
     */
    @Column(name = "type_name", nullable = false, unique = true)
    @NotBlank
    String name;

    /**
     * Признак того, что выбираемый подтип может быть пустым.
     */
    @Column(name = "sub_type_nullable", nullable = false)
    boolean subTypeNullable;

    /**
     * Признак того, что выбираемый под-подтип может быть пустым.
     */
    @Column(name = "sub_sub_type_nullable", nullable = false)
    boolean subSubTypeNullable;

    /**
     * Подтипы, относящиеся к данному типу.
     */
    @OneToMany(fetch = FetchType.EAGER, mappedBy = "tankerType")
    List<TankerSubType> subTypes = new ArrayList<>();

    /**
     * Под-подтипы, относящиеся к данному типу(необходимы для случая отсутсвия подтипа, но наличия типа и под-подтипа).
     */
    @ManyToMany
    @JoinTable(name = "tanker_types_tanker_sub_sub_types",
            joinColumns = @JoinColumn(name = "type_id"),
            inverseJoinColumns = @JoinColumn(name = "sub_sub_type_id"))
    List<TankerSubSubType> subSubTypes = new ArrayList<>();

    /**
     * Тип груза.
     */
    @Column(name = "cargo_type")
    @Enumerated(EnumType.STRING)
    CargoType cargoType;

    public void setSubTypes(List<TankerSubType> subTypes) {
        this.subTypes.clear();
        if (subTypes == null) {
            return;
        }

        this.subTypes.addAll(subTypes);
    }

    public void setSubSubTypes(List<TankerSubSubType> subSubTypes) {
        this.subSubTypes.clear();
        if (subSubTypes == null) {
            return;
        }

        this.subSubTypes.addAll(subSubTypes);
    }
}
