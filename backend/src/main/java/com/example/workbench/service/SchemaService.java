package com.example.workbench.service;

import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.example.workbench.client.SalesforceClient;
import com.example.workbench.model.DescribeResponse;

@Service
public class SchemaService {

  private final SalesforceClient salesforceClient;

  public SchemaService(SalesforceClient salesforceClient) {
    this.salesforceClient = salesforceClient;
  }

  public DescribeResponse describe(String objectName) {
    Assert.hasText(objectName, "objectName must not be blank");
    return salesforceClient.describe(objectName);
  }
}
