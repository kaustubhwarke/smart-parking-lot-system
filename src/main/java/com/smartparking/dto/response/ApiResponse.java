package com.smartparking.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final String traceId;
    private final String spanId;
    private final LocalDateTime timestamp;

    private ApiResponse(Builder<T> b) {
        this.success = b.success;
        this.message = b.message;
        this.data = b.data;
        this.traceId = b.traceId;
        this.spanId = b.spanId;
        this.timestamp = b.timestamp != null ? b.timestamp : LocalDateTime.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public String getTraceId() {
        return traceId;
    }

    public String getSpanId() {
        return spanId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private boolean success;
        private String message;
        private T data;
        private String traceId;
        private String spanId;
        private LocalDateTime timestamp;

        public Builder<T> success(boolean v) {
            this.success = v;
            return this;
        }

        public Builder<T> message(String v) {
            this.message = v;
            return this;
        }

        public Builder<T> data(T v) {
            this.data = v;
            return this;
        }

        public Builder<T> traceId(String v) {
            this.traceId = v;
            return this;
        }

        public Builder<T> spanId(String v) {
            this.spanId = v;
            return this;
        }

        public Builder<T> timestamp(LocalDateTime v) {
            this.timestamp = v;
            return this;
        }

        public ApiResponse<T> build() {
            return new ApiResponse<>(this);
        }
    }
}
