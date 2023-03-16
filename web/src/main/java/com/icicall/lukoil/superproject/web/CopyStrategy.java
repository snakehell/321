package com.icicall.lukoil.superproject.web;

public interface CopyStrategy<T> {

    T copy(T source);
}
