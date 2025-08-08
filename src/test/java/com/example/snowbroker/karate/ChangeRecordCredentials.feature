@change @credentials @happy
Feature: Validate change and fetch credentials

  Background:
    * def springBase = karate.get('springBaseUrl')
    * def expressBase = karate.get('expressBaseUrl')

  Scenario: GET /validate/change/{group}/{changeRecord} - happy path mirrors express
    Given url springBase + '/validate/change/MyGroup/CHG0001234'
    When method get
    Then status 200
    * def springResp = response

    Given url expressBase + '/validate/change/MyGroup/CHG0001234'
    When method get
    Then status 200
    * def expressResp = response
    And match springResp == expressResp

  @notfound
  Scenario: GET /validate/change/{group}/{changeRecord} - 404 mirrors express
    Given url springBase + '/validate/change/MyGroup/CHG_DOES_NOT_EXIST'
    When method get
    Then status 404
    * def springErr = response

    Given url expressBase + '/validate/change/MyGroup/CHG_DOES_NOT_EXIST'
    When method get
    Then status 404
    * def expressErr = response
    And match springErr == expressErr
