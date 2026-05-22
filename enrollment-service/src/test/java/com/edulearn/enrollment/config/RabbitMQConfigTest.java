package com.edulearn.enrollment.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void exchangeShouldUseExpectedName() {
        TopicExchange exchange = config.exchange();

        assertThat(exchange.getName()).isEqualTo(RabbitMQConfig.NOTIFICATION_EXCHANGE);
    }

    @Test
    void converterShouldReturnJacksonConverter() {
        assertThat(config.converter()).isInstanceOf(Jackson2JsonMessageConverter.class);
    }

    @Test
    void templateShouldUseProvidedConnectionFactoryAndConverter() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);

        AmqpTemplate template = config.template(connectionFactory);

        assertThat(template).isInstanceOf(RabbitTemplate.class);
        RabbitTemplate rabbitTemplate = (RabbitTemplate) template;
        assertThat(rabbitTemplate.getConnectionFactory()).isSameAs(connectionFactory);
        assertThat(rabbitTemplate.getMessageConverter()).isInstanceOf(Jackson2JsonMessageConverter.class);
    }
}
