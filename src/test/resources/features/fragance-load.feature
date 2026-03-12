Feature: Load test endpoint generateFraganceAdult

  Scenario: Llamada al endpoint generateFraganceAdult con validacion de Perfume
    * def apiKey = java.lang.System.getenv('API_KEY')
    Given url 'https://accurate-purpose-production.up.railway.app'
    And path '/generateFraganceAdult'
    And header X-API-Key = apiKey
    And param actitud = 'seguridad'
    And param plan = 'trabajo'
    And param look = 'elegante'
    And param genero = 'hombre'
    * configure connectTimeout = 60000
    * configure readTimeout = 90000
    When method get
    Then status 200
    And match response == '#array'
    And match response[0].NameProduct == '#string'
    And match response[0].Price == '#number'
    And match response[0].Description == '#string'
    And match response[0].Description != ''
    And match response[0].Mood == '#string'
    And match response[0].ProductLink == '#string'
    And match response[0].Category == '#string'
