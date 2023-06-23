package com.icicall.lukoil.superproject.mail.uploader;

import javax.mail.internet.MimeMessage;

public interface MailUploader {
    void upload(MimeMessage message);
}
