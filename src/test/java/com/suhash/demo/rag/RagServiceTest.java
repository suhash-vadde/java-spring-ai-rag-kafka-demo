package com.suhash.demo.rag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RagServiceTest {

    @Test
    void indexesDocumentsAndAnswersWithDemoStub() {
        RagService service = new RagService();
        service.index("Spring Boot demo document");
        service.index("  ");

        assertEquals(1, service.documentCount());
        assertTrue(service.ask("What is this?").contains("Demo stub"));
        assertEquals("Please provide a question.", service.ask(""));
    }
}
