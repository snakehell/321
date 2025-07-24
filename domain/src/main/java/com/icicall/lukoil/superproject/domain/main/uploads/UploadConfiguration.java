package com.icicall.lukoil.superproject.domain.main.uploads;

import com.icicall.lukoil.superproject.domain.main.utils.AudClass;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Entity
@Audited
@AudClass(technical = true)
@Table(name = "upload_configurations")
@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadConfiguration {

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    @Column(name = "display_name")
    String displayName;

    @Column(name = "data_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    DataType dataType;

    @Column(name = "charset")
    String charset;

    @Column(name = "sheet_index")
    Integer sheetIndex;

    @Column(name = "sheet_name")
    String sheetName;

    @Column(name = "include_hidden_sheets", nullable = false)
    boolean includeHiddenSheets = false;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "upload_configuration_id", nullable = false)
    @NotAudited
    List<UploadConfigurationValue> values = new ArrayList<>();

    public void setValues(List<UploadConfigurationValue> values) {
        this.values.clear();

        if (values == null) {
            return;
        }

        this.values.addAll(values);
    }
}
