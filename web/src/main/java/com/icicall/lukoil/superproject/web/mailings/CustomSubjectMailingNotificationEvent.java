package com.icicall.lukoil.superproject.web.mailings;

import com.icicall.ideal.portal.spring.core.mailingnotifications.events.MailingNotificationEvent;

public interface CustomSubjectMailingNotificationEvent extends MailingNotificationEvent {
    String customizeSubject(String subject);
}
