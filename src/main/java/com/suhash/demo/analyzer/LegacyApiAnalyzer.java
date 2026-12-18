package com.suhash.demo.analyzer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Demo analyzer for legacy API artifacts you own or are authorized to assess.
 * Extracts endpoints from OpenAPI JSON or access logs and flags simple risks.
 * Parsing is intentionally lightweight for the portfolio demo.
 */
@Component
public class LegacyApiAnalyzer {

    public record Endpoint(String method, String path) {}

    public record Analysis(String source, List<Endpoint> endpoints, List<String> risks) {}

    private static final Pattern PATH = Pattern.compile("\"(/[^\"]*)\"\\s*:");
    private static final Pattern METHOD = Pattern.compile("\"(get|post|put|patch|delete)\"\\s*:", Pattern.CASE_INSENSITIVE);
    private static final Pattern LOG_LINE = Pattern.compile("\\b(GET|POST|PUT|PATCH|DELETE)\\s+(/\\S*)");

    public Analysis analyzeOpenApi(String json) {
        String text = json == null ? "" : json;
        List<String> methods = new ArrayList<>();
        Matcher m = METHOD.matcher(text);
        while (m.find()) {
            methods.add(m.group(1).toUpperCase());
        }
        Set<Endpoint> endpoints = new LinkedHashSet<>();
        Matcher p = PATH.matcher(text);
        int i = 0;
        while (p.find()) {
            String method = methods.isEmpty() ? "GET" : methods.get(Math.min(i++, methods.size() - 1));
            endpoints.add(new Endpoint(method, p.group(1)));
        }
        return new Analysis("openapi", List.copyOf(endpoints), risks(text, endpoints));
    }

    public Analysis analyzeLogs(String logs) {
        String text = logs == null ? "" : logs;
        Set<Endpoint> endpoints = new LinkedHashSet<>();
        Matcher m = LOG_LINE.matcher(text);
        while (m.find()) {
            endpoints.add(new Endpoint(m.group(1), m.group(2)));
        }
        return new Analysis("logs", List.copyOf(endpoints), risks(text, endpoints));
    }

    private List<String> risks(String text, Set<Endpoint> endpoints) {
        List<String> risks = new ArrayList<>();
        String lower = text.toLowerCase();
        if (endpoints.isEmpty()) {
            risks.add("No endpoints found; check the input format.");
        }
        if (!lower.contains("security") && !lower.contains("authorization")) {
            risks.add("No auth/security scheme mentioned; verify authentication before migration.");
        }
        if (lower.contains("http://")) {
            risks.add("Plain HTTP reference found; plan TLS termination.");
        }
        if (endpoints.stream().anyMatch(e -> e.path().contains("v1"))) {
            risks.add("Versioned v1 paths present; plan a versioning/deprecation strategy.");
        }
        return risks;
    }
}
