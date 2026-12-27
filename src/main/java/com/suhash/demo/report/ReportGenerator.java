package com.suhash.demo.report;
import com.suhash.demo.analyzer.*;
import org.springframework.stereotype.Service;
@Service
public class ReportGenerator {
    public String markdown(AnalysisResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Migration Report: ").append(r.title()).append("\n\n");
        sb.append("Source: ").append(r.source()).append(" · Endpoints: ").append(r.endpoints().size()).append("\n\n");
        sb.append("## Endpoint inventory\n| Method | Path | Statuses | Hits |\n|---|---|---|---|\n");
        r.endpoints().forEach(e -> sb.append("| ").append(e.method()).append(" | `").append(e.path())
            .append("` | ").append(e.statusCodes()).append(" | ").append(e.hits()).append(" |\n"));
        sb.append("\n## Risks & migration notes\n");
        r.risks().forEach(x -> sb.append("- ").append(x).append("\n"));
        sb.append("\n## Suggested target design\n- Spring Boot 3 / Java 21 microservice, OAuth2/JWT resource server\n")
          .append("- Preserve paths/status/error shapes behind a strangler facade, then cut over per endpoint\n")
          .append("- Kafka events for state changes; idempotent consumers; OpenAPI contract tests in CI\n");
        return sb.toString();
    }
}
