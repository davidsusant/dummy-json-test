package com.dummyjson.stepdefinitions;

import com.dummyjson.specs.RequestSpecs;
import com.dummyjson.utils.ConfigReader;
import com.dummyjson.utils.TestContext;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommonSteps {
    
    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    // --- GET -------------------------------------------

    @When("I send a GET request to {string}")
    public void i_send_a_get_request_to_string(String endpoint) {
        context.storeRequest("GET", endpoint, null);

        Response response = given()
                                .spec(RequestSpecs.defaultSpec())
                            .when()
                                .get(endpoint);

        context.setResponse(response);
    }

    // --- POST ------------------------------------------

    @When("I send a POST request to {string} with body:")
    public void i_send_a_post_request_to_string_with_body(String endpoint, String body) {
        String resolveBody = ConfigReader.resolveVariable(body);
        
        context.storeRequest("POST", endpoint, resolveBody);

        Response response = given()
                                .spec(RequestSpecs.defaultSpec())
                                .body(resolveBody)
                            .when()
                                .post(endpoint);

        context.setResponse(response);
    }

    // --- PUT -------------------------------------------

    @When("I send a PUT request to {string} with body:")
    public void i_send_a_put_request_to_string_with_body(String endpoint, String body) {
        context.storeRequest("PUT", endpoint, body);

        Response response = given()
                                .spec(RequestSpecs.defaultSpec())
                                .body(body)
                            .when()
                                .put(endpoint);

        context.setResponse(response);
    }

    // --- DELETE ----------------------------------------

    @When("I send a DELETE request to {string}")
    public void i_send_a_delete_request_to_string(String endpoint) {
        context.storeRequest("DELETE", endpoint, null);

        Response response = given()
                                .spec(RequestSpecs.defaultSpec())
                            .when()
                                .delete(endpoint);

        context.setResponse(response);
    }

    // --- PARAMETERIZED ASSERTIONS ----------------------

    @Then("the response status code should be {int}")
    public void the_response_status_code_should_be_int(int expectedStatusCode) {
        assertEquals(expectedStatusCode, context.getResponse().getStatusCode(), 
            "Unexpected status code. Body: " + context.getResponse().asString());
    }

    @Then("the response should contain {string} field")
    public void the_response_should_contain_string_field(String fieldName) {
        assertNotNull(context.getResponse().jsonPath().get(fieldName),
            "Expected field '" + fieldName + "' not found in the response");
    }

    @Then("the response {string} field should be equal to {string}")
    public void the_response_string_field_should_be_equal_to_string(String fieldName, String expectedValue) {
        String resolveExpectedValue = ConfigReader.resolveVariable(expectedValue);
        String actualValue = context.getResponse().jsonPath().getString(fieldName);

        assertEquals(resolveExpectedValue, actualValue);
    }

    @Then("the response {string} field should be equal to {int}")
    public void the_response_string_field_should_be_equal_to_int(String fieldName, int expectedValue) {
        int actualValue = context.getResponse().jsonPath().getInt(fieldName);

        assertEquals(expectedValue, actualValue);
    }

    @Then("the response {string} field should be greater than {int}")
    public void the_response_string_field_should_be_greater_than_int(String fieldName, int minValue) {
        int actual = context.getResponse().jsonPath().getInt(fieldName);

        assertTrue(actual > minValue, 
            "Expected '" + fieldName + "' > " + minValue + " but was " + actual
        );
    }

    // --- STORE RESPONSE INTO CONTEXT -------------------

    @And("I store {string} from the response")
    public void i_store_string_from_the_response(String fieldName) {
        Object value = context.getResponse().jsonPath().get(fieldName);

        assertNotNull(value, 
            "Failed to store '" + fieldName + "': Field not found in response"
        );

        String stringValue = value.toString();

        context.set(fieldName, stringValue);

        // Set specific context for auth values
        // Could gain benefit from this concept for better execution speed
        if ("accessToken".equals(fieldName)) {
            context.setAccessToken(stringValue);
        } else if ("refreshToken".equals(fieldName)) {
            context.setRefreshToken(stringValue);
        }
    }
}
