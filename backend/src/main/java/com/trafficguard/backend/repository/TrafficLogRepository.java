package com.trafficguard.backend.repository;

import com.trafficguard.backend.model.TrafficLogDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface TrafficLogRepository extends ElasticsearchRepository<TrafficLogDocument, String> {
}
