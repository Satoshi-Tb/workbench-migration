package com.example.workbench.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hello")
public class HelloController {

  @GetMapping("/greeting")
  public ResponseEntity<String> hello() {
    return ResponseEntity.ok("hello, world");
  }
  
  @GetMapping("/greeting/{greet}")
  public ResponseEntity<String> helloWith(@PathVariable String greet) {
    return ResponseEntity.ok("hello, " + greet);
  }
}
