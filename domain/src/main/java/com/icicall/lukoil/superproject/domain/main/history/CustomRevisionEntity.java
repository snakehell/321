package com.icicall.lukoil.superproject.domain.main.history;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.RevisionEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name = "custom_revinfo")
@RevisionEntity
public class CustomRevisionEntity extends DefaultRevisionEntity {

    @Getter
    @Setter
    @Column(name = "username")
    private String username;
}
