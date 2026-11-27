Feature: Catalog

  Background:
    Given the catalog is shown

  @smoke
  Scenario: The first product shows its name and price
    Then the first product shows a name and a price
