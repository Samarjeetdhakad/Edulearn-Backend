package com.edulearn.course.producer;

import com.edulearn.course.config.RabbitMQConfig;
import com.edulearn.course.dto.SendNotificationRequest;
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
    void sendNotificationShouldPublishToExpectedExchangeAndRoutingKey() {
        NotificationProducer producer = new NotificationProducer(rabbitTemplate);
        SendNotificationRequest request = SendNotificationRequest.builder()
                .userId(-1)
                .type("COURSE")
                .title("New Course")
                .message("Check it out")
                .relatedEntityId(1)
                .relatedEntityType("COURSE")
                .build();

        producer.sendNotification(request);

        verify(rabbitTemplate).convertAndSend(
                RabbitMQConfig.NOTIFICATION_EXCHANGE,
                RabbitMQConfig.NOTIFICATION_ROUTING_KEY,
                request
        );
    }
}
