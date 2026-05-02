package com.smartparking.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private final boolean success;
    private final int status;
    private final String error;
    private final String message;
    private final String path;
    private final String traceId;
    private final String spanId;
    private final List<String> details;
    private final LocalDateTime timestamp;

    private ErrorResponse(Builder b) {
        this.success = b.success;
        this.status = b.status;
        this.error = b.error;
        this.message = b.message;
        this.path = b.path;
        this.traceId = b.traceId;
        this.spanId = b.spanId;
        this.details = b.details;
        this.timestamp = b.timestamp != null ? b.timestamp : LocalDateTime.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public String getTraceId() {
        return traceId;
    }

    public String getSpanId() {
        return spanId;
    }

    public List<String> getDetails() {
        return details;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private boolean success;
        private int status;
        private String error;
        private String message;
        private String path;
        private String traceId;
        private String spanId;
        private List<String> details;
        private LocalDateTime timestamp;

        public Builder success(boolean v) {
            this.success = v;
            return this;
        }

        public Builder status(int v) {
            this.status = v;
            return this;
        }

        public Builder error(String v) {
            this.error = v;
            return this;
        }

        public Builder message(String v) {
            this.message = v;
            return this;
        }

        public Builder path(String v) {
            this.path = v;
            return this;
        }

        public Builder traceId(String v) {
            this.traceId = v;
            return this;
        }

        public Builder spanId(String v) {
            this.spanId = v;
            return this;
        }

        public Builder details(List<String> v) {
            this.details = v;
            return this;
        }

        public Builder timestamp(LocalDateTime v) {
            this.timestamp = v;
            return this;
        }

        public ErrorResponse build() {
            return new ErrorResponse(this);
        }
    }
}
