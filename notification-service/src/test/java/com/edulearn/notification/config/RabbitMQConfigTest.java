package com.edulearn.notification.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void queueExchangeAndBindingUseExpectedNames() {
        Queue queue = config.queue();
        TopicExchange exchange = config.exchange();
        Binding binding = config.binding(queue, exchange);

        assertThat(queue.getName()).isEqualTo(RabbitMQConfig.NOTIFICATION_QUEUE);
        assertThat(exchange.getName()).isEqualTo(RabbitMQConfig.NOTIFICATION_EXCHANGE);
        assertThat(binding.getRoutingKey()).isEqualTo(RabbitMQConfig.NOTIFICATION_ROUTING_KEY);
    }

    @Test
    void converterIsJacksonBased() {
        assertThat(config.converter()).isInstanceOf(Jackson2JsonMessageConverter.class);
    }

    @Test
    void templateAndListenerFactoryUseConfiguredConverter() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        RabbitTemplate template = (RabbitTemplate) config.template(connectionFactory);
        Object listenerFactory = config.rabbitListenerContainerFactory(connectionFactory);

        assertThat(template.getMessageConverter()).isInstanceOf(Jackson2JsonMessageConverter.class);
        assertThat(ReflectionTestUtils.getField(listenerFactory, "connectionFactory")).isSameAs(connectionFactory);
        assertThat(ReflectionTestUtils.getField(listenerFactory, "messageConverter"))
            .isInstanceOf(Jackson2JsonMessageConverter.class);
    }
}
