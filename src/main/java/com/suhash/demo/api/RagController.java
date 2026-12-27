package com.suhash.demo.api;
import com.suhash.demo.rag.RagService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/demo") public class RagController {
 private final RagService rag; public RagController(RagService rag){this.rag=rag;}
 @PostMapping("/documents") public Map<String,Object> ingest(@RequestBody Map<String,String> b){
   boolean added=rag.ingest(b.getOrDefault("eventId",java.util.UUID.randomUUID().toString()),b.get("docId"),b.get("text"));
   return Map.of("ingested",added,"documents",rag.size());
 }
 @GetMapping("/ask") public Map<String,String> ask(@RequestParam String q){ return Map.of("answer",rag.answer(q)); }
}
