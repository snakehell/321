package com.icicall.lukoil.superproject.domain.main.uploads.mail;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.NotAudited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Загруженные почтовые сообщения.
 */
@Entity
@Table(name = "upload_messages")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class UploadMessage {

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * "Message-ID" header field.
     */
    @Column(name = "message_id", nullable = false)
    @NotBlank
    String messageId;

    /**
     * "From" header fields or "Sender" header field.
     */
    @Column(name = "from_sender")
    String from;

    /**
     * Mail host (согласно настройкам сервиса).
     */
    @Column(name = "host_sender")
    String host;

    /**
     * "Date" field (время отправления).
     */
    @Column(name = "sent_timestamp")
    Instant sentTimestamp;

    /**
     * Время загрузки.
     */
    @Column(name = "received_timestamp")
    Instant receivedTimestamp;

    /**
     * Время загрузки.
     */
    @Column(name = "upload_timestamp")
    Instant uploadTimestamp;

    /**
     * "Subject" header field.
     */
    @Column(name = "subject")
    String subject;

    /**
     * "Content-Type" header field.
     */
    @Column(name = "content_type")
    String contentType;

    /**
     * Size of the content of this message in bytes.
     */
    @Column(name = "size")
    Integer size;

    /**
     * Статус загрузки письма.
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Status status;

    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;

    /**
     * Перечень вложенных файлов.
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "upload_message_id", nullable = false)
    @NotAudited
    List<Attachment> attachments = new ArrayList<>();

    public enum Status {
        SUCCESS,
        FAILURE
    }
}
