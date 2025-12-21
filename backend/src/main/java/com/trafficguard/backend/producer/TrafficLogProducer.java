package com.trafficguard.backend.producer;

import com.trafficguard.backend.config.KafkaTopicConfig;
import com.trafficguard.backend.model.TrafficLogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrafficLogProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendLog(TrafficLogEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.TOPIC_NAME, event.correlationId(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.debug("Log başarıyla gönderildi: {}", event.correlationId());
                    } else {
                        log.error("Log Kafka'ya gönderilirken bir hata oluştu: {}", ex.getMessage());
                    }
                });
    }
}
