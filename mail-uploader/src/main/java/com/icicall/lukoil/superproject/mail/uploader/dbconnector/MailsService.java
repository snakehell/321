package com.icicall.lukoil.superproject.mail.uploader.dbconnector;

import com.icicall.lukoil.superproject.common.uploads.mail.AttachmentDto;
import com.icicall.lukoil.superproject.common.uploads.mail.UploadMessageDto;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailsService {

    NamedParameterJdbcTemplate mailsJdbcTemplate;
    String senderCompanyCode;

    public MailsService(NamedParameterJdbcTemplate mailsJdbcTemplate,
                        @Value("${icicall.super.mail.integration.sender.company.code}")
                        String senderCompanyCode) {
        this.mailsJdbcTemplate = mailsJdbcTemplate;
        this.senderCompanyCode = StringUtils.strip(senderCompanyCode);
    }

    public List<UploadMessageDto> getEmails(@NonNull LocalDateTime from,
                                            @NonNull LocalDateTime to,
                                            Collection<String> messageIds,
                                            String searchMessageSubjects) {
        MapSqlParameterSource queryParameters = new MapSqlParameterSource();

        var query = "select m.message_id, "
                + " m.sender, "
                + " m.host, "
                + " m.sent_timestamp, "
                + " m.received_timestamp, "
                + " m.uploaded_timestamp, "
                + " m.subject, "
                + " m.content_type, "
                + " m.size, "
                + " h.id as attachment_id, "
                + " h.file_name, "
                + " h.content_type as attachment_content_type, "
                + " h.size as attachment_size "
                + " from messages m "
                + "     join attachments_headers h on h.message_id = m.id "
                + "     join attachments a on a.attachment_header_id = h.id"
                + " where ((coalesce(m.modified_timestamp, m.created_timestamp) > :dateTimeFrom "
                + "     and coalesce(m.modified_timestamp, m.created_timestamp) <= :dateTimeTo) "
                + " or (coalesce(h.modified_timestamp, h.created_timestamp) > :dateTimeFrom "
                + "     and coalesce(h.modified_timestamp, h.created_timestamp) <= :dateTimeTo) "
                + " or (coalesce(a.modified_timestamp, a.created_timestamp) > :dateTimeFrom "
                + "     and coalesce(a.modified_timestamp, a.created_timestamp) <= :dateTimeTo) ";
        queryParameters.addValue("dateTimeFrom", Timestamp.valueOf(from))
                .addValue("dateTimeTo", Timestamp.valueOf(to));

        if (!CollectionUtils.isEmpty(messageIds)) {
            query += " or m.message_id in (:messageIds) ";
            queryParameters.addValue("messageIds", messageIds);
        }

        query += ") ";

        if (!StringUtils.isBlank(searchMessageSubjects)) {
            query += " and m.subject ~ :searchMessageSubjects ";
            queryParameters.addValue("searchMessageSubjects", searchMessageSubjects);
        }

        return mailsJdbcTemplate.query(
                query,
                queryParameters,
                (rs, rowNum) -> UploadMessageDto.builder()
                        .messageId(rs.getString("message_id"))
                        .from(rs.getString("sender"))
                        .host(rs.getString("host"))
                        .sentDate(extractLocalDateTime(rs, "sent_timestamp"))
                        .receivedDate(extractLocalDateTime(rs, "received_timestamp"))
                        .uploadTimestamp(extractLocalDateTime(rs, "uploaded_timestamp"))
                        .subject(rs.getString("subject"))
                        .contentType(rs.getString("content_type"))
                        .size(extractInteger(rs, "size"))
                        .senderCompanyCode(senderCompanyCode)
                        .attachment(AttachmentDto.builder()
                                .id(extractUuid(rs, "attachment_id"))
                                .fileName(rs.getString("file_name"))
                                .contentType(rs.getString("attachment_content_type"))
                                .size(extractInteger(rs, "attachment_size"))
                                .build())
                        .build());
    }

    public byte[] getContent(@NonNull UUID attachmentHeaderId) {
        return mailsJdbcTemplate.queryForObject(
                "select content from attachments where attachment_header_id = :attachmentHeaderId",
                new MapSqlParameterSource().addValue("attachmentHeaderId", attachmentHeaderId),
                (rs, rowNum) -> rs.getBytes("content"));
    }

    private Integer extractInteger(ResultSet resultSet, String columnLabel) throws SQLException {
        BigDecimal columnValue = resultSet.getBigDecimal(columnLabel);
        return columnValue == null
                ? null
                : columnValue.intValue();
    }

    private LocalDateTime extractLocalDateTime(ResultSet resultSet, String columnLabel) throws SQLException {
        Timestamp columnValue = resultSet.getTimestamp(columnLabel);
        return columnValue == null
                ? null
                : columnValue.toLocalDateTime();
    }

    private UUID extractUuid(ResultSet resultSet, String columnLabel) throws SQLException {
        String columnValue = resultSet.getString(columnLabel);
        return StringUtils.isBlank(columnValue)
                ? null
                : UUID.fromString(columnValue);
    }
}
