package com.example.workbench.model;

public class SoqlRequest {

  /**
   * SOQL text. Required when nextRecordsUrl is not provided.
   */
  private String query;

  /**
   * Optional locator returned by previous query when more pages are available.
   */
  private String nextRecordsUrl;

  public String getQuery() {
    return query;
  }

  public void setQuery(String query) {
    this.query = query;
  }

  public String getNextRecordsUrl() {
    return nextRecordsUrl;
  }

  public void setNextRecordsUrl(String nextRecordsUrl) {
    this.nextRecordsUrl = nextRecordsUrl;
  }
}
