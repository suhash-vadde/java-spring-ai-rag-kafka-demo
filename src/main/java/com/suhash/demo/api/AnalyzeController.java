package com.suhash.demo.api;

import com.suhash.demo.analyzer.LegacyApiAnalyzer;
import com.suhash.demo.report.MigrationReportGenerator;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Demo endpoints. Ethical use only: analyze artifacts you own or are
 * authorized to assess.
 */
@RestController
public class AnalyzeController {

    private final LegacyApiAnalyzer analyzer;
    private final MigrationReportGenerator reportGenerator;
    private final AtomicReference<LegacyApiAnalyzer.Analysis> last = new AtomicReference<>();

    public AnalyzeController(LegacyApiAnalyzer analyzer, MigrationReportGenerator reportGenerator) {
        this.analyzer = analyzer;
        this.reportGenerator = reportGenerator;
    }

    @PostMapping("/api/analyze/openapi")
    public LegacyApiAnalyzer.Analysis analyzeOpenApi(@RequestBody String openApiJson) {
        LegacyApiAnalyzer.Analysis analysis = analyzer.analyzeOpenApi(openApiJson);
        last.set(analysis);
        return analysis;
    }

    @PostMapping("/api/analyze/logs")
    public LegacyApiAnalyzer.Analysis analyzeLogs(@RequestBody String logs) {
        LegacyApiAnalyzer.Analysis analysis = analyzer.analyzeLogs(logs);
        last.set(analysis);
        return analysis;
    }

    @GetMapping(value = "/api/report", produces = MediaType.TEXT_PLAIN_VALUE)
    public String report() {
        LegacyApiAnalyzer.Analysis analysis = last.get();
        if (analysis == null) {
            return "# Legacy API Migration Report\n\nRun POST /api/analyze/openapi or /api/analyze/logs first.\n";
        }
        return reportGenerator.toMarkdown(analysis);
    }
}
