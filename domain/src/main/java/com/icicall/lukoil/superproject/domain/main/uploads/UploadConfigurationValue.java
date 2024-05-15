package com.icicall.lukoil.superproject.domain.main.uploads;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

@Entity
@Audited
@AudClass(technical = true)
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

    @Column(name = "placement", nullable = false)
    @Enumerated(EnumType.STRING)
    Placement placement;

    @Column(name = "search_binding", nullable = false)
    @Enumerated(EnumType.STRING)
    SearchBinding searchBinding;

    @Column(name = "required", nullable = false)
    boolean required;

    @Column(name = "regexp")
    String regexp;

    @Column(name = "regexp_capturing_group")
    Integer regexpCapturingGroup;

    @Column(name = "formats")
    String formats;

    @Column(name = "entity_order")
    String entityOrder;

    public enum Placement {
        CONSTANT,
        COLUMNS,
        ROWS
    }

    public enum SearchBinding {
        INDEX,
        HEADER,
        REGEXP
    }
}
