Feature: Products API

    Scenario: Get all products
        When I send a GET request to "/products"
        Then the response status code should be 200
        And the response should contain "products" field
        And the response "total" field should be greater than 0