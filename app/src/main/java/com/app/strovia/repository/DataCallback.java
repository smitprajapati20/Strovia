package com.app.strovia.repository;

/** Generic result callback. T is whatever the caller wants back. */
public interface DataCallback<T> {
    void onSuccess(T data);
    void onError(String message);
}