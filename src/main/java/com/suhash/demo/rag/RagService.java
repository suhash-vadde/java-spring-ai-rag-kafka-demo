package com.suhash.demo.rag;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
/** Demo RAG: in-memory store + stub answer. Swap VectorStore/ChatClient for Spring AI + pgvector in production. */
@Service public class RagService {
 private final Map<String,String> docs=new ConcurrentHashMap<>();
 private final Set<String> seenEvents=ConcurrentHashMap.newKeySet();
 public boolean ingest(String eventId,String docId,String text){
   if(!seenEvents.add(eventId)) return false; // idempotent consumer guard
   docs.put(docId,text); return true;
 }
 public String answer(String question){
   String context=docs.values().stream().filter(t->Arrays.stream(question.toLowerCase().split("\\W+")).anyMatch(t.toLowerCase()::contains)).findFirst().orElse("No matching document in demo store.");
   return "Demo answer grounded in retrieved context: "+context;
 }
 public int size(){return docs.size();}
}
