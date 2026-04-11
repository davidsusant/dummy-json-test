@auth
Feature: Auth API

    Scenario: Login with valid credentials
        When I send a POST request to "/auth/login" with body:
            """
            {
                "username": "{ENV:VALID_USERNAME}",
                "password": "{ENV:VALID_PASSWORD}"
            }
            """
        Then the response status code should be 200
        And the response should contain "accessToken" field
        And the response should contain "refreshToken" field
        And the response "username" field should be equal to "{ENV:VALID_USERNAME}"

    Scenario: Login with invalid credentials
        When I send a POST request to "/auth/login" with body:
            """
            {
                "usernanme": "{ENV:INVALID_USERNAME}",
                "password": "{ENV:INVALID_PASSWORD}"
            }
            """
        Then the response status code should be 400
        And the response should contain "message" field

    Scenario: Access unauthenticated resource with token
        Given I send a POST request to "/auth/login" with body:
            """
            {
                "username": "{ENV:VALID_USERNAME}",
                "password": "{ENV:VALID_PASSWORD}"
            }
            """
        And the response status code should be 200
        And I store "accessToken" from the response
        When I send an authenticated GET request to "/auth/me"
        Then the response status code should be 200
        And the response should contain "id" field
        And the response should contain "username" field
        And the response "username" field should be equal to "{ENV:VALID_USERNAME}"