package com.example.jwt.dto;

import java.time.Instant;
import java.util.UUID;

public class ApiResponse<T> {
    private T data;
    private boolean result;
    private String status;
    private String message;
    private String applicationVersion = "1.0.0";
    private String dateTimeUTC = Instant.now().toString();
    private String transactionId = UUID.randomUUID().toString();

    public ApiResponse(T data, boolean result, String status, String message) {
        this.data = data;
        this.result = result;
        this.status = status;
        this.message = message;
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(data, true, "OK", message);
    }

    public static <T> ApiResponse<T> error(String status, String message) {
        return new ApiResponse<>(null, false, status, message);
    }

    public T getData() { return data; }
    public boolean isResult() { return result; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public String getApplicationVersion() { return applicationVersion; }
    public String getDateTimeUTC() { return dateTimeUTC; }
    public String getTransactionId() { return transactionId; }
}
