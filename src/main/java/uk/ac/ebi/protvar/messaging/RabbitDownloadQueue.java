package uk.ac.ebi.protvar.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import uk.ac.ebi.protvar.model.DownloadRequest;

@Component
@ConditionalOnProperty(name = "app.queue", havingValue = "rabbitmq", matchIfMissing = true)
@RequiredArgsConstructor
public class RabbitDownloadQueue implements DownloadQueue {
    private final RabbitTemplate rabbitTemplate;

    public void send(DownloadRequest request) {
        rabbitTemplate.convertAndSend("", RabbitMQConfig.DOWNLOAD_QUEUE, request);
    }
}
