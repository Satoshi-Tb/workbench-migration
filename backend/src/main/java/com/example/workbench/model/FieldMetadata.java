package com.example.workbench.model;

public class FieldMetadata {

  private String name;
  private String label;
  private String type;
  private boolean nillable;

  public FieldMetadata() {
  }

  public FieldMetadata(String name, String label, String type, boolean nillable) {
    this.name = name;
    this.label = label;
    this.type = type;
    this.nillable = nillable;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public boolean isNillable() {
    return nillable;
  }

  public void setNillable(boolean nillable) {
    this.nillable = nillable;
  }
}
