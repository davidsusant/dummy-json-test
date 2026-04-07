package com.dummyjson.utils;

import java.util.HashMap;
import java.util.Map;

import io.restassured.response.Response;


/**
 * TestContext is like an on-the-fly object that can share informations between step definitions
 * The informations inject using PicoContainer
 * TestContext is created fresh for each scenario
 * 
 * List of data that can be stored as context:
 *  1. Frequently used values like response, tokens
 *  2. Response map 
 *  3. Generic key-value
 */
public class TestContext {
    
    private Response response;
    private String accessToken;
    private String refreshToken;

    // --- Variables for request tracking --------

    private String lastRequestMethod;
    private String lastRequestEndpoint;
    private String lastRequestBody;

    // Variable for generic key-value

    private final Map<String, Object> scenarioData = new HashMap<>();
    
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

    // --- Generic context stored -----------------

    public void set(String key, Object value) {
        scenarioData.put(key, value);
    }

    // --- Context stored for Auth ----------------

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    // --- Reset all the context ------------------
    // Should be called by Hooks @After

    public void resetContext() {
        this.response = null;
        this.lastRequestMethod = null;
        this.lastRequestEndpoint = null;
        this.lastRequestBody = null;
        this.accessToken = null;
        this.refreshToken = null;
        this.scenarioData.clear();
    }
}
