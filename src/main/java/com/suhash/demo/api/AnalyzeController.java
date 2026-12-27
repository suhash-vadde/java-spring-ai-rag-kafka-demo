package com.suhash.demo.api;
import com.suhash.demo.analyzer.*;
import com.suhash.demo.report.ReportGenerator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
public class AnalyzeController {
    private final AnalyzerService analyzer; private final ReportGenerator report;
    public AnalyzeController(AnalyzerService a, ReportGenerator r) { analyzer=a; report=r; }
    @PostMapping(value="/api/analyze/openapi", consumes=MediaType.APPLICATION_JSON_VALUE)
    public AnalysisResult openapi(@RequestBody String json) { return analyzer.analyzeOpenApi(json); }
    @PostMapping(value="/api/analyze/logs", consumes=MediaType.TEXT_PLAIN_VALUE)
    public AnalysisResult logs(@RequestBody String logs) { return analyzer.analyzeLogs(logs); }
    @PostMapping(value="/api/analyze/schema", consumes=MediaType.APPLICATION_JSON_VALUE)
    public Map<String,String> schema(@RequestBody String json) { return analyzer.inferSchema(json); }
    @GetMapping(value="/api/report", produces="text/markdown")
    public String report() {
        return analyzer.last().map(report::markdown)
            .orElse("# No analysis yet\nPOST /api/analyze/openapi or /api/analyze/logs first.\n");
    }
}
