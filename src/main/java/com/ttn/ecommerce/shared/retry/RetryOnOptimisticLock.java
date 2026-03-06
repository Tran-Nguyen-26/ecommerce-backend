package com.ttn.ecommerce.shared.retry;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RetryOnOptimisticLock {
  int maxRetries() default 3;
  long delayMs() default 100;  // delay giữa các lần retry
}