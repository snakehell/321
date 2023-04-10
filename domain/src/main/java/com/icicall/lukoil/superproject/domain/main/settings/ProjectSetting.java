package com.icicall.lukoil.superproject.domain.main.settings;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Entity
@Table(name = "project_settings")
@IdClass(ProjectSetting.Id.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProjectSetting {
    @javax.persistence.Id
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull
    Type type;

    @javax.persistence.Id
    @Column(name = "name")
    String name;

    @javax.persistence.Id
    @Column(name = "value", nullable = false)
    @NotBlank
    String value;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        Type type;
        String name;
        String value;
    }

    public enum Type {
        CARGO_TYPE,
        ROOT_MTR_CLASS
    }
}
