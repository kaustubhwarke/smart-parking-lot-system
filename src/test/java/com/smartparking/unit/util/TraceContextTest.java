package com.smartparking.unit.util;

import com.smartparking.util.TraceContext;
import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TraceContext Unit Tests")
class TraceContextTest {

    @AfterEach
    void tearDown() {
        TraceContext.clear();
    }

    @Test
    @DisplayName("setTraceId and getTraceId should store and retrieve traceId")
    void setAndGet_traceId_shouldWork() {
        // Arrange
        String traceId = "abc123def456789012345678901234ab";
        // Act
        TraceContext.setTraceId(traceId);
        // Assert
        assertThat(TraceContext.getTraceId()).isEqualTo(traceId);
    }

    @Test
    @DisplayName("setSpanId and getSpanId should store and retrieve spanId")
    void setAndGet_spanId_shouldWork() {
        // Arrange
        String spanId = "1234567890abcdef";
        // Act
        TraceContext.setSpanId(spanId);
        // Assert
        assertThat(TraceContext.getSpanId()).isEqualTo(spanId);
    }

    @Test
    @DisplayName("clear should remove both traceId and spanId from ThreadLocal")
    void clear_shouldRemoveBothValues() {
        // Arrange
        TraceContext.setTraceId("trace-id");
        TraceContext.setSpanId("span-id");
        // Act
        TraceContext.clear();
        // Assert
        assertThat(TraceContext.getTraceId()).isNull();
        assertThat(TraceContext.getSpanId()).isNull();
    }

    @Test
    @DisplayName("getTraceId should return null when not set")
    void getTraceId_whenNotSet_shouldReturnNull() {
        assertThat(TraceContext.getTraceId()).isNull();
    }

    @Test
    @DisplayName("getSpanId should return null when not set")
    void getSpanId_whenNotSet_shouldReturnNull() {
        assertThat(TraceContext.getSpanId()).isNull();
    }

    @Test
    @DisplayName("ThreadLocal should be isolated between threads")
    void threadLocal_shouldBeIsolatedBetweenThreads() throws InterruptedException {
        // Arrange
        TraceContext.setTraceId("main-thread-trace");
        String[] threadTrace = {null};

        // Act
        Thread t = new Thread(() -> threadTrace[0] = TraceContext.getTraceId());
        t.start();
        t.join();

        // Assert – child thread should see null, not main thread's value
        assertThat(threadTrace[0]).isNull();
        assertThat(TraceContext.getTraceId()).isEqualTo("main-thread-trace");
    }
}

