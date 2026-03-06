package com.ttn.ecommerce.shared.retry;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import com.ttn.ecommerce.shared.exception.BusinessException;
import com.ttn.ecommerce.shared.exception.ErrorCode;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class OptimisticLockRetryAspect {

  @Around("@annotation(retry)")
  public Object retry(ProceedingJoinPoint pjp, RetryOnOptimisticLock retry) throws Throwable {
    int maxRetries = retry.maxRetries();
    long delayMs   = retry.delayMs();
    int attempt    = 0;
    Throwable lastException = null;

    while (attempt < maxRetries) {
      try {
        return pjp.proceed();
      } catch (OptimisticLockingFailureException e) {
        attempt++;
        lastException = e;

        log.warn("Optimistic lock conflict — {}.{}() attempt {}/{}",
          pjp.getSignature().getDeclaringTypeName(),
          pjp.getSignature().getName(),
          attempt, maxRetries);

        if (attempt < maxRetries) {
          // Exponential backoff: 100ms, 200ms, 400ms
          Thread.sleep(delayMs * attempt);
        }
      }
    }

    log.error("Max retries {} reached for {}.{}()",
      maxRetries,
      pjp.getSignature().getDeclaringTypeName(),
      pjp.getSignature().getName());

    throw new BusinessException(ErrorCode.OUT_OF_STOCK,
      "Sản phẩm đang được nhiều người mua, vui lòng thử lại");
  }
}