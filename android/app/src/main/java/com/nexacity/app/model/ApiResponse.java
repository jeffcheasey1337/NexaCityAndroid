package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
public class ApiResponse<T> {
    public boolean success;
    public String message;
    public T data;
    public boolean isSuccess() { return success; }
}