package com.example.workbench.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.workbench.model.DescribeResponse;
import com.example.workbench.service.SchemaService;

@RestController
@RequestMapping("/api/schema")
public class SchemaController {

  private final SchemaService schemaService;

  public SchemaController(SchemaService schemaService) {
    this.schemaService = schemaService;
  }

  @GetMapping("/{objectName}")
  public ResponseEntity<DescribeResponse> describe(@PathVariable String objectName) {
    DescribeResponse describe = schemaService.describe(objectName);
    return ResponseEntity.ok(describe);
  }
}
