package com.suhash.demo.api;

import com.suhash.demo.rag.RagService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Demo REST API for indexing documents and asking questions. */
@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/documents")
    public Map<String, Object> index(@RequestBody String document) {
        ragService.index(document);
        return Map.of("indexed", ragService.documentCount());
    }

    @GetMapping("/ask")
    public Map<String, String> ask(@RequestParam String q) {
        return Map.of("question", q, "answer", ragService.ask(q));
    }
}
