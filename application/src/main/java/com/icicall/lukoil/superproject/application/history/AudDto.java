package com.icicall.lukoil.superproject.application.history;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.RevisionType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AudDto {

    LocalDateTime date;
    String user;
    AudClassDto auditedClass;
    Object objectId;
    int revision;
    RevisionType revType;
    List<String> values;
}
