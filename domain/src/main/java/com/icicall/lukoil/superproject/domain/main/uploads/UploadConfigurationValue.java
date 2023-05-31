package com.icicall.lukoil.superproject.domain.main.uploads;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

@Entity
@Audited
@Table(name = "upload_configuration_values")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadConfigurationValue {

    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    @Column(name = "key", nullable = false)
    @NotBlank
    String key;

    @Column(name = "value", nullable = false)
    @NotBlank
    String value;
}
