@users
Feature: Users API

    Scenario: Get all users
        When I send a GET request to "/users"
        Then the response status code should be 200
        And the response should contain "users" field
        And the response "total" field should be greater than 0

    Scenario: Get a single user by ID
        When I send a GET request to "/users/1"
        Then the response status code should be 200
        And the response "id" field should be equal to 1
        And the response should contain "firstName" field
        And the response should contain "email" field

    Scenario: Search users
        When I send a GET request to "/users/search?q=John"
        Then the response status code should be 200
        And the response should contain "users" field

    Scenario: Get non-existent user returns 404
        When I send a GET request to "/users/9999"
        Then the response status code should be 404
        And the response should contain "message" field