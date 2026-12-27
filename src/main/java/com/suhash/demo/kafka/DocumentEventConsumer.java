package com.suhash.demo.kafka;
import com.suhash.demo.rag.RagService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component public class DocumentEventConsumer {
 private final RagService rag; public DocumentEventConsumer(RagService rag){this.rag=rag;}
 @KafkaListener(topics="${demo.kafka.topic:document-events}",groupId="rag-demo")
 public void onMessage(String payload){ // payload format demo: eventId|docId|text
   String[] p=payload.split("\\|",3); if(p.length==3) rag.ingest(p[0],p[1],p[2]);
 }
}
