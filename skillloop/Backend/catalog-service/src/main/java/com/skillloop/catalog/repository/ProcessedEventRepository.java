package com.skillloop.catalog.repository;

import com.skillloop.catalog.messaging.ProcessedEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProcessedEventRepository extends MongoRepository<ProcessedEvent, String> {
}
