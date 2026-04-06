package com.dummyjson.stepdefinitions;

import static io.restassured.RestAssured.given;

import com.dummyjson.specs.RequestSpecs;
import com.dummyjson.utils.TestContext;

import io.cucumber.java.en.When;
import io.restassured.response.Response;

public class AuthSteps {
    
    private final TestContext context;

    public AuthSteps(TestContext context) {
        this.context = context;
    }

    @When("I send an authenticated GET request to {string}")
    public void i_send_an_authenticated_get_request_to_string(String endpoint) {
        context.storeRequest("GET", endpoint, null);

        Response response = given()
                                .spec(RequestSpecs.authSpec(context.getAccessToken()))
                            .when()
                                .get(endpoint);

        context.setResponse(response);
    }
}
