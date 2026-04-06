package com.dummyjson.specs;

import com.dummyjson.utils.ConfigReader;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Pre-configured Rest-assured request specifications that can be using by step definition
 * Can be use to configure how requests are sent, like base URI, content type, headers, query params, etc.
 */
public class RequestSpecs {
    
    private RequestSpecs() {

    }

    // Very basic spec JSON request without authentication, query params, etc.
    public static RequestSpecification defaultSpec() {
        return new RequestSpecBuilder()
                    .setBaseUri(ConfigReader.getBaseUrl())
                    .setContentType(ContentType.JSON)
                    .setAccept(ContentType.JSON)
                    .log(LogDetail.ALL)
                    .build();
    }

    public static RequestSpecification authSpec(String token) {
        return new RequestSpecBuilder()
                    .setBaseUri(ConfigReader.getBaseUrl())
                    .setContentType(ContentType.JSON)
                    .setAccept(ContentType.JSON)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();
    }
}
