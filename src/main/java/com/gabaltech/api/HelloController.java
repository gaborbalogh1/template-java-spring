package com.gabaltech.api;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

  @GetMapping("/")
  public Map<String, String> index() {
    Map<String, String> body = new LinkedHashMap<>();
    body.put("service", System.getenv().getOrDefault("SERVICE_NAME", "api"));
    body.put("version", "1.0.0");
    return body;
  }
}
