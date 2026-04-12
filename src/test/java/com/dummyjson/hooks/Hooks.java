package com.dummyjson.hooks;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import com.dummyjson.utils.ConfigReader;
import com.dummyjson.utils.TestContext;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;

public class Hooks {
    
    private final TestContext context;

    // Thread-safe flag --> means that envrionment.properties written once across all threads
    private static final AtomicBoolean environmentWritten = new AtomicBoolean(false); // as flag to block writting environment.properties on every scenario

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void setupAllureEnvironment() {
        // Write environment.properties to be consumed by Allure widget 
        // Once per test run (not per scenario)
        // Use compareAndSet so the first thread wins
        if (environmentWritten.compareAndSet(false, true)) {
            writeAllureEnvironment();
        }
    }

    @Before (order = 1)
    public void beforeScenario(Scenario scenario) {
        Allure.parameter("Environment", ConfigReader.getEnvironment());

        logSynchronized(String.format(
            "Environment: %s%n"
            + "STARTING: %s%n"
            + "Tags: %s%n"
            + "Thread: %s%n",
            ConfigReader.getEnvironment(),
            scenario.getName(),
            scenario.getSourceTagNames(),
            Thread.currentThread().getName()
        ));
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
        
        failureLog.append("FAILED: ").append(scenario.getName())
                    .append(" [").append(Thread.currentThread().getName()).append("]\n");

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

        logSynchronized(failureLog.toString());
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

    /**
     * Writes environment.properties into allure-results directory
     * Called once per test run via AtomicBoolean guard
     */
    private void writeAllureEnvironment() {
        Properties envProps = new Properties();

        envProps.setProperty("Environment", ConfigReader.getEnvironment());
        envProps.setProperty("Base URL", ConfigReader.getBaseUrl());
        envProps.setProperty("Java Version", System.getProperty("java.version"));
        envProps.setProperty("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        envProps.setProperty("Parallel Threads", System.getProperty("cucumber.execution.parallel.config.fixed.parallelism", "4"));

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

    // Synchronized console output to prevent overlapping log lines from different threads
    private static synchronized void logSynchronized(String message) {
        System.out.println(message);
    }
}
