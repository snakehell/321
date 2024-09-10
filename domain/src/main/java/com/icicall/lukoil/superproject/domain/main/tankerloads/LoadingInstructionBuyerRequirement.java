package com.icicall.lukoil.superproject.domain.main.tankerloads;

import com.icicall.lukoil.superproject.domain.main.buyerrequirements.BuyerRequirement;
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
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Дополнительные требования покупателя погрузочной инструкции.
 */
@Entity
@Table(name = "loading_instruction_buyer_requirements")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LoadingInstructionBuyerRequirement {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер требования.
     */
    @Column(name = "number", nullable = false)
    int number;

    /**
     * Требование покупателя.
     */
    @ManyToOne
    @JoinColumn(name = "buyer_requirement_id", nullable = false)
    @NotNull
    BuyerRequirement buyerRequirement;

    /**
     * Погрузочная инструкция.
     */
    @ManyToOne
    @JoinColumn(name = "loading_instruction_id", nullable = false)
    @NotNull
    LoadingInstruction loadingInstruction;
}
