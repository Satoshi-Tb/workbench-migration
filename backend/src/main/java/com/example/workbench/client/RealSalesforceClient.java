package com.example.workbench.client;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.workbench.config.SalesforceProperties;
import com.example.workbench.model.DescribeResponse;
import com.example.workbench.model.FieldMetadata;
import com.example.workbench.model.QueryResponse;
import com.sforce.soap.partner.DescribeSObjectResult;
import com.sforce.soap.partner.Field;
import com.sforce.soap.partner.PartnerConnection;
import com.sforce.soap.partner.QueryResult;
import com.sforce.soap.partner.sobject.SObject;
import com.sforce.ws.ConnectionException;
import com.sforce.ws.ConnectorConfig;
import com.sforce.ws.bind.XmlObject;

@Component
@Profile("prod")
public class RealSalesforceClient implements SalesforceClient {

  private final SalesforceProperties properties;
  private volatile PartnerConnection connection;

  public RealSalesforceClient(SalesforceProperties properties) {
    this.properties = properties;
  }

  @Override
  public DescribeResponse describe(String objectName) {
    try {
      DescribeSObjectResult[] results = getConnection().describeSObjects(new String[] { objectName });
      if (results == null || results.length == 0) {
        throw new IllegalStateException("No describe result for object=" + objectName);
      }
      DescribeSObjectResult result = results[0];
      List<FieldMetadata> fields = Arrays.stream(result.getFields())
          .map(this::toFieldMetadata)
          .collect(Collectors.toList());
      return new DescribeResponse(objectName, fields);
    } catch (ConnectionException e) {
      throw new IllegalStateException("Failed to describe object=" + objectName, e);
    }
  }

  @Override
  public QueryResponse query(String soql) {
    try {
      QueryResult result = getConnection().query(soql);
      return toQueryResponse(result);
    } catch (ConnectionException e) {
      throw new IllegalStateException("Failed to execute query", e);
    }
  }

  @Override
  public QueryResponse queryMore(String nextLocator) {
    try {
      QueryResult result = getConnection().queryMore(nextLocator);
      return toQueryResponse(result);
    } catch (ConnectionException e) {
      throw new IllegalStateException("Failed to execute queryMore", e);
    }
  }

  private FieldMetadata toFieldMetadata(Field field) {
    return new FieldMetadata(field.getName(), field.getLabel(), field.getType().name(), field.isNillable());
  }

  private QueryResponse toQueryResponse(QueryResult result) {
    List<Map<String, Object>> rows = Arrays.stream(result.getRecords())
        .map(this::toRecordMap)
        .collect(Collectors.toList());
    String locator = result.isDone() ? null : result.getQueryLocator();
    return new QueryResponse(result.isDone(), locator, rows);
  }

  /* */
  private Map<String, Object> toRecordMap(SObject sObject) {
    // Iterate over XML children to reconstruct a flat field map.
    Map<String, Object> map = new java.util.HashMap<>();
    Iterator<XmlObject> children = sObject.getChildren();
    while (children.hasNext()) {
      XmlObject child = children.next();
      String name = child.getName().getLocalPart();
      map.put(name, child.getValue());
    }
    return map;
  }

  private PartnerConnection getConnection() throws ConnectionException {
    if (connection == null) {
      synchronized (this) {
        if (connection == null) {
          ConnectorConfig config = new ConnectorConfig();
          String endpoint = properties.getInstanceUrl() + "/services/Soap/u/" + properties.getApiVersion();
          config.setAuthEndpoint(endpoint);
          config.setServiceEndpoint(endpoint);
          config.setManualLogin(true);
          config.setSessionId(properties.getApiKey());
          this.connection = new PartnerConnection(config);
        }
      }
    }
    return connection;
  }
}
