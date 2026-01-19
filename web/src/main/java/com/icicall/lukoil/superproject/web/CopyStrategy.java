package com.icicall.lukoil.superproject.web;

public interface CopyStrategy<T> {

    String GENERATE_ID = "java(java.util.UUID.randomUUID())";

    T copy(T source);
}
