Feature: List Multiple Items

    @smoke @list
    Scenario: Ability to list multiple items
        When I fetch all items
        Then a 200 response code is returned
        And a list of items is returned
