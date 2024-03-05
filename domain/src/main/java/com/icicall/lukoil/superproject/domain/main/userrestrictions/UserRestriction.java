package com.icicall.lukoil.superproject.domain.main.userrestrictions;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.springframework.util.CollectionUtils;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Сущность для хранения ограничения пользователей.
 */
@Entity
@Table(name = "user_restrictions")
@Audited
@AudClass(technical = true)
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRestriction {
    @Id
    @Column(name = "username", nullable = false)
    String username;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "userRestriction", orphanRemoval = true)
    List<UserRestrictionElement> elements = new ArrayList<>();

    public UserRestriction(String username) {
        this.username = username;
    }

    public void setElements(Collection<UserRestrictionElement> elements) {
        this.elements.clear();

        if (!CollectionUtils.isEmpty(elements)) {
            elements.forEach(e -> e.setUserRestriction(this));
            this.elements.addAll(elements);
        }
    }
}
