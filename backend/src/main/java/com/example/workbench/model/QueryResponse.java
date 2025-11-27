package com.example.workbench.model;

import java.util.List;
import java.util.Map;

public class QueryResponse {

  private boolean done;
  private String nextRecordsUrl;
  private List<Map<String, Object>> records;

  public QueryResponse() {
  }

  public QueryResponse(boolean done, String nextRecordsUrl, List<Map<String, Object>> records) {
    this.done = done;
    this.nextRecordsUrl = nextRecordsUrl;
    this.records = records;
  }

  public boolean isDone() {
    return done;
  }

  public void setDone(boolean done) {
    this.done = done;
  }

  public String getNextRecordsUrl() {
    return nextRecordsUrl;
  }

  public void setNextRecordsUrl(String nextRecordsUrl) {
    this.nextRecordsUrl = nextRecordsUrl;
  }

  public List<Map<String, Object>> getRecords() {
    return records;
  }

  public void setRecords(List<Map<String, Object>> records) {
    this.records = records;
  }
}
