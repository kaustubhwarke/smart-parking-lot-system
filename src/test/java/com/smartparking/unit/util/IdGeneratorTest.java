package com.smartparking.unit.util;

import com.smartparking.util.IdGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("IdGenerator Unit Tests")
class IdGeneratorTest {

    @Test
    @DisplayName("generateTraceId should return 32 lowercase hex characters")
    void generateTraceId_shouldReturn32HexChars() {
        String traceId = IdGenerator.generateTraceId();
        assertThat(traceId).hasSize(32).matches("[0-9a-f]{32}");
    }

    @Test
    @DisplayName("generateSpanId should return 16 lowercase hex characters")
    void generateSpanId_shouldReturn16HexChars() {
        String spanId = IdGenerator.generateSpanId();
        assertThat(spanId).hasSize(16).matches("[0-9a-f]{16}");
    }

    @RepeatedTest(5)
    @DisplayName("generateTraceId should produce unique values on each call")
    void generateTraceId_shouldBeUnique() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            ids.add(IdGenerator.generateTraceId());
        }
        assertThat(ids).hasSize(100);
    }

    @RepeatedTest(5)
    @DisplayName("generateSpanId should produce unique values on each call")
    void generateSpanId_shouldBeUnique() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            ids.add(IdGenerator.generateSpanId());
        }
        assertThat(ids).hasSize(100);
    }

    @Test
    @DisplayName("generated IDs should not contain uppercase letters")
    void generatedIds_shouldBeLowercase() {
        String traceId = IdGenerator.generateTraceId();
        assertThat(traceId).isEqualTo(traceId.toLowerCase());
        String spanId = IdGenerator.generateSpanId();
        assertThat(spanId).isEqualTo(spanId.toLowerCase());
    }
}

