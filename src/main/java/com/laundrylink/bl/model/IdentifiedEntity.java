package com.laundrylink.bl.model;

/** Shared ID contract used by the generic JDBC CRUD layer. */
public interface IdentifiedEntity {
    int getId();
    void setId(int id);
}
