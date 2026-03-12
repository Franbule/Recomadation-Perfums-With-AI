Feature: Load test endpoint generateActitud

  Scenario: Llamada al endpoint generateActitud con validacion de enum
    * def apiKey = java.lang.System.getenv('API_KEY')
    Given url 'https://accurate-purpose-production.up.railway.app'
    And path '/generateActitud'
    And header X-API-Key = apiKey
    And param descripcion = 'Me siento segura y tranquila hoy'
    When method get
    Then status 200
    And match response.actitud == '#? _ == "seguridad" || _ == "relajacion" || _ == "sofisticacion" || _ == "atrevimiento" || _ == "coqueteria" || _ == "energia"'
    And match response.description == '#string'
    And match response.description != '#null'
    And match response.description != ''
