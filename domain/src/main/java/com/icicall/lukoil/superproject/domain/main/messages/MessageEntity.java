package com.icicall.lukoil.superproject.domain.main.messages;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "message_entities")
@IdClass(MessageEntity.Id.class)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MessageEntity {
    @javax.persistence.Id
    @Column(name = "message_id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID messageId;

    @javax.persistence.Id
    @Column(name = "entity_id", nullable = false)
    @EqualsAndHashCode.Include
    @NotBlank
    String entityId;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        UUID messageId;
        String entityId;
    }
}
