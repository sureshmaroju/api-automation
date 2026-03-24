Feature: Negative and Edge Case Scenarios

    @negative @retrieve
    Scenario: Ability to retrieve an item with an invalid ID
        Given an invalid item ID is used
        When the request to fetch the item is made
        Then a 404 response code is returned
        And the error message contains "was not found"

    @negative @delete @requiresItem
    Scenario: Ability to delete an item twice
        Given an existing item is available
        When the request to delete the item is made
        Then a 200 response code is returned
        When the request to delete the same item is made again
        Then a 404 response code is returned
        And the error message contains "was not found"

    @negative @create
    Scenario: Ability to create an item with an invalid payload type
        Given an invalid item payload type is prepared
        When the request to add the item is made
        Then a 400 response code is returned
        And the error message contains "incorrect body json"
