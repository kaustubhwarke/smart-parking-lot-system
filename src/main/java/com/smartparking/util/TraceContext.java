package com.smartparking.util;

/**
 * Thread-local holder for distributed tracing context (traceId and spanId).
 * Populated by TraceLoggingFilter at the start of each HTTP request
 * and cleared at the end to prevent memory leaks.
 */
public final class TraceContext {

    private static final ThreadLocal<String> TRACE_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> SPAN_ID_HOLDER = new ThreadLocal<>();

    private TraceContext() {
    }

    public static void setTraceId(String traceId) {
        TRACE_ID_HOLDER.set(traceId);
    }

    public static String getTraceId() {
        return TRACE_ID_HOLDER.get();
    }

    public static void setSpanId(String spanId) {
        SPAN_ID_HOLDER.set(spanId);
    }

    public static String getSpanId() {
        return SPAN_ID_HOLDER.get();
    }

    public static void clear() {
        TRACE_ID_HOLDER.remove();
        SPAN_ID_HOLDER.remove();
    }
}

