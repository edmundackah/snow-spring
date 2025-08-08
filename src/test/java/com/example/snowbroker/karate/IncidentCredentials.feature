@incident @credentials @happy
Feature: Validate incident and fetch credentials

  Background:
    * def springBase = karate.get('springBaseUrl')
    * def expressBase = karate.get('expressBaseUrl')

  Scenario: GET /validate/incident/{incident} - happy path mirrors express
    Given url springBase + '/validate/incident/INC123456'
    When method get
    Then status 200
    * def springResp = response

    Given url expressBase + '/validate/incident/INC123456'
    When method get
    Then status 200
    * def expressResp = response
    And match springResp == expressResp

  @notfound
  Scenario: GET /validate/incident/{incident} - 404 mirrors express
    Given url springBase + '/validate/incident/INC_DOES_NOT_EXIST'
    When method get
    Then status 404
    * def springErr = response

    Given url expressBase + '/validate/incident/INC_DOES_NOT_EXIST'
    When method get
    Then status 404
    * def expressErr = response
    And match springErr == expressErr
