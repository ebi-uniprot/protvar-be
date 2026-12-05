package uk.ac.ebi.protvar.messaging;

import uk.ac.ebi.protvar.model.DownloadRequest;

/** Where download jobs go: RabbitMQ; {@code app.queue} other than rabbitmq switches the RabbitMQ beans off. */
public interface DownloadQueue {
    void send(DownloadRequest request);
}
