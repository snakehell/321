package com.icicall.lukoil.superproject.domain.main.userrestrictions;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestrictionElement {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    UserRestrictionType type;

    @Column(name = "value")
    String value;
}
