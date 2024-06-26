package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Коды для позиций актов перевалки.
 */
@Entity
@Table(name = "transshipment_act_position_codes")
@Audited
@IdClass(TransshipmentActPositionCode.Id.class)
@AudClass(technical = true)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransshipmentActPositionCode {
    @javax.persistence.Id
    @ManyToOne
    @JoinColumn(name = "position_id", nullable = false)
    @EqualsAndHashCode.Include
    TransshipmentActPosition position;

    /**
     * Тип кода.
     */
    @javax.persistence.Id
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    @EqualsAndHashCode.Include
    EntityCodeType type;

    /**
     * Значение кода.
     */
    @Column(name = "value", nullable = false)
    @NotBlank
    String value;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        TransshipmentActPosition position;
        EntityCodeType type;
    }
}
