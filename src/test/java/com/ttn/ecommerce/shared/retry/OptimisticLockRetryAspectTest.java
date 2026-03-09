package com.ttn.ecommerce.shared.retry;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.*;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;

import com.ttn.ecommerce.shared.exception.BusinessException;

@ExtendWith(MockitoExtension.class)
@DisplayName("OptimisticLockRetryAspect")
class OptimisticLockRetryAspectTest {

    @Mock ProceedingJoinPoint   joinPoint;
    @Mock RetryOnOptimisticLock annotation;
    @Mock Signature             signature;

    @InjectMocks OptimisticLockRetryAspect aspect;

    // ← Dùng lenient() thay vì @BeforeEach
    // → Tránh UnnecessaryStubbing khi test không dùng signature
    private void mockSignature() {
        lenient().when(joinPoint.getSignature())
            .thenReturn(signature);
        lenient().when(signature.getDeclaringTypeName())
            .thenReturn("TestClass");
        lenient().when(signature.getName())
            .thenReturn("testMethod");
    }

    @Test
    @DisplayName("Không có conflict → chạy 1 lần")
    void no_conflict_executes_once() throws Throwable {
        mockSignature();
        when(annotation.maxRetries()).thenReturn(3);
        when(annotation.delayMs()).thenReturn(100L);
        when(joinPoint.proceed()).thenReturn("ok");

        Object result = aspect.retry(joinPoint, annotation);

        assertThat(result).isEqualTo("ok");
        verify(joinPoint, times(1)).proceed();
    }

    @Test
    @DisplayName("Conflict vượt maxRetries → throw BusinessException")
    void exceeds_max_retries_throws() throws Throwable {
        mockSignature();
        when(annotation.maxRetries()).thenReturn(3);
        when(annotation.delayMs()).thenReturn(10L);
        when(joinPoint.proceed())
            .thenThrow(
                new OptimisticLockingFailureException("conflict"));

        assertThatThrownBy(() ->
            aspect.retry(joinPoint, annotation))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("thử lại");

        // maxRetries=3 → while(attempt < 3) → chạy 3 lần
        verify(joinPoint, times(3)).proceed();
    }

    @Test
    @DisplayName("Conflict 2 lần rồi thành công → retry đúng số lần")
    void conflict_twice_then_success() throws Throwable {
        mockSignature();
        when(annotation.maxRetries()).thenReturn(3);
        when(annotation.delayMs()).thenReturn(10L);
        when(joinPoint.proceed())
            .thenThrow(new OptimisticLockingFailureException("conflict"))
            .thenThrow(new OptimisticLockingFailureException("conflict"))
            .thenReturn("ok");

        Object result = aspect.retry(joinPoint, annotation);

        assertThat(result).isEqualTo("ok");
        // Lần 1 fail, lần 2 fail, lần 3 thành công
        verify(joinPoint, times(3)).proceed();
    }
}