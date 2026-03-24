package steps;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.ApiClient;
import context.TestContextManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import models.ObjectPayload;


public class ObjectsAPISteps {

    private static final Logger logger = LoggerFactory.getLogger(ObjectsAPISteps.class);
    private final ApiClient client = new ApiClient();

    @Given("a \"{}\" item is created")
    public void itemIsCreated(String itemName) {
        logger.info("Creating item: {}", itemName);
        TestContextManager.getContext().setItemName(itemName);
    }

    @And("the CPU model is \"{}\"")
    public void setCpuModel(String cpuModel) {
        logger.info("Setting CPU model: {}", cpuModel);
        TestContextManager.getContext().setCpuModel(cpuModel);
    }

    @And("has a price of \"{}\"")
    public void setPrice(String price) {
        logger.info("Setting price: {}", price);
        TestContextManager.getContext().setPrice(price);
        buildPayload();
    }

    @When("the request to add the item is made")
    public void createObject() {
        logger.info("Making request to create object");
        var context = TestContextManager.getContext();

        Response response = client.createObject(context.getPayload());
        context.setResponse(response);

        String objectId = response.jsonPath().getString("id");
        context.setObjectId(objectId);
        context.setCleanupObjectId(objectId);
        logger.info("Object created with ID: {}", objectId);
    }

    @Then("a {int} response code is returned")
    public void verifyStatusCode(int statusCode) {
        logger.info("Verifying status code: {}", statusCode);
        TestContextManager.getContext()
                .getResponse()
                .then()
                .statusCode(statusCode);
        logger.debug("Status code verified successfully");
    }

    @Then("a \"{}\" is created")
    public void verifyObjectCreated(String itemName) {
        logger.info("Verifying object with name: {}", itemName);
        Response response = TestContextManager.getContext().getResponse();

        response.then()
                .body("name", equalTo(itemName))
                .body("id", notNullValue());

        logger.debug("Object verification successful");
    }

    @Given("an existing item is available")
    public void existingItemIsAvailable() {
        logger.info("Verifying prerequisite item is available in scenario context");
        String objectId = TestContextManager.getContext().getObjectId();
        assertFalse(objectId == null || objectId.isBlank(),
                "Expected a prerequisite item to exist before this step");
        logger.info("Prerequisite item is available with ID: {}", objectId);
    }

    @Given("an invalid item ID is used")
    public void invalidItemIdIsUsed() {
        logger.info("Setting an invalid item ID in scenario context");
        TestContextManager.getContext().setObjectId("nonexistent-id-123");
    }

    @Given("an item request is prepared without required fields")
    public void itemRequestWithoutRequiredFields() {
        logger.info("Preparing item request without required fields");
        TestContextManager.getContext().setPayload(ObjectPayload.builder().build());
    }

    @Given("an invalid item payload type is prepared")
    public void invalidItemPayloadTypeIsPrepared() {
        logger.info("Preparing invalid item payload type");
        TestContextManager.getContext().setPayload("\"invalid-payload\"");
    }

    @When("the request to fetch the item is made")
    public void retrieveObject() {
        logger.info("Fetching object");
        var context = TestContextManager.getContext();
        Response response = client.getObject(context.getObjectId());
        context.setResponse(response);
        logger.debug("Object retrieved successfully");
    }

    @Then("the item details are returned")
    public void verifyItemDetails() {
        logger.info("Verifying item details");
        Response response = TestContextManager.getContext().getResponse();

        response.then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("name", notNullValue());

        logger.debug("Item details verified");
    }

    @Then("verify item contains {}")
    public void verifyItemContains(String field) {
        logger.info("Verifying item contains field: {}", field);
        Response response = TestContextManager.getContext().getResponse();

        response.then()
                .body(field, notNullValue());

        logger.debug("Field verification successful");
    }
  
    @When("I fetch all items")
    public void retrieveAllObjects() {
        logger.info("Fetching all objects");
        Response response = client.getAll();
        TestContextManager.getContext().setResponse(response);
        logger.debug("All objects retrieved successfully");
    }

    @Then("a list of items is returned")
    public void verifyItemList() {
        logger.info("Verifying list of items");
        Response response = TestContextManager.getContext().getResponse();

        response.then()
                .statusCode(200)
                .body("$", hasSize(greaterThan(0)));

        logger.debug("Item list verification successful");
    }

    @When("the request to delete the item is made")
    public void deleteObject() {
        logger.info("Sending DELETE request");
        var context = TestContextManager.getContext();
        String objectId = context.getObjectId();
        Response response = client.deleteObject(objectId);
        context.setResponse(response);
        if (response.getStatusCode() == 200) {
            context.setDeletedObjectId(objectId);
            context.setObjectId(null);
            context.setCleanupObjectId(null);
        }
        logger.debug("DELETE request sent successfully");
    }

    @When("the request to delete the same item is made again")
    public void deleteSameItemAgain() {
        logger.info("Sending DELETE request for the same item again");
        var context = TestContextManager.getContext();
        Response response = client.deleteObject(context.getDeletedObjectId());
        context.setResponse(response);
        logger.debug("Second DELETE request sent successfully");
    }

    @Then("the error message contains \"{}\"")
    public void verifyErrorMessageContains(String message) {
        logger.info("Verifying error message contains: {}", message);
        TestContextManager.getContext()
                .getResponse()
                .then()
                .body("error", notNullValue())
                .body("error", org.hamcrest.Matchers.containsString(message));
        logger.debug("Error message verified successfully");
    }

    private void buildPayload() {
        var context = TestContextManager.getContext();
        Map<String, Object> data = new HashMap<>();
        data.put("CPU model", context.getCpuModel());
        data.put("price", context.getPrice());

        ObjectPayload payload = ObjectPayload.builder()
                .name(context.getItemName())
                .data(data)
                .build();

        context.setPayload(payload);
        logger.debug("Payload built: {}", payload);
    }
}
