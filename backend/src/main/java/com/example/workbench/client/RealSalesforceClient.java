package com.example.workbench.client;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.workbench.config.SalesforceProperties;
import com.example.workbench.model.DescribeResponse;
import com.example.workbench.model.QueryResponse;

@Component
@Profile("prod")
public class RealSalesforceClient implements SalesforceClient {

  private final SalesforceProperties properties;

  public RealSalesforceClient(SalesforceProperties properties) {
    this.properties = properties;
  }

  @Override
  public DescribeResponse describe(String objectName) {
    throw new UnsupportedOperationException("SOAP implementation pending for object=" + objectName);
  }

  @Override
  public QueryResponse query(String soql) {
    throw new UnsupportedOperationException("SOAP implementation pending for query=" + soql);
  }

  @Override
  public QueryResponse queryMore(String nextLocator) {
    throw new UnsupportedOperationException("SOAP implementation pending for nextLocator=" + nextLocator);
  }

  public SalesforceProperties getProperties() {
    return properties;
  }
}
