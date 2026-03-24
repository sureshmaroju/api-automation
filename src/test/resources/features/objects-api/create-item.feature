Feature: Create Item

    @smoke @create
    Scenario: Ability to create an item
        Given a "Apple MacBook Pro 16" item is created
        And the CPU model is "Intel Core i9"
        And has a price of "1849.99"
        When the request to add the item is made
        Then a 200 response code is returned
        And a "Apple MacBook Pro 16" is created