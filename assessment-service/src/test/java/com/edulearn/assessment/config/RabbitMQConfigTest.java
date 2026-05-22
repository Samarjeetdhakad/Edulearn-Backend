package com.edulearn.assessment.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void exchange_shouldUseExpectedName() {
        TopicExchange exchange = config.exchange();

        assertEquals(RabbitMQConfig.NOTIFICATION_EXCHANGE, exchange.getName());
    }

    @Test
    void converter_shouldReturnJacksonConverter() {
        assertInstanceOf(Jackson2JsonMessageConverter.class, config.converter());
    }

    @Test
    void template_shouldUseProvidedConnectionFactoryAndConverter() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);

        AmqpTemplate template = config.template(connectionFactory);

        assertInstanceOf(RabbitTemplate.class, template);
        RabbitTemplate rabbitTemplate = (RabbitTemplate) template;
        assertSame(connectionFactory, rabbitTemplate.getConnectionFactory());
        assertInstanceOf(Jackson2JsonMessageConverter.class, rabbitTemplate.getMessageConverter());
    }
}
