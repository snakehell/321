package com.icicall.lukoil.superproject.domain.main.userrestrictions;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

@Entity
@Table(name = "user_restriction_elements")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@AudClass(technical = true)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserRestrictionElement {
    /**
     * Уникальный идентификатор элемента пользовательского ограничения.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "username", nullable = false)
    @NotNull
    UserRestriction userRestriction;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    UserRestrictionType type;

    @Column(name = "value")
    String value;
}
