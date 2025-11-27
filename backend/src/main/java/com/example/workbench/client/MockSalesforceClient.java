package com.example.workbench.client;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.example.workbench.model.DescribeResponse;
import com.example.workbench.model.QueryResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Component
@Profile("mock")
public class MockSalesforceClient implements SalesforceClient {

  private final ObjectMapper mapper;
  private Map<String, DescribeResponse> describeMap = new HashMap<>();
  private Map<String, List<QueryResponse>> queryMap = new HashMap<>();

  public MockSalesforceClient(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  @PostConstruct
  void loadFixtures() {
    this.describeMap = loadDescribeFixtures();
    this.queryMap = loadQueryFixtures();
  }

  @Override
  public DescribeResponse describe(String objectName) {
    DescribeResponse response = describeMap.get(objectName.toLowerCase());
    if (response == null) {
      throw new UnsupportedOperationException("No mock describe found for object=" + objectName);
    }
    return response;
  }

  @Override
  public QueryResponse query(String soql) {
    List<QueryResponse> responses = queryMap.get(soql.toLowerCase());
    if (responses == null || responses.isEmpty()) {
      throw new UnsupportedOperationException("No mock query found for soql=" + soql);
    }
    return responses.get(0);
  }

  @Override
  public QueryResponse queryMore(String nextLocator) {
    List<QueryResponse> responses = queryMap.get(nextLocator.toLowerCase());
    if (responses == null || responses.isEmpty()) {
      return new QueryResponse(true, null, Collections.emptyList());
    }
    return responses.get(0);
  }

  private Map<String, DescribeResponse> loadDescribeFixtures() {
    try {
      ClassPathResource resource = new ClassPathResource("mock/describe.json");
      Map<String, DescribeResponse> map = mapper.readValue(
          resource.getInputStream(),
          new TypeReference<Map<String, DescribeResponse>>() {});
      Map<String, DescribeResponse> normalized = new HashMap<>();
      map.forEach((key, value) -> {
        value.setObjectName(key);
        normalized.put(key.toLowerCase(), value);
      });
      return normalized;
    } catch (IOException e) {
      throw new IllegalStateException("Failed to load mock describe fixtures", e);
    }
  }

  private Map<String, List<QueryResponse>> loadQueryFixtures() {
    try {
      ClassPathResource resource = new ClassPathResource("mock/query.json");
      Map<String, List<QueryResponse>> map = mapper.readValue(
          resource.getInputStream(),
          new TypeReference<Map<String, List<QueryResponse>>>() {});
      Map<String, List<QueryResponse>> normalized = new HashMap<>();
      map.forEach((key, value) -> normalized.put(key.toLowerCase(), value));
      return normalized;
    } catch (IOException e) {
      throw new IllegalStateException("Failed to load mock query fixtures", e);
    }
  }
}
