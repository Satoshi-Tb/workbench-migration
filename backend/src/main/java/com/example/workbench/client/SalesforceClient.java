package com.example.workbench.client;

import com.example.workbench.model.DescribeResponse;
import com.example.workbench.model.QueryResponse;

public interface SalesforceClient {

  DescribeResponse describe(String objectName);

  QueryResponse query(String soql);

  QueryResponse queryMore(String nextLocator);
}
