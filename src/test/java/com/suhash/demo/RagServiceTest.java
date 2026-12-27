package com.suhash.demo;
import com.suhash.demo.rag.RagService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RagServiceTest {
 @Test void ingestIsIdempotent(){ RagService r=new RagService(); assertTrue(r.ingest("e1","d1","Kafka partitions spread load")); assertFalse(r.ingest("e1","d1","duplicate")); assertEquals(1,r.size()); }
 @Test void answerUsesContext(){ RagService r=new RagService(); r.ingest("e1","d1","Spring Boot OAuth2 JWT security"); assertTrue(r.answer("OAuth2 security").contains("OAuth2")); }
}
