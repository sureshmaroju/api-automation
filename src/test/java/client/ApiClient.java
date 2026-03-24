package client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;
import io.restassured.response.Response;
import utils.PropertiesLoader;
import utils.RetryUtils;

public class ApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    private static final String BASE_URL = PropertiesLoader.getProperty("api.base.url", "https://api.restful-api.dev/collections/products/objects");
    private static final int MAX_RETRIES = PropertiesLoader.getIntProperty("api.max.retries", 3);
    private static final int RETRY_DELAY_MS = PropertiesLoader.getIntProperty("api.retry.delay.ms", 1000);
    private static final String API_KEY = PropertiesLoader.getPropertyWithEnvironmentOverride("api.key", "API_KEY");

    public Response createObject(Object payload) {
        logger.info("Creating object with payload: {}", payload);
        return RetryUtils.retry(
                () -> {
                    logger.debug("POST request to {}", BASE_URL);
                    Response response = given()
                            .header("x-api-key", API_KEY)
                            .contentType("application/json")
                            .body(payload)
                            .post(BASE_URL);
                    logger.debug("Response status: {} | Body: {}", response.getStatusCode(), response.getBody().asString());
                    return response;
                },
                MAX_RETRIES,
                RETRY_DELAY_MS
        );
    }

    public Response getObject(String id) {
        logger.info("Fetching object with ID: {}", id);
        return RetryUtils.retry(
                () -> {
                    logger.debug("GET request to {}/{}", BASE_URL, id);
                    return given()
                            .header("x-api-key", API_KEY)
                            .get(BASE_URL + "/" + id);
                },
                MAX_RETRIES,
                RETRY_DELAY_MS
        );
    }

    public Response getAll() {
        logger.info("Fetching all objects");
        return RetryUtils.retry(
                () -> {
                    logger.debug("GET request to {}", BASE_URL);
                    return given()
                            .header("x-api-key", API_KEY)
                            .get(BASE_URL);
                },
                MAX_RETRIES,
                RETRY_DELAY_MS
        );
    }

    public Response deleteObject(String id) {
        logger.info("Deleting object with ID: {}", id);
        return RetryUtils.retry(
                () -> {
                    logger.debug("DELETE request to {}/{}", BASE_URL, id);
                    return given()
                            .header("x-api-key", API_KEY)
                            .delete(BASE_URL + "/" + id);
                },
                MAX_RETRIES,
                RETRY_DELAY_MS
        );
    }
}

