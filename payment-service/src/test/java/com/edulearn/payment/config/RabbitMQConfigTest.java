package com.edulearn.payment.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void exchangeUsesExpectedName() {
        assertThat(config.exchange().getName()).isEqualTo(RabbitMQConfig.NOTIFICATION_EXCHANGE);
    }

    @Test
    void converterUsesJackson() {
        assertThat(config.converter()).isInstanceOf(Jackson2JsonMessageConverter.class);
    }

    @Test
    void templateUsesConfiguredMessageConverter() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        RabbitTemplate template = (RabbitTemplate) config.template(connectionFactory);

        assertThat(template.getMessageConverter()).isInstanceOf(Jackson2JsonMessageConverter.class);
    }
}
