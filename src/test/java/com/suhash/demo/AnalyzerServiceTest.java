package com.suhash.demo;
import com.suhash.demo.analyzer.*;
import com.suhash.demo.report.ReportGenerator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AnalyzerServiceTest {
    private final AnalyzerService a = new AnalyzerService();
    @Test void infersEndpointsFromLogs() {
        var r = a.analyzeLogs("GET /invoices/42 200 12ms\nPOST /invoices 201 40ms\nGET /invoices/9 404 3ms");
        assertEquals(2, r.endpoints().size());
        assertTrue(r.endpoints().stream().anyMatch(e -> e.path().equals("/invoices/{id}") && e.hits()==2));
    }
    @Test void parsesOpenApiPaths() {
        var r = a.analyzeOpenApi("{\"info\":{\"title\":\"Billing\"},\"paths\":{\"/invoices\":{\"get\":{\"responses\":{\"200\":{}}}}}}");
        assertEquals("Billing", r.title()); assertEquals(1, r.endpoints().size());
    }
    @Test void infersSchemaTypes() {
        var s = a.inferSchema("{\"id\":42,\"total\":1.5,\"paid\":true,\"name\":\"x\"}");
        assertEquals("integer", s.get("id")); assertEquals("number", s.get("total")); assertEquals("boolean", s.get("paid"));
    }
    @Test void reportContainsInventory() {
        String md = new ReportGenerator().markdown(a.analyzeLogs("DELETE /invoices/1 403 2ms"));
        assertTrue(md.contains("Endpoint inventory")); assertTrue(md.contains("DELETE"));
    }
}
