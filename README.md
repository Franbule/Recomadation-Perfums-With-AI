# Back-Fragance

Backend de recomendación de perfumes Zara potenciado por IA que sugiere fragancias personalizadas basándose en el perfil visual y personal del usuario.

---

## 🚀 Características

* 🧠 **Recomendaciones inteligentes**: IA que analiza actitud, plan, género y preferencias del usuario para sugerir perfumes del catálogo Zara
* 👕 **Análisis visual**: visión por computadora para detectar el estilo de vestimenta a partir de imágenes
* 📄 **API First**: contrato OpenAPI como fuente de verdad del sistema
* 🧱 **Arquitectura hexagonal**: puertos y adaptadores para escalabilidad y mantenimiento
* 🗄️ **Repositorio abstraído**: preparado para migrar de JSON a MongoDB/PostgreSQL sin cambios en negocio
* ⚡ **Procesamiento asíncrono**: mensajería desacoplada para recomendaciones y persistencia

---

## 📋 Prerrequisitos

* Java 21+
* Maven 3.8+
* Docker y Docker Compose
* Clave API de OpenRouter

---

## ⚙️ Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/Franbule/Recomadation-Perfums-With-AI-Backend.git
cd back-fragance
```

### 2. Configurar variables de entorno

Crear archivo `.env`:

```bash
OPENROUTER_API_KEY=tu_clave_api_aqui
```

### 3. Levantar infraestructura

```bash
docker-compose up -d
```

Incluye:

| Servicio        | Puerto | Descripción               |
| --------------- | ------ | ------------------------- |
| PostgreSQL      | 5432   | Base de datos             |
| Pulsar Broker   | 6650   | Mensajería                |
| Pulsar Admin UI | 8081   | Dashboard Pulsar          |
| Adminer         | 8082   | Interfaz de base de datos |

---

### 4. Ejecutar aplicación

```bash
mvn clean install
mvn spring-boot:run
```

📍 App: [http://localhost:8080](http://localhost:8080)

---

## 📚 API

### Swagger

[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

### GET `/generateFragance`

Genera recomendaciones de perfumes.

**Parámetros:**

| Parámetro | Tipo   | Ejemplo        |
| --------- | ------ | -------------- |
| actitud   | String | elegante       |
| plan      | String | cena romántica |
| look      | String | formal         |
| genero    | String | mujer          |

**Ejemplo:**

```bash
curl "http://localhost:8080/generateFragance?actitud=elegante&plan=cena&look=formal&genero=mujer"
```

---

### POST `/generateLook`

Detecta estilo de vestimenta desde imagen.

```bash
curl -X POST http://localhost:8080/generateLook \
  -F "foto=@mi_foto.jpg"
```

---

## 🗂️ Modelo de Datos

```json
{
  "NameProduct": "ZARA VIBRANT LEATHER EAU DE PARFUM",
  "Price": 15.95,
  "Description": "Una fragancia intensa con notas de cuero y especias",
  "Image": "https://static.zara.net/...",
  "Capacity": ["100 ML", "200 ML"],
  "Mood": "Sofisticado y atrevido",
  "ProductLink": "https://www.zara.com/...",
  "Category": "MAN"
}
```

---

## 🏗️ Arquitectura

### Estructura del proyecto

```
src/main/java/com/ejemplo/backfragance/
├── actitud/   # Recomendaciones IA
├── catalog/   # Catálogo perfumes
├── look/      # Análisis visual
├── plan/      # Clasificación contexto
├── api/       # OpenAPI generated
└── model/     # DTOs
```

---

### Arquitectura hexagonal

* **Puertos de entrada**: Controllers OpenAPI
* **Puertos de salida**: repositorios, IA, eventos
* **Adaptadores**: REST, Pulsar consumers/producers

---

### Conceptos clave

* 📌 Contract-first con OpenAPI
* 🤖 Agentes IA separados (texto / visión)
* 🗄️ Repositorios intercambiables
* ⚡ Procesamiento asíncrono con Pulsar

---

## ⚙️ Configuración

```properties
spring.ai.openai.api-key=${OPENROUTER_API_KEY}
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.chat.options.model=meta-llama/llama-3.2-3b-instruct:free

springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

---

## 🧪 Testing

```bash
mvn test
mvn clean verify
```

---

## 🔄 Workflow

```bash
docker-compose up -d --build app
mvn clean install
```

---

## 🚀 Roadmap

* Arquitectura hexagonal completa
* Integración Spring AI + OpenRouter
* Persistencia PostgreSQL
* Análisis visual avanzado
* RAG para catálogo semántico
* Cache de recomendaciones
* CRUD de perfumes
* Multiidioma

---

## 🤝 Contribuciones

1. Fork
2. Branch: `feature/nueva-feature`
3. Commit
4. Push
5. Pull Request

---

## 👥 Autor

Francisco Bueno
