package com.trafficguard.backend.consumer;

import com.trafficguard.backend.config.KafkaTopicConfig;
import com.trafficguard.backend.model.TrafficLogDocument;
import com.trafficguard.backend.model.TrafficLogEvent;
import com.trafficguard.backend.repository.TrafficLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class    TrafficLogConsumer {

    private final TrafficLogRepository repository;

    @KafkaListener(topics = KafkaTopicConfig.TOPIC_NAME , groupId = "traffic-guard-group")
    public void consume(List<TrafficLogEvent> events) {
        log.info("Kafka'dan {} olay grubu alındı.", events.size());

        try {
            List<TrafficLogDocument> documents = events.stream()
                    .map(this::mapToDocument)
                    .collect(Collectors.toList());

            repository.saveAll(documents);

            log.info("{} kayıt Elasticsearch'e başarıyla indekslendi." , documents.size());
        } catch (Exception e){
            log.error("Elastic'e toplu işlem indekslenirken hata oluştu: {}" , e.getMessage() , e);
        }
    }

    private TrafficLogDocument mapToDocument(TrafficLogEvent event) {
        return TrafficLogDocument.builder()
                .id(event.correlationId())
                .correlationId(event.correlationId())
                .method(event.method())
                .uri(event.uri())
                .clientIp(event.clientIp())
                .status(event.status())
                .durationMs(event.durationMs())
                .headers(event.headers())
                .requestBody(event.requestBody())
                .responseBody(event.responseBody())
                .timestamp(event.timestamp())
                .build();
    }
}
