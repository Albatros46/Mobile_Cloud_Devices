Feature: Product quantity

  Background:
    Given the catalog is shown
    And I open the first product

  Scenario: The product page shows the product that was opened
    Then the product page shows the name of the first product

  Scenario: Plus raises the quantity
    When I increase the quantity
    Then the quantity is 2

  Scenario: Minus lowers the quantity again
    When I increase the quantity
    And I decrease the quantity
    Then the quantity is 1
