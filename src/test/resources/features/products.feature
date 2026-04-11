@products
Feature: Products API

    Scenario: Get all products
        When I send a GET request to "/products"
        Then the response status code should be 200
        And the response should contain "products" field
        And the response "total" field should be greater than 0

    Scenario: Get a single product by ID
        When I send a GET request to "/products/1"
        Then the response status code should be 200
        And the response "id" field should be equal to 1
        And the response should contain "title" field
        And the response should contain "price" field

    Scenario: Search products
        When I send a GET request to "products/search?q=phone"
        Then the response status code should be 200
        And the response should contain "products" field

    Scenario: Get products with limit and skip
        When I send a GET request to "/products?limit=5&skip=10"
        Then the response status code should be 200
        And the response "limit" field should be equal to 5
        And the response "skip" field should be equal to 10

    Scenario: Add a new product
        When I send a POST request to "/products/add" with body:
            """
            {
                "title": "Test Product",
                "price": 99.99,
                "description": "A test product"
            }
            """
        Then the response status code should be 201
        And the response "title" field should be equal to "Test Product"

    Scenario: Update a product
        When I send a PUT request to "/products/1" with body:
            """
            {
                "title": "Updated Product Title"
            }
            """
        Then the response status code should be 200
        And the response "title" field should be equal to "Updated Product Title"

    Scenario: Delete a product
        When I send a DELETE request to "/products/1"
        Then the response status code should be 200
        And the response should contain "isDeleted" field