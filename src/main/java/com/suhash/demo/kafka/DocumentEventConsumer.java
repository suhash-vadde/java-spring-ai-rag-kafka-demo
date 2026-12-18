package com.suhash.demo.kafka;

import com.suhash.demo.rag.RagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Demo Kafka consumer: document events on the document-events topic
 * are handed to the RAG service for indexing.
 */
@Component
public class DocumentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(DocumentEventConsumer.class);

    private final RagService ragService;

    public DocumentEventConsumer(RagService ragService) {
        this.ragService = ragService;
    }

    @KafkaListener(topics = "${demo.kafka.document-topic:document-events}",
            groupId = "${spring.kafka.consumer.group-id:rag-demo}")
    public void onDocument(String document) {
        log.info("Indexing document event ({} chars)", document == null ? 0 : document.length());
        ragService.index(document);
    }
}
