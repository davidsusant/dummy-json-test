package com.dummyjson.hooks;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import com.dummyjson.utils.ConfigReader;
import com.dummyjson.utils.TestContext;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;

public class Hooks {
    
    private final TestContext context;
    private static boolean environmentWritten = false; // as flag to block writting environment.properties on every scenario

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void setupAllureEnvironment() {
        // Write environment.properties to be consumed by Allure widget once per test run (not per scenario)
        if (!environmentWritten) {
            writeAllureEnvironment();
            environmentWritten = true;
        }
    }

    @Before (order = 1)
    public void beforeScenario(Scenario scenario) {
        String environment = ConfigReader.getEnvironment();

        Allure.parameter("Environment", environment);

        System.out.println("ENVIRONMENT: " + environment);
        System.out.println("STARTING: " + scenario.getName());
        System.out.println("Tags: " + scenario.getSourceTagNames());
    }

    @After
    public void afterScenario(Scenario scenario) {
        // Always attach the last response to Allure for traceability
        attachResponseToAllure();

        // Log the failure for easier debug
        if (scenario.isFailed()) {
            attachRequestToAllure();
            logFailureDetails(scenario);
        }

        System.out.println("FINISHED: " + scenario.getName() + " -> " + scenario.getStatus());

        // Reset TestContext
        context.resetContext();
    }

    // --- Private Methods -----------------------------------------------

    private void logFailureDetails(Scenario scenario) {
        StringBuilder failureLog = new StringBuilder();
        
        failureLog.append("FAILED: ").append(scenario.getName()).append("\n");

        // Look to the what was sent before it return an error (request tracking)
        if (context.getLastRequestMethod() != null) {
            failureLog.append("Request: ")
                        .append(context.getLastRequestMethod()).append(" ")
                        .append(context.getLastRequestEndpoint()).append("\n");

            if (context.getLastRequestBody() != null) {
                failureLog.append("Request body:\n")
                            .append(context.getLastRequestBody()).append("\n");
            }
        }

        // Look to the what response came back
        if (context.getResponse() != null) {
            String responseBody = context.getResponse().asPrettyString();
            int statusCode = context.getResponse().getStatusCode();

            failureLog.append("Status code: ").append(statusCode).append("\n");
            failureLog.append("Response body:\n").append(responseBody).append("\n");

            // Attach response to Cucumber report
            scenario.attach(responseBody, "application/json", "API Response");
        }

        System.err.println(failureLog);
    }

    private void attachRequestToAllure() {
        if (context.getLastRequestMethod() != null) {
            StringBuilder requestInfo = new StringBuilder();
            requestInfo.append(context.getLastRequestMethod())
                            .append(" ").append(context.getLastRequestEndpoint());

            if (context.getLastRequestBody() != null) {
                requestInfo.append("\n\n").append(context.getLastRequestBody());
            }

            Allure.attachment("Request", requestInfo.toString());
        }
    }

    private void attachResponseToAllure() {
        if (context.getResponse() != null) {
            String responseBody = context.getResponse().asPrettyString();
            int statusCode = context.getResponse().getStatusCode();

            Allure.attachment("Response (Status: " + statusCode + ")", responseBody);
        }
    }

    private void writeAllureEnvironment() {
        Properties envProps = new Properties();

        envProps.setProperty("Environment", ConfigReader.getEnvironment());
        envProps.setProperty("Base URL", ConfigReader.getBaseUrl());
        envProps.setProperty("Java Version", System.getProperty("java.version"));
        envProps.setProperty("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));

        try {
            String resultsDir = "build/allure-results";
            new java.io.File(resultsDir).mkdirs();
            try (FileOutputStream out = new FileOutputStream(resultsDir + "/environment.properties")) {
                envProps.store(out, null);
            }
        } catch (IOException e) {
            System.out.println("[Hooks] Warning: could not write Allure environment.properties - " + e.getMessage());
        }
    }
}
