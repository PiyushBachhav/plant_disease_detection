package com.plantcare.nursery_expert.DTO.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * Standardized API response wrapper for ALL endpoints.
 *
 * Success: { "success": true, "message": "...", "data": {...}, "timestamp": "..." }
 * Error:   { "success": false, "message": "...", "errors": {...}, "timestamp": "..." }
 *
 * Using a generic type parameter so the data field is always type-safe.
 * @JsonInclude(NON_NULL) ensures null fields (e.g., errors on success) are omitted.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private Object errors;
    private LocalDateTime timestamp;

    // ── Constructors ───────────────────────────────────────────

    private ApiResponse(boolean success, String message, T data, Object errors) {
        this.success   = success;
        this.message   = message;
        this.data      = data;
        this.errors    = errors;
        this.timestamp = LocalDateTime.now();
    }

    // ── Factory methods ────────────────────────────────────────

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null, null);
    }

    public static <T> ApiResponse<T> error(String message, Object errors) {
        return new ApiResponse<>(false, message, null, errors);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, null);
    }

    // ── Getters ────────────────────────────────────────────────

    public boolean isSuccess()          { return success; }
    public String getMessage()          { return message; }
    public T getData()                  { return data; }
    public Object getErrors()           { return errors; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
