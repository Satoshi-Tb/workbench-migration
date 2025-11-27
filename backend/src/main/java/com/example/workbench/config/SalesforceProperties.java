package com.example.workbench.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "salesforce")
public class SalesforceProperties {

  /**
   * Base instance URL, e.g. https://yourInstance.my.salesforce.com
   */
  private String instanceUrl;

  /**
   * API version string, e.g. 62.0
   */
  private String apiVersion;

  /**
   * API key (treated as SessionId for SOAP header)
   */
  private String apiKey;

  public String getInstanceUrl() {
    return instanceUrl;
  }

  public void setInstanceUrl(String instanceUrl) {
    this.instanceUrl = instanceUrl;
  }

  public String getApiVersion() {
    return apiVersion;
  }

  public void setApiVersion(String apiVersion) {
    this.apiVersion = apiVersion;
  }

  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }
}
