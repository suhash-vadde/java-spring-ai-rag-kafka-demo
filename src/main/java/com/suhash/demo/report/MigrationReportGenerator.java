package com.suhash.demo.report;

import com.suhash.demo.analyzer.LegacyApiAnalyzer;
import org.springframework.stereotype.Component;

/** Builds a Markdown migration report from an analyzer result (demo). */
@Component
public class MigrationReportGenerator {

    public String toMarkdown(LegacyApiAnalyzer.Analysis analysis) {
        StringBuilder md = new StringBuilder();
        md.append("# Legacy API Migration Report\n\n");
        md.append("Source: `").append(analysis.source()).append("`  \n");
        md.append("Endpoints found: ").append(analysis.endpoints().size()).append("\n\n");
        md.append("## Endpoints\n\n");
        if (analysis.endpoints().isEmpty()) {
            md.append("_None found._\n");
        }
        analysis.endpoints().forEach(e ->
                md.append("- `").append(e.method()).append(' ').append(e.path()).append("`\n"));
        md.append("\n## Risks & next steps\n\n");
        if (analysis.risks().isEmpty()) {
            md.append("- No obvious risks flagged by the demo heuristics.\n");
        }
        analysis.risks().forEach(r -> md.append("- ").append(r).append('\n'));
        md.append("- Add contract tests before strangler-fig migration.\n");
        md.append("- Index this report into the RAG store for Q&A.\n");
        return md.toString();
    }
}
