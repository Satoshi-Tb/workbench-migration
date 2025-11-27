package com.example.workbench.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.workbench.model.QueryResponse;
import com.example.workbench.model.SoqlRequest;
import com.example.workbench.service.SoqlService;

@RestController
@RequestMapping("/api/soql")
public class SoqlController {

  private final SoqlService soqlService;

  public SoqlController(SoqlService soqlService) {
    this.soqlService = soqlService;
  }

  @PostMapping
  public ResponseEntity<QueryResponse> execute(@RequestBody SoqlRequest request) {
    if (request == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request body is required");
    }

    boolean hasLocator = request.getNextRecordsUrl() != null && !request.getNextRecordsUrl().isBlank();
    boolean hasQuery = request.getQuery() != null && !request.getQuery().isBlank();

    if (hasLocator) {
      return ResponseEntity.ok(soqlService.queryMore(request.getNextRecordsUrl()));
    }
    if (hasQuery) {
      return ResponseEntity.ok(soqlService.query(request.getQuery()));
    }

    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query or nextRecordsUrl must be provided");
  }
}
