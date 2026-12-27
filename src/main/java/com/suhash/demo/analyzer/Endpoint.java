package com.suhash.demo.analyzer;
import java.util.*;
public record Endpoint(String method, String path, Set<Integer> statusCodes, long hits) {}
