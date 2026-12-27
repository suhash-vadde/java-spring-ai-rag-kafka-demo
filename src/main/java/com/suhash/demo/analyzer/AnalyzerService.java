package com.suhash.demo.analyzer;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.*;
/** Infers API structure from OpenAPI JSON, sample payloads, and access logs.
 *  Ethical use: only systems you own or have permission to analyze. */
@Service
public class AnalyzerService {
    private volatile AnalysisResult last;

    public AnalysisResult analyzeOpenApi(String json) {
        List<Endpoint> eps = new ArrayList<>();
        Matcher paths = Pattern.compile("\"(/[^\"]*)\"\\s*:\\s*\\{").matcher(json);
        Set<String> seen = new LinkedHashSet<>();
        while (paths.find()) {
            String path = paths.group(1);
            if (!seen.add(path)) continue;
            String tail = json.substring(paths.start(), Math.min(json.length(), paths.start()+600));
            for (String m : List.of("get","post","put","patch","delete"))
                if (tail.contains("\""+m+"\""))
                    eps.add(new Endpoint(m.toUpperCase(), path, statusCodes(tail), 0));
        }
        String title = first(json, "\"title\"\\s*:\\s*\"([^\"]+)\"", "Untitled API");
        return save(new AnalysisResult("openapi", title, eps, Map.of(), risks(eps)));
    }

    public AnalysisResult analyzeLogs(String logs) {
        Map<String,Endpoint> byKey = new LinkedHashMap<>();
        Matcher line = Pattern.compile("(?m)^(GET|POST|PUT|PATCH|DELETE)\\s+(\\S+)\\s+(\\d{3})").matcher(logs);
        while (line.find()) {
            String path = line.group(2).replaceAll("/\\d+", "/{id}");
            String key = line.group(1)+" "+path;
            Endpoint e = byKey.getOrDefault(key, new Endpoint(line.group(1), path, new TreeSet<>(), 0));
            e.statusCodes().add(Integer.parseInt(line.group(3)));
            byKey.put(key, new Endpoint(e.method(), e.path(), e.statusCodes(), e.hits()+1));
        }
        List<Endpoint> eps = new ArrayList<>(byKey.values());
        return save(new AnalysisResult("logs", "Inferred from access logs", eps, Map.of(), risks(eps)));
    }

    /** Infer a flat field->type schema from a sample JSON payload. */
    public Map<String,String> inferSchema(String json) {
        Map<String,String> schema = new LinkedHashMap<>();
        Matcher f = Pattern.compile("\"(\\w+)\"\\s*:\\s*(\"[^\"]*\"|\\d+\\.\\d+|\\d+|true|false|\\{|\\[)").matcher(json);
        while (f.find()) {
            String v = f.group(2);
            String type = v.startsWith("\"") ? "string" : v.contains(".") ? "number"
                : v.matches("\\d+") ? "integer" : v.equals("{") ? "object" : v.equals("[") ? "array" : "boolean";
            schema.putIfAbsent(f.group(1), type);
        }
        return schema;
    }

    private List<String> risks(List<Endpoint> eps) {
        List<String> r = new ArrayList<>();
        if (eps.stream().anyMatch(e -> e.method().equals("DELETE"))) r.add("DELETE endpoints present: confirm authz + audit logging before migration.");
        if (eps.stream().anyMatch(e -> e.statusCodes().contains(403))) r.add("403s observed: authorization rules must be reproduced in target service.");
        if (eps.stream().anyMatch(e -> e.statusCodes().contains(404))) r.add("404s observed: preserve not-found semantics / error shape for clients.");
        if (r.isEmpty()) r.add("No obvious risks inferred; validate auth, pagination, and error shapes manually.");
        return r;
    }
    private Set<Integer> statusCodes(String s) {
        Set<Integer> out = new TreeSet<>();
        Matcher m = Pattern.compile("\"([1-5]\\d\\d)\"").matcher(s);
        while (m.find()) out.add(Integer.parseInt(m.group(1)));
        return out;
    }
    private String first(String s, String rx, String dflt) {
        Matcher m = Pattern.compile(rx).matcher(s); return m.find() ? m.group(1) : dflt;
    }
    private AnalysisResult save(AnalysisResult r) { last = r; return r; }
    public Optional<AnalysisResult> last() { return Optional.ofNullable(last); }
}
