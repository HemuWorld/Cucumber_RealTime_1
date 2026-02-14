@ui @regression @search
Feature: Amazon product search

  As a user
  I want to search for products
  So that I can see relevant results

  Background:

  Scenario Outline: Search for a product and validate results
    When user enters "<product>" in search box
    And user clicks on search button
    Then search results should be displayed
    And results page should contain "<product>"

    Examples:
      | product    |
      | laptop     |
      | phone      |
      | headphones |
