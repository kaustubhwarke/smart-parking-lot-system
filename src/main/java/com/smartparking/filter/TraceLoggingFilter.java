package com.smartparking.filter;

import com.smartparking.util.IdGenerator;
import com.smartparking.util.TraceContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Servlet filter that intercepts every incoming HTTP request to:
 * <ul>
 *   <li>Generate a 32-hex traceId (or propagate from X-Trace-Id header)</li>
 *   <li>Generate a 16-hex spanId per request</li>
 *   <li>Store both in SLF4J MDC for structured log output</li>
 *   <li>Store both in TraceContext (ThreadLocal) for access in exception handler</li>
 *   <li>Set X-Trace-Id / X-Span-Id on the response headers</li>
 *   <li>Log request start, end, HTTP status, and duration</li>
 * </ul>
 */
@Component
@Order(1)
public class TraceLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TraceLoggingFilter.class);

    private static final String HEADER_TRACE_ID = "X-Trace-Id";
    private static final String HEADER_SPAN_ID  = "X-Span-Id";
    private static final String MDC_TRACE_ID    = "traceId";
    private static final String MDC_SPAN_ID     = "spanId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String traceId = request.getHeader(HEADER_TRACE_ID);
        if (traceId == null || traceId.isBlank()) {
            traceId = IdGenerator.generateTraceId();
        }
        String spanId = IdGenerator.generateSpanId();

        // Put into SLF4J MDC for log pattern interpolation
        MDC.put(MDC_TRACE_ID, traceId);
        MDC.put(MDC_SPAN_ID, spanId);

        // Put into ThreadLocal for use in GlobalExceptionHandler
        TraceContext.setTraceId(traceId);
        TraceContext.setSpanId(spanId);

        // Echo tracing headers back to the caller
        response.setHeader(HEADER_TRACE_ID, traceId);
        response.setHeader(HEADER_SPAN_ID, spanId);

        long start = System.currentTimeMillis();
        log.info("→ {} {} [traceId={} spanId={}]",
                request.getMethod(), request.getRequestURI(), traceId, spanId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("← {} {} status={} ({}ms) [traceId={} spanId={}]",
                    request.getMethod(), request.getRequestURI(),
                    response.getStatus(), elapsed, traceId, spanId);
            MDC.remove(MDC_TRACE_ID);
            MDC.remove(MDC_SPAN_ID);
            TraceContext.clear();
        }
    }
}

