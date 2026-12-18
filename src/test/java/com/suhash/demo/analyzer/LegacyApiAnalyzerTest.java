package com.suhash.demo.analyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LegacyApiAnalyzerTest {

    private final LegacyApiAnalyzer analyzer = new LegacyApiAnalyzer();

    @Test
    void extractsEndpointsFromOpenApi() {
        String json = """
                {"openapi":"3.0.0","paths":{
                  "/v1/customers":{"get":{"responses":{"200":{"description":"ok"}}}},
                  "/v1/orders":{"post":{"responses":{"201":{"description":"created"}}}}
                }}
                """;
        var analysis = analyzer.analyzeOpenApi(json);
        assertEquals(2, analysis.endpoints().size());
        assertTrue(analysis.endpoints().stream().anyMatch(e -> e.path().equals("/v1/customers")));
        assertFalse(analysis.risks().isEmpty());
    }

    @Test
    void extractsEndpointsFromLogs() {
        var analysis = analyzer.analyzeLogs("GET /v1/customers 200\nPOST /v1/orders 201\nGET /v1/customers 200");
        assertEquals(2, analysis.endpoints().size());
    }
}
