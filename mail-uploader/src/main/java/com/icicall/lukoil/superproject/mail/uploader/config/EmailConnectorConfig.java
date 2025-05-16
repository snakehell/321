package com.icicall.lukoil.superproject.mail.uploader.config;

import com.icicall.lukoil.superproject.application.uploads.mail.UploadMessageService;
import com.icicall.lukoil.superproject.mail.uploader.emailconnector.MailUploader;
import com.icicall.lukoil.superproject.mail.uploader.emailconnector.VerifyingPop3MailReceiver;
import com.icicall.lukoil.superproject.mail.uploader.utils.DateTimeUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.integration.annotation.InboundChannelAdapter;
import org.springframework.integration.annotation.Poller;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.mail.ImapMailReceiver;
import org.springframework.integration.mail.MailReceiver;
import org.springframework.integration.mail.MailReceivingMessageSource;
import org.springframework.integration.mail.Pop3MailReceiver;
import org.springframework.integration.mail.SearchTermStrategy;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.util.StringUtils;

import javax.mail.Authenticator;
import javax.mail.Flags;
import javax.mail.PasswordAuthentication;
import javax.mail.internet.MimeMessage;
import javax.mail.search.AndTerm;
import javax.mail.search.FlagTerm;
import javax.mail.search.OrTerm;
import javax.mail.search.SearchTerm;
import javax.mail.search.SentDateTerm;
import javax.mail.search.SubjectTerm;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Properties;

@Slf4j
@Configuration
@EnableConfigurationProperties(EmailConnectorConfigurationProperties.class)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "icicall.super.mail.integration.email.connector",
        name = "enabled",
        havingValue = "true")
public class EmailConnectorConfig {

    MailUploader mailUploader;
    UploadMessageService uploadMessageService;

    @Bean
    @ConditionalOnProperty(prefix = "icicall.super.email.connector", name = "protocol", havingValue = "IMAP")
    public MailReceiver imapMailReceiver(EmailConnectorConfigurationProperties properties) {
        val javaMailProperties = new Properties();

        javaMailProperties.setProperty("mail.imap.starttls.enable", "true");
        javaMailProperties.setProperty("mail.imap.ssl.enable", "true");
        javaMailProperties.setProperty("mail.imap.ssl.trust", "*");
        javaMailProperties.setProperty("mail.imap.partialfetch", "false");
        javaMailProperties.setProperty("mail.imap.fetchsize", "2000000");
        javaMailProperties.setProperty("mail.debug", "true");

        val mailReceiver = new ImapMailReceiver(buildMailReceiverUrl("imap", properties));
        mailReceiver.setJavaMailProperties(javaMailProperties);

        mailReceiver.setSearchTermStrategy(buildSearchTermStrategy(properties));
        mailReceiver.setShouldDeleteMessages(false);
        mailReceiver.setShouldMarkMessagesAsRead(true);
        mailReceiver.setAutoCloseFolder(false);
        mailReceiver.setUserFlag(buildUserFlag());
        mailReceiver.setSelectorExpression(buildSelectorExpression(properties));
        mailReceiver.afterPropertiesSet();

        return mailReceiver;
    }

    @Bean
    @ConditionalOnProperty(prefix = "icicall.super.email.connector", name = "protocol", havingValue = "POP3")
    public MailReceiver pop3MailReceiver(EmailConnectorConfigurationProperties properties) {
        val javaMailProperties = new Properties();
        javaMailProperties.setProperty("mail.pop3.port", "995");
        javaMailProperties.setProperty("mail.pop3.starttls.enable", "true");
        javaMailProperties.setProperty("mail.pop3.ssl.enable", "true");
        javaMailProperties.setProperty("mail.pop3.ssl.trust", "*");
        javaMailProperties.setProperty("mail.debug", "true");

        val mailReceiver = new VerifyingPop3MailReceiver(buildMailReceiverUrl(Pop3MailReceiver.PROTOCOL, properties),
                uploadMessageService);

        mailReceiver.setJavaMailProperties(javaMailProperties);

        mailReceiver.setJavaMailAuthenticator(new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(properties.getUsername(), properties.getPassword());
            }
        });

        mailReceiver.setShouldDeleteMessages(false);
        mailReceiver.setUserFlag(buildUserFlag());
        mailReceiver.setSelectorExpression(buildSelectorExpression(properties));
        mailReceiver.setAutoCloseFolder(false);
        mailReceiver.afterPropertiesSet();

        return mailReceiver;
    }

    private String buildMailReceiverUrl(@NonNull String protocol, EmailConnectorConfigurationProperties properties) {
        return String.format("%s://%s:%s@%s:%d/%s",
                protocol,
                URLEncoder.encode(properties.getUsername(), StandardCharsets.UTF_8),
                URLEncoder.encode(properties.getPassword(), StandardCharsets.UTF_8),
                properties.getUri(),
                properties.getPort(),
                properties.getFolder());
    }

    private Expression buildSelectorExpression(EmailConnectorConfigurationProperties properties) {
        if (StringUtils.hasText(properties.getSearchMessageSubjects())) {
            return new SpelExpressionParser()
                    .parseExpression("subject matches '" + properties.getSearchMessageSubjectsExpression() + "'");
        }
        return null;
    }

    private String buildUserFlag() {
        return "tn_mail_uploader_touched";
    }

    private SearchTermStrategy buildSearchTermStrategy(EmailConnectorConfigurationProperties properties) {
        return (supportedFlags, folder) -> {
            SearchTerm searchTerm = new SentDateTerm(6, DateTimeUtils.convertToDate(LocalDate.now()));

            if (supportedFlags != null) {
                Flags flags = new Flags();
                flags.add(Flags.Flag.DELETED);
                //TODO: take seen under advisement?
                flags.add(Flags.Flag.SEEN);

                if (folder.getPermanentFlags().contains(Flags.Flag.USER)) {
                    flags.add(buildUserFlag());
                } else {
                    flags.add(Flags.Flag.FLAGGED);
                }

                searchTerm = new AndTerm(searchTerm, new FlagTerm(flags, false));

                if (supportedFlags.contains(Flags.Flag.RECENT)) {
                    searchTerm = new AndTerm(searchTerm, new FlagTerm(new Flags(Flags.Flag.RECENT), true));
                }
            }

            if (StringUtils.hasText(properties.getSearchMessageSubjects())) {
                SearchTerm[] subjectTerms = properties.getSearchMessageSubjectsCollection()
                        .stream()
                        .map(SubjectTerm::new)
                        .toArray(SearchTerm[]::new);

                searchTerm = new AndTerm(searchTerm, new OrTerm(subjectTerms));
            }

            return searchTerm;
        };
    }

    @Bean
    @InboundChannelAdapter(value = "emails",
            poller = @Poller(fixedDelay = "${icicall.super.email.connector.poller.delay}",
                    cron = "${icicall.super.email.connector.poller.cron}",
                    maxMessagesPerPoll = "50"))
    public MessageSource<Object> fileReadingMessageSource(MailReceiver mailReceiver) {
        return new MailReceivingMessageSource(mailReceiver);
    }

    @Bean
    public MessageChannel emails() {
        DirectChannel channel = new DirectChannel();
        channel.setDatatypes(MimeMessage.class);
        return channel;
    }

    @ServiceActivator(inputChannel = "emails")
    public void handle(Message<MimeMessage> message) {
        mailUploader.upload(message.getPayload());
    }
}
