package context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestContextManager {

    private static final Logger logger = LoggerFactory.getLogger(TestContextManager.class);

    private static final ThreadLocal<TestContext> context =
            ThreadLocal.withInitial(TestContext::new);

    public static TestContext getContext() {
        logger.debug("Getting context for thread: {}", Thread.currentThread().getId());
        return context.get();
    }

    public static void clear() {
        logger.debug("Clearing context for thread: {}", Thread.currentThread().getId());
        context.remove();
    }
}

