package com.icicall.lukoil.superproject.domain.main.messages;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

@Entity
@Table(name = "message_bodies")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MessageBody {
    /**
     * ID сообщения.
     */
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    @Column(name = "message_id", columnDefinition = "uuid", nullable = false)
    @NotNull
    UUID messageId;

    /**
     * Содержимое сообщения в сериализованном виде (JSON).
     */
    @Column(name = "serialized_body", columnDefinition = "varchar")
    String serializedBody;
}
