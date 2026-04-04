package com.dummyjson.stepdefinitions;

import com.dummyjson.specs.RequestSpecs;
import com.dummyjson.utils.TestContext;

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
    public void i_send_a_get_request_to(String endpoint) {
        context.storeRequest("GET", endpoint, null);

        Response response = given().spec(RequestSpecs.defaultSpec())
                                .when().get(endpoint);

        context.setResponse(response);
    }

    // --- PARAMETERIZED ASSERTIONS ----------------------

    @Then("the response status code should be {int}")
    public void the_response_status_code_should_be(int expectedStatusCode) {
        assertEquals(expectedStatusCode, context.getResponse().getStatusCode(), 
            "Unexpected status code. Body: " + context.getResponse().asString());
    }

    @Then("the response should contain {string} field")
    public void the_response_should_contain_field(String fieldName) {
        assertNotNull(context.getResponse().jsonPath().get(fieldName),
            "Expected field '" + fieldName + "' not found in the response");
    }

    @Then("the response {string} field should be greater than {int}")
    public void the_response_field_should_be_greater_than(String fieldName, int minValue) {
        int actual = context.getResponse().jsonPath().getInt(fieldName);

        assertTrue(actual > minValue, 
            "Expected '" + fieldName + "' > " + minValue + " but was " + actual
        );
    }
}
