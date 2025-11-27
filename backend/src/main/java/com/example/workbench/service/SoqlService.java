package com.example.workbench.service;

import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.example.workbench.client.SalesforceClient;
import com.example.workbench.model.QueryResponse;

@Service
public class SoqlService {

  private final SalesforceClient salesforceClient;

  public SoqlService(SalesforceClient salesforceClient) {
    this.salesforceClient = salesforceClient;
  }

  public QueryResponse query(String soql) {
    Assert.hasText(soql, "SOQL must not be blank");
    return salesforceClient.query(soql);
  }

  public QueryResponse queryMore(String nextLocator) {
    Assert.hasText(nextLocator, "nextLocator must not be blank");
    return salesforceClient.queryMore(nextLocator);
  }
}
