package com.example.workbench.controller;

import org.springframework.beans.factory.annotation.Autowired;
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

  @Autowired
  private SchemaService schemaService;

  @GetMapping("/{objectName}")
  public ResponseEntity<DescribeResponse> describe(@PathVariable(name = "objectName", required = true) String objectName) {
    DescribeResponse describe = schemaService.describe(objectName);
    return ResponseEntity.ok(describe);
  }
}
