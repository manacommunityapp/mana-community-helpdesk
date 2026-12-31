Feature: Helpdesk microservice analytics and assets RBAC

  Background:
    * url baseUrl

  Scenario: Unauthenticated calls fail and helpdesk analytics/assets guard regular residents
    * configure headers = null
    Given path '/api/helpdesk/analytics'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/helpdesk/analytics'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 403

    Given path '/api/helpdesk/analytics'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200

    Given path '/api/helpdesk/assets'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200
