package com.dummyjson.utils;

import io.restassured.response.Response;

/**
 * TestContext is like an on-the-fly object that can share informations between step definitions
 * The informations inject using PicoContainer
 * TestContext is created fresh for each scenario
 */
public class TestContext {
    
    private Response response;

    // --- Variables for request tracking --------

    private String lastRequestMethod;
    private String lastRequestEndpoint;
    private String lastRequestBody;
    
    // --- Response ------------------------------

    public Response getResponse() {
        return response;
    }

    public void setResponse(Response response) {
        this.response = response;
    }

    // --- Store Request Log ----------------------
    // This methods should be used on step defs everytime before each call
    // The log populated by this methods will be read by Hooks @After to log what was sent for easier debugging

    public void storeRequest(String requestMethod, String requestEndpoint, String requestBody) {
        this.lastRequestMethod = requestMethod;
        this.lastRequestEndpoint = requestEndpoint;
        this.lastRequestBody = requestBody;
    }

    public String getLastRequestMethod() {
        return lastRequestMethod;
    }

    public String getLastRequestEndpoint() {
        return lastRequestEndpoint;
    }

    public String getLastRequestBody() {
        return lastRequestBody;
    }

    // --- Reset all the context ------------------
    // Should be called by Hooks @After

    public void resetContext() {
        this.response = null;
        this.lastRequestMethod = null;
        this.lastRequestEndpoint = null;
        this.lastRequestBody = null;
    }
}
