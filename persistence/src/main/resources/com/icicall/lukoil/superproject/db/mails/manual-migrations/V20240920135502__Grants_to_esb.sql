--grants to user
grant select on messages, attachments_headers, attachments to public;

grant select, delete on messages, attachments_headers, attachments to esb;

grant insert(id, message_id, subject, sent_timestamp, sender, received_timestamp, uploaded_timestamp, content_type, content, size, receiver, host, mail_account_user),
    update(id, message_id, subject, sent_timestamp, sender, received_timestamp, uploaded_timestamp, content_type, content, size, receiver, host, mail_account_user)
    on messages to esb;

grant insert(id, message_id, file_name, content_type, size),
    update(id, message_id, file_name, content_type, size)
    on attachments_headers to esb;

grant insert(attachment_header_id, content),
    update(attachment_header_id, content)
    on attachments to esb;
