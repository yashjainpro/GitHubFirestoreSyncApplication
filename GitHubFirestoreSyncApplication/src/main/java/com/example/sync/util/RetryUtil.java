package com.example.sync.util;

import java.util.concurrent.Callable;
import java.util.function.Predicate;

public class RetryUtil {

    public static <T> T withExponentialBackoff(
            Callable<T> callable,
            int maxAttempts,
            long initialDelayMs,
            long maxDelayMs,
            Predicate<Exception> isRetryable
    ) throws Exception {
        int attempt = 1;
        long delay = initialDelayMs;
        while (true) {
            try {
                return callable.call();
            } catch (Exception e) {
                boolean retryable = isRetryable == null ? true : isRetryable.test(e);
                if (attempt >= maxAttempts || !retryable) {
                    throw e;
                }
                Thread.sleep(delay);
                delay = Math.min(maxDelayMs, delay * 2);
                attempt++;
            }
        }
    }
}
