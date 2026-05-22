package com.edulearn.payment.producer;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.edulearn.payment.config.RabbitMQConfig;
import com.edulearn.payment.dto.SendNotificationRequest;

@ExtendWith(MockitoExtension.class)
class NotificationProducerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void sendNotificationPublishesToConfiguredExchangeAndRoutingKey() {
        NotificationProducer producer = new NotificationProducer(rabbitTemplate);
        SendNotificationRequest request = SendNotificationRequest.builder()
            .userId(5)
            .type("PAYMENT")
            .title("Paid")
            .message("Success")
            .build();

        producer.sendNotification(request);

        verify(rabbitTemplate).convertAndSend(
            RabbitMQConfig.NOTIFICATION_EXCHANGE,
            RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
            request
        );
    }
}
