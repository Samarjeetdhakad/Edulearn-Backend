package com.edulearn.assessment.producer;

import com.edulearn.assessment.config.RabbitMQConfig;
import com.edulearn.assessment.dto.SendNotificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationProducerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void sendNotification_shouldPublishToExpectedExchangeAndRoutingKey() {
        NotificationProducer producer = new NotificationProducer(rabbitTemplate);
        SendNotificationRequest request = SendNotificationRequest.builder()
                .userId(2001)
                .type("QUIZ")
                .title("Quiz Completed")
                .message("You passed")
                .relatedEntityId(1)
                .relatedEntityType("QUIZ")
                .build();

        producer.sendNotification(request);

        verify(rabbitTemplate).convertAndSend(
                RabbitMQConfig.NOTIFICATION_EXCHANGE,
                RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                request
        );
    }
}
