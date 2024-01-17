package com.icicall.lukoil.superproject.domain.main.userrestrictions;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность для хранения ограничения пользователей.
 */
@Entity
@Table(name = "user_restrictions")
@Audited
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestriction {
    @Id
    @Column(name = "username", nullable = false)
    String username;

    @ElementCollection
    @CollectionTable(name = "user_restriction_elements",
            joinColumns = @JoinColumn(name = "username"))
    @Fetch(value = FetchMode.SUBSELECT)
    @NotAudited
    List<UserRestrictionElement> elements = new ArrayList<>();

    public UserRestriction(String username) {
        this.username = username;
    }
}
