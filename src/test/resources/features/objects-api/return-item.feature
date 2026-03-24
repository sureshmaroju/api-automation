Feature: Return Item

    @smoke @retrieve @requiresItem
    Scenario: Ability to retrieve an item
        Given an existing item is available
        When the request to fetch the item is made
        Then a 200 response code is returned
        And the item details are returned
        And verify item contains id
        And verify item contains name
