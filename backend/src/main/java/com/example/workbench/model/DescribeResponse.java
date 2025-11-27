package com.example.workbench.model;

import java.util.List;

public class DescribeResponse {

  private String objectName;
  private List<FieldMetadata> fields;

  public DescribeResponse() {
  }

  public DescribeResponse(String objectName, List<FieldMetadata> fields) {
    this.objectName = objectName;
    this.fields = fields;
  }

  public String getObjectName() {
    return objectName;
  }

  public void setObjectName(String objectName) {
    this.objectName = objectName;
  }

  public List<FieldMetadata> getFields() {
    return fields;
  }

  public void setFields(List<FieldMetadata> fields) {
    this.fields = fields;
  }
}
