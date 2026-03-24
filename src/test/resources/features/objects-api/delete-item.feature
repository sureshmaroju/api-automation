Feature: Delete Item

    @smoke @delete @requiresItem
    Scenario: Ability to delete an item
        Given an existing item is available
        When the request to delete the item is made
        Then a 200 response code is returned
