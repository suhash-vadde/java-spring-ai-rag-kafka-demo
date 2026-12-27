package com.suhash.demo.analyzer;
import java.util.*;
public record AnalysisResult(String source, String title, List<Endpoint> endpoints,
        Map<String,String> inferredSchema, List<String> risks) {}
