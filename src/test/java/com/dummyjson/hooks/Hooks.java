package com.dummyjson.hooks;

import com.dummyjson.utils.ConfigReader;
import com.dummyjson.utils.TestContext;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {
    
    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void beforeScenario(Scenario scenario) {
        System.out.println("ENVIRONMENT: " + ConfigReader.getEnvironment());
        System.out.println("STARTING: " + scenario.getName());
        System.out.println("Tags: " + scenario.getSourceTagNames());
    }

    @After
    public void afterScenario(Scenario scenario) {
        // Log the failure for easier debug
        if (scenario.isFailed()) {
            logFailureDetails(scenario);
        }

        System.out.println("FINISHED: " + scenario.getName() + " -> " + scenario.getStatus());

        // Reset TestContext
        context.resetContext();
    }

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
            failureLog.append("Response body:\n").append(responseBody).append("\n|");

            // Attach response to Cucumber report
            scenario.attach(responseBody, "application/json", "API Response");
        }

        System.err.println(failureLog);
    }
}
