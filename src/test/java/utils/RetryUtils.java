package utils;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RetryUtils {

    private static final Logger logger = LoggerFactory.getLogger(RetryUtils.class);

    public static <T> T retry(Supplier<T> action, int maxAttempts, long delayMs) {
        return retry(action, maxAttempts, delayMs, true);
    }

    public static <T> T retry(Supplier<T> action, int maxAttempts, long delayMs, boolean exponentialBackoff) {
        int attempt = 1;
        long currentDelay = delayMs;

        while (true) {
            try {
                logger.info("Attempt {} of {}", attempt, maxAttempts);
                T result = action.get();
                logger.debug("Action succeeded on attempt {}", attempt);
                return result;

            } catch (Exception e) {
                logger.warn("Attempt {} failed with error: {}", attempt, e.getMessage());

                if (attempt >= maxAttempts) {
                    logger.error("All {} attempts failed. Final error: {}", maxAttempts, e.getMessage());
                    throw new RuntimeException(e);
                }

                try {
                    logger.debug("Waiting {} ms before retry...", currentDelay);
                    Thread.sleep(currentDelay);

                    if (exponentialBackoff) {
                        currentDelay = Math.min(currentDelay * 2, 32000); // Max 32 seconds
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", ignored);
                }

                attempt++;
            }
        }
    }
}
