package com.icicall.lukoil.superproject.integration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.RemoteInvocationAwareMessageConverterAdapter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RabbitConfig {

    @Bean(name = "rabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory simpleRabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            ObjectMapper objectMapper) {
        var containerFactory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(containerFactory, connectionFactory);

        containerFactory.setAfterReceivePostProcessors(new LoggingMessagePostProcessor("Inbound message {}"));
        containerFactory.setBeforeSendReplyPostProcessors(new LoggingMessagePostProcessor("Outbound message {}"));
        containerFactory.setMessageConverter(buildMessageConverter(objectMapper));

        return containerFactory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         ObjectMapper objectMapper) {
        var rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter(objectMapper));
        rabbitTemplate.setReplyTimeout(Duration.ofSeconds(30).toMillis());

        return rabbitTemplate;
    }

    private RemoteInvocationAwareMessageConverterAdapter buildMessageConverter(ObjectMapper objectMapper) {
        return new RemoteInvocationAwareMessageConverterAdapter(new Jackson2JsonMessageConverter(objectMapper));
    }

    @Slf4j
    @RequiredArgsConstructor
    private static class LoggingMessagePostProcessor implements MessagePostProcessor {
        private final String format;

        @Override
        public Message postProcessMessage(Message message) throws AmqpException {
            if (log.isDebugEnabled()) {
                log.debug(format, message);
            }
            return message;
        }
    }
}
