package com.sofka.accounts.messanging;

import com.sofka.accounts.domain.OutboxEvent;
import com.sofka.accounts.repository.OutboxEventRepository;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxEventRepository outboxRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String cuentasTopic;
    private final String movimientosTopic;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(OutboxEventRepository outboxRepo,
                           KafkaTemplate<String, String> kafkaTemplate,
                           @Value("${kafka.topic.cuentas}") String cuentasTopic,
                           @Value("${kafka.topic.movimientos}") String movimientosTopic,
                           ObjectMapper objectMapper) {
        this.outboxRepo = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
        this.cuentasTopic = cuentasTopic;
        this.movimientosTopic = movimientosTopic;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void publish() {
        List<OutboxEvent> events = outboxRepo.findUnprocessed(100);
        for (OutboxEvent e : events) {
            try {
                String topic = switch (e.getAggregateType()) {
                    case "cuenta" -> cuentasTopic;
                    case "movimiento" -> movimientosTopic;
                    default -> "generic-stream";
                };
                String payloadJson = objectMapper.writeValueAsString(e.getPayload());
                ProducerRecord<String, String> rec = new ProducerRecord<>(topic, e.getAggregateId(), payloadJson);
                kafkaTemplate.send(rec);
                e.setProcessedAt(OffsetDateTime.now());
                log.info("Published event {} to {} key={}", e.getEventType(), topic, e.getAggregateId());
            } catch (Exception ex) {
                log.error("Error publishing event id={} {}", e.getId(), ex.getMessage());
            }
        }
    }
}

