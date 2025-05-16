package com.icicall.lukoil.superproject.mail.uploader.emailconnector;

import javax.mail.internet.MimeMessage;

public interface MailUploader {
    void upload(MimeMessage message);
}
