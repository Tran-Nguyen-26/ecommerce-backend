package com.ttn.ecommerce.shared.idempotency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("IdempotencyService")
class IdempotencyServiceTest {

    @Mock IdempotencyRecordRepository repository;
    @Mock ObjectMapper                objectMapper;

    @InjectMocks IdempotencyService idempotencyService;

    // ← Thêm constants
    private static final String KEY    =
        "550e8400-e29b-41d4-a716-446655440000";
    private static final String PATH   = "/api/v1/orders";
    private static final String BODY   = "{\"success\":true}";
    private static final int    STATUS = 200;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
            idempotencyService, "ttlHours", 24);
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("findExisting()")
    class FindExisting {

        @Test
        @DisplayName("Key + path chưa tồn tại → empty")
        void not_exists_returns_empty() {
            when(repository
                .findByIdempotencyKeyAndRequestPath(KEY, PATH))
                .thenReturn(Optional.empty());

            assertThat(idempotencyService
                .findExisting(KEY, PATH)).isEmpty();
        }

        @Test
        @DisplayName("Key tồn tại + chưa hết hạn → trả về record")
        void exists_not_expired_returns_record() {
            IdempotencyRecord record =
                new IdempotencyRecord();
            record.setIdempotencyKey(KEY);
            record.setRequestPath(PATH);
            record.setResponseBody(BODY);
            record.setHttpStatus(STATUS);
            record.setExpiresAt(
                LocalDateTime.now().plusHours(23));

            when(repository
                .findByIdempotencyKeyAndRequestPath(KEY, PATH))
                .thenReturn(Optional.of(record));

            assertThat(idempotencyService
                .findExisting(KEY, PATH)).isPresent();
        }

        @Test
        @DisplayName("Key tồn tại + đã hết hạn → empty")
        void exists_but_expired_returns_empty() {
            IdempotencyRecord record =
                new IdempotencyRecord();
            record.setIdempotencyKey(KEY);
            record.setRequestPath(PATH);
            record.setExpiresAt(
                LocalDateTime.now().minusHours(1));

            when(repository
                .findByIdempotencyKeyAndRequestPath(KEY, PATH))
                .thenReturn(Optional.of(record));

            assertThat(idempotencyService
                .findExisting(KEY, PATH)).isEmpty();
        }
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("Lưu record với đúng fields")
        void save_record_correctly() throws Exception {
            when(objectMapper.writeValueAsString(any()))
                .thenReturn(BODY);

            LocalDateTime before = LocalDateTime.now();

            idempotencyService.save(KEY, PATH, BODY, STATUS);

            ArgumentCaptor<IdempotencyRecord> captor =
                ArgumentCaptor.forClass(
                    IdempotencyRecord.class);
            verify(repository).save(captor.capture());

            IdempotencyRecord saved = captor.getValue();
            assertThat(saved.getIdempotencyKey())
                .isEqualTo(KEY);
            assertThat(saved.getRequestPath())
                .isEqualTo(PATH);
            assertThat(saved.getResponseBody())
                .isEqualTo(BODY);
            assertThat(saved.getHttpStatus())
                .isEqualTo(STATUS);
            assertThat(saved.getExpiresAt()).isNotNull();
            assertThat(saved.getExpiresAt())
                .isAfter(before.plusHours(23));
        }

        @Test
        @DisplayName("ObjectMapper fail → không throw, không lưu")
        void objectmapper_fail_no_exception()
                throws Exception {
            when(objectMapper.writeValueAsString(any()))
                .thenThrow(
                    new RuntimeException("json error"));

            assertThatNoException().isThrownBy(() ->
                idempotencyService.save(
                    KEY, PATH, BODY, STATUS));

            verify(repository, never()).save(any());
        }
    }

    // ═══════════════════════════════════════════════════
    @Nested
    @DisplayName("parseResponse()")
    class ParseResponse {

        @Test
        @DisplayName("Parse thành công → trả về đúng type")
        void parse_success() throws Exception {
            IdempotencyRecord record =
                new IdempotencyRecord();
            record.setResponseBody(BODY);

            when(objectMapper.readValue(BODY, String.class))
                .thenReturn("parsed");

            String result = idempotencyService
                .parseResponse(record, String.class);

            assertThat(result).isEqualTo("parsed");
        }

        @Test
        @DisplayName("Parse fail → throw RuntimeException")
        void parse_fail_throws() throws Exception {
            IdempotencyRecord record =
                new IdempotencyRecord();
            record.setResponseBody("invalid json");

            when(objectMapper.readValue(
                    "invalid json", String.class))
                .thenThrow(
                    new RuntimeException("parse error"));

            assertThatThrownBy(() ->
                idempotencyService.parseResponse(
                    record, String.class))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining(
                    "Failed to parse cached response");
        }
    }
}