package hooks;

import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.ApiClient;
import context.TestContext;
import context.TestContextManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.restassured.response.Response;
import models.ObjectPayload;

public class Hooks {

    private static final Logger logger = LoggerFactory.getLogger(Hooks.class);
    private final ApiClient client = new ApiClient();

    @Before
    public void setup() {
        logger.info("=== Starting Test Scenario ===");
        TestContextManager.getContext();
        logger.debug("Test context initialized");
    }

    @Before("@requiresItem")
    public void createPrerequisiteItem() {
        logger.info("Creating prerequisite item for tagged scenario");
        TestContext context = TestContextManager.getContext();

        ObjectPayload payload = ObjectPayload.builder()
                .name("Test_Item_" + UUID.randomUUID())
                .data(Map.of("testData", "sampleValue"))
                .build();

        Response response = client.createObject(payload);
        String objectId = response.jsonPath().getString("id");

        context.setPayload(payload);
        context.setResponse(response);
        context.setObjectId(objectId);
        context.setCleanupObjectId(objectId);
        logger.info("Prerequisite item created with ID: {}", objectId);
    }

    @After
    public void cleanup() {
        logger.info("=== Cleaning up Test Scenario ===");
        try {
            TestContext context = TestContextManager.getContext();

            if (context.getCleanupObjectId() != null && !context.getCleanupObjectId().isEmpty()) {
                logger.info("Deleting object with ID: {}", context.getCleanupObjectId());
                client.deleteObject(context.getCleanupObjectId());
                logger.debug("Object deleted successfully");
            }
        } catch (Exception e) {
            logger.warn("Error during cleanup: {}", e.getMessage());
        } finally {
            TestContextManager.clear();
            logger.debug("Test context cleared");
        }
    }
}
