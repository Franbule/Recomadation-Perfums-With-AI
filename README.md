Back-Fragance
Backend de recomendación de perfumes Zara potenciado por IA que sugiere fragancias personalizadas basándose en el perfil visual y personal del usuario.

🚀 Características
Recomendaciones inteligentes: Usa modelos de IA para analizar preferencias de usuario (actitud, plan, género) y sugerir perfumes del catálogo Zara
Análisis visual: Detecta el estilo de vestimenta mediante visión artificial procesando fotos del usuario
API First: Desarrollo basado en contrato OpenAPI, garantizando consistencia entre documentación y código
Arquitectura hexagonal: Diseñada con puertos y adaptadores para facilitar escalabilidad y mantenimiento
Repositorio abstraído: Preparado para migrar de JSON en memoria a cualquier base de datos (MongoDB, PostgreSQL) sin cambios en la lógica de negocio
Procesamiento asíncrono: Sistema de mensajería para desacoplar recomendaciones y persistencia

📋 Prerequisitos
Java 21+
Maven 3.8+
Docker y Docker Compose
Clave API de OpenRouter configurada como variable de entorno

⚙️ Instalación
Clonar el repositorio

bash git clone https://github.com/Franbule/Recomadation-Perfums-With-AI-Backend.git
cd back-fragance

Configurar variables de entorno

Crear archivo .env en la raíz del proyecto:
bashOPENROUTER_API_KEY=tu_clave_api_aqui

Iniciar infraestructura con Docker Compose

bashdocker-compose up -d
Esto iniciará:

PostgreSQL (puerto 5432)
Apache Pulsar Broker (puerto 6650)
Pulsar Admin UI (puerto 8081)
Adminer (puerto 8082)


Compilar y ejecutar la aplicación

bashmvn clean install
mvn spring-boot:run
La aplicación estará disponible en http://localhost:8080

🐳 Servicios Docker
ServicioPuertoCredencialesPostgreSQL5432DB: fragrance, User: fragrance, Pass: fragranceAdminer8082Interfaz web para gestión de BDPulsar Broker6650MensajeríaPulsar Admin UI8081Dashboard de PulsarAPI8080Backend principal

📚 Documentación API
Una vez iniciada la aplicación, accede a la documentación interactiva en:
Swagger UI: http://localhost:8080/swagger-ui.html
Endpoints Principales
GET /generateFragance
Genera recomendaciones de perfumes basadas en el perfil del usuario.
Parámetros de consulta (todos requeridos):

actitud (String): Personalidad/actitud del usuario (ej: "aventurera", "elegante", "casual")
plan (String): Contexto de uso (ej: "cena romántica", "trabajo", "deporte")
look (String): Estilo de vestimenta (ej: "formal", "urbano", "bohemio")
genero (String): Género del usuario (ej: "hombre", "mujer", "unisex")

Respuesta: Array de objetos Perfume
Ejemplo:
bashcurl "http://localhost:8080/generateFragance?actitud=elegante&plan=cena&look=formal&genero=mujer"

POST /generateLook
Analiza una fotografía para detectar el estilo de vestimenta del usuario.
Body: multipart/form-data

foto (file, requerido): Imagen del usuario

Respuesta: String describiendo el estilo detectado
Ejemplo:
bashcurl -X POST http://localhost:8080/generateLook \
  -F "foto=@mi_foto.jpg"
🗂️ Modelo de Datos
Perfume
json{
  "NameProduct": "ZARA VIBRANT LEATHER EAU DE PARFUM",
  "Price": 15.95,
  "Description": "Una fragancia intensa con notas de cuero y especias",
  "Image": "https://static.zara.net/...",
  "Capacity": ["100 ML", "200 ML"],
  "Mood": "Sofisticado y atrevido",
  "ProductLink": "https://www.zara.com/...",
  "Category": "MAN"
}
🏗️ Arquitectura del Proyecto
src/main/
├── java/com/ejemplo/backfragance/
│   ├── actitud/           # Módulo de recomendaciones
│   │   ├── adapter/       # Adaptadores (controllers, consumers)
│   │   ├── domain/        # Lógica de negocio y agentes IA
│   │   └── port/          # Interfaces de puertos
│   ├── catalog/           # Módulo de catálogo de perfumes
│   │   ├── adapter/       # Repositorio JSON
│   │   └── port/          # Interface PerfumeRepository
│   ├── look/              # Módulo de análisis visual
│   ├── plan/              # Módulo de clasificación de contexto
│   ├── api/               # Interfaces generadas por OpenAPI
│   └── model/             # DTOs generados automáticamente
└── resources/
    ├── openapi/
    │   └── openapi-fragrance.yaml   # Contrato API (fuente de verdad)
    └── data/
        └── perfumes_zara.json       # Catálogo de perfumes
Arquitectura Hexagonal
El proyecto sigue una arquitectura de puertos y adaptadores:

Puertos de entrada (driving): Controllers que implementan las interfaces generadas por OpenAPI
Puertos de salida (driven): Interfaces de repositorio, agentes IA, productores de eventos
Adaptadores de entrada: REST Controllers, Pulsar Consumers
Adaptadores de salida: PerfumeRepositoryJson, FraganceAgent, PlanAgent, Pulsar Producers

Contract-First Development:
El archivo openapi-fragrance.yaml es la fuente de verdad
Los controllers implementan las interfaces generadas (sin anotaciones manuales)
Cambios → editar YAML → regenerar código con mvn clean install


Separación de Responsabilidades:
Agentes IA: lógica de razonamiento y prompts
Repositorios: abstracción de acceso a datos
Controllers: enrutamiento e implementación de contratos
Consumers: procesamiento asíncrono de eventos


Configuración de IA:
Dos beans de ChatModel: uno para texto, otro para visión
Provider: OpenRouter con modelos free-tier
Base URL: https://openrouter.ai/api/v1 (incluye /api/v1)
FraganceAgent: maneja unwrapping de markdown y fuzzy matching de nombres
PlanAgent: clasifica descripciones libres en categorías de plan


Gestión de Datos:
Seed data en perfumes_zara.json con estructura jerárquica para categoría infantil
Script Python para generación/transformación de datos
PostgreSQL para persistencia de recomendaciones históricas

🔧 Configuración
application.properties
properties# OpenRouter AI
spring.ai.openai.api-key=${OPENROUTER_API_KEY}
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.chat.options.model=meta-llama/llama-3.2-3b-instruct:free

# Springdoc
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
🧪 Testing
bash# Ejecutar tests (usa @MockitoBean en lugar de @MockBean deprecado)
mvn test

# Con coverage
mvn clean verify
🔄 Workflow de Desarrollo
Actualizar código de la aplicación
bashdocker-compose up -d --build app
Cambios en la infraestructura (PostgreSQL, Pulsar)
bashdocker-compose up -d
Regenerar código desde OpenAPI
bashmvn clean install
IntelliJ reconocerá automáticamente las fuentes generadas gracias a build-helper-maven-plugin.
📝 GitLab Workflow
bash# Crear feature branch
git checkout -b feature/nueva-funcionalidad

# Desarrollo y commits...

# Antes de mergear, rebase con develop
git fetch origin
git rebase origin/develop

# Push y crear Merge Request
git push origin feature/nueva-funcionalidad

Usar squash commits al mergear
Eliminar la rama tras el merge
Las variables de CI/CD están configuradas como secretos enmascarados

🚀 Roadmap
 Arquitectura hexagonal con módulos
 Integración con Spring AI + OpenRouter
 Sistema de mensajería con Apache Pulsar
 Persistencia en PostgreSQL
 Análisis visual con modelo de visión
 Clasificación de contexto (PlanAgent)
 Migración a modelos de pago para mayor estabilidad
 Implementar RAG para búsqueda semántica en catálogos grandes
 Sistema de cache para recomendaciones frecuentes
 Endpoints de gestión de catálogo (CRUD perfumes)
 Análisis de tendencias y feedback de usuarios
 Soporte multiidioma

🤝 Contribuciones
Las contribuciones son bienvenidas. Por favor:

Fork el proyecto
Crea una rama para tu feature (git checkout -b feature/AmazingFeature)
Commit tus cambios (git commit -m 'Add some AmazingFeature')
Push a la rama (git push origin feature/AmazingFeature)
Abre un Pull Request

Revisor de código: @AlejandroCalderón

👥 Autores
Francisco Bueno - Desarrollo inicial y arquitectura
